package com.chambersfomo;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.GeneralPath;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

/** The glowing "you would have got this" popup, drawn over the game. */
@Singleton
class PhantomPopupOverlay extends Overlay
{
	private static final int W = 390;
	private static final int H = 250;
	private static final int QUIP_START_MS = 1100;
	private static final int QUIP_MS_PER_CHAR = 26;

	private static final Color GOLD = new Color(255, 205, 70);
	private static final Color PURPLE = new Color(185, 80, 255);

	private final Client client;
	private final ItemManager itemManager;
	private final Deque<Popup> queue = new ArrayDeque<>();
	private Popup current;

	@Inject
	PhantomPopupOverlay(Client client, ItemManager itemManager)
	{
		this.client = client;
		this.itemManager = itemManager;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
		setPriority(PRIORITY_HIGHEST);
	}

	static final class Popup
	{
		final Loot loot;
		final String quip;
		final String price;
		final String footer;
		final int durationMs;
		final int[] soundIds;
		final int[] soundDelays;
		final List<float[]> sparkles = new ArrayList<>();
		long shownAt;
		int nextSound;

		Popup(Loot loot, String quip, String price, String footer, int durationMs, ChambersFomoConfig.FomoSound sound)
		{
			this.loot = loot;
			this.quip = quip;
			this.price = price;
			this.footer = footer;
			this.durationMs = durationMs;
			this.soundIds = sound.getIds();
			this.soundDelays = sound.getDelaysMs();
			Random r = new Random();
			int count = loot.getTier() == Loot.Tier.MEGA ? 34 : 22;
			for (int i = 0; i < count; i++)
			{
				// x, y, phase, speed, size
				sparkles.add(new float[]{
					(r.nextFloat() - 0.5f) * (W + 110),
					(r.nextFloat() - 0.5f) * (H + 90),
					r.nextFloat() * 6.28f,
					0.002f + r.nextFloat() * 0.004f,
					4 + r.nextFloat() * 7,
				});
			}
		}
	}

	synchronized void show(Popup popup)
	{
		queue.add(popup);
	}

	synchronized void clear()
	{
		queue.clear();
		current = null;
	}

	private synchronized Popup active(long now)
	{
		if (current != null && now - current.shownAt > current.durationMs)
		{
			current = null;
		}
		if (current == null)
		{
			current = queue.poll();
			if (current != null)
			{
				current.shownAt = now;
			}
		}
		return current;
	}

	/** Sound effect ids whose time has come. Called every client tick. */
	synchronized List<Integer> dueSounds(long now)
	{
		List<Integer> due = new ArrayList<>();
		Popup p = active(now);
		if (p == null)
		{
			return due;
		}
		while (p.nextSound < p.soundIds.length && now - p.shownAt >= p.soundDelays[p.nextSound])
		{
			due.add(p.soundIds[p.nextSound++]);
		}
		return due;
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		long now = System.currentTimeMillis();
		Popup p = active(now);
		if (p == null)
		{
			return null;
		}

		float t = now - p.shownAt;
		float in = clamp(t / 420f);
		float out = clamp((p.durationMs - t) / 600f);
		float alpha = Math.min(clamp(t / 180f), out);
		float scale = easeOutBack(in) * (0.9f + 0.1f * out);
		float pulse = (float) (0.5 + 0.5 * Math.sin(t / 210.0));
		boolean mega = p.loot.getTier() == Loot.Tier.MEGA;
		boolean scroll = p.loot.getTier() == Loot.Tier.SCROLL;
		Color accent = scroll ? new Color(150, 90, 200) : mega ? new Color(220, 120, 255) : PURPLE;

		int cw = client.getCanvasWidth();
		int ch = client.getCanvasHeight();
		Graphics2D g = (Graphics2D) graphics.create();
		try
		{
			g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
			g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

			// Dim the game a little so it feels like an event.
			g.setComposite(AlphaComposite.SrcOver.derive(0.35f * alpha));
			g.setColor(Color.BLACK);
			g.fillRect(0, 0, cw, ch);
			g.setComposite(AlphaComposite.SrcOver.derive(alpha));

			g.translate(cw / 2f, ch * 0.42f);
			g.scale(scale, scale);

			drawGlow(g, accent, pulse, mega);
			drawRays(g, t, mega);
			drawCard(g, t, accent, pulse);
			drawSparkles(g, p, t);
			drawHeader(g, p, t);
			drawItem(g, p, t, pulse);
			drawText(g, p, t);
		}
		finally
		{
			g.dispose();
		}
		return null;
	}

	private void drawGlow(Graphics2D g, Color accent, float pulse, boolean mega)
	{
		float r = (mega ? 300 : 250) + 35 * pulse;
		g.setPaint(new RadialGradientPaint(0, 0, r,
			new float[]{0f, 0.5f, 1f},
			new Color[]{withAlpha(accent, 180), withAlpha(accent, 70), withAlpha(accent, 0)}));
		g.fill(new Ellipse2D.Float(-r, -r, r * 2, r * 2));
	}

	private void drawRays(Graphics2D g, float t, boolean mega)
	{
		int rays = mega ? 18 : 12;
		float len = mega ? 330 : 280;
		double spin = t / 2600.0;
		Graphics2D r = (Graphics2D) g.create();
		r.translate(0, -H / 2f + 92);
		for (int i = 0; i < rays; i++)
		{
			double a = spin + i * Math.PI * 2 / rays;
			double w = 0.09;
			GeneralPath ray = new GeneralPath();
			ray.moveTo(0, 0);
			ray.lineTo((float) (Math.cos(a - w) * len), (float) (Math.sin(a - w) * len));
			ray.lineTo((float) (Math.cos(a + w) * len), (float) (Math.sin(a + w) * len));
			ray.closePath();
			r.setPaint(new RadialGradientPaint(0, 0, len,
				new float[]{0f, 1f},
				new Color[]{withAlpha(GOLD, mega ? 120 : 85), withAlpha(GOLD, 0)}));
			r.fill(ray);
		}
		r.dispose();
	}

	private void drawCard(Graphics2D g, float t, Color accent, float pulse)
	{
		RoundRectangle2D card = new RoundRectangle2D.Float(-W / 2f, -H / 2f, W, H, 24, 24);
		Color border = lerp(GOLD, accent, pulse);

		// Soft outer glow.
		for (int i = 6; i >= 1; i--)
		{
			g.setStroke(new BasicStroke(i * 3.5f));
			g.setColor(withAlpha(border, 16 + (6 - i) * 10));
			g.draw(card);
		}

		g.setPaint(new GradientPaint(0, -H / 2f, new Color(52, 16, 78), 0, H / 2f, new Color(14, 4, 26)));
		g.fill(card);

		// A shine band that sweeps across the card.
		Shape oldClip = g.getClip();
		g.clip(card);
		float sweep = (t % 2600) / 2600f;
		float sx = -W + sweep * W * 2.4f;
		GeneralPath band = new GeneralPath();
		band.moveTo(sx, -H / 2f);
		band.lineTo(sx + 60, -H / 2f);
		band.lineTo(sx - 20, H / 2f);
		band.lineTo(sx - 80, H / 2f);
		band.closePath();
		g.setColor(new Color(255, 255, 255, 22));
		g.fill(band);
		g.setClip(oldClip);

		g.setStroke(new BasicStroke(2.5f));
		g.setColor(border);
		g.draw(card);
		g.setStroke(new BasicStroke(1f));
		g.setColor(withAlpha(GOLD, 90));
		g.draw(new RoundRectangle2D.Float(-W / 2f + 6, -H / 2f + 6, W - 12, H - 12, 18, 18));
	}

	private void drawSparkles(Graphics2D g, Popup p, float t)
	{
		for (float[] s : p.sparkles)
		{
			float a = (float) Math.sin(t * s[3] + s[2]);
			if (a <= 0)
			{
				continue;
			}
			a = a * a * a;
			float size = s[4] * (0.6f + 0.4f * a);
			g.setColor(withAlpha(a > 0.6f ? Color.WHITE : GOLD, (int) (230 * a)));
			g.fill(star(s[0], s[1], size));
		}
	}

	private void drawHeader(Graphics2D g, Popup p, float t)
	{
		String text;
		switch (p.loot.getTier())
		{
			case MEGA:
				text = "MEGA RARE!";
				break;
			case PET:
				text = "PET!";
				break;
			case SCROLL:
				text = "PURPLE..?";
				break;
			default:
				text = "PURPLE!";
		}

		Font font = FontManager.getRunescapeBoldFont().deriveFont(34f);
		g.setFont(font);
		FontMetrics fm = g.getFontMetrics();
		float x = -fm.stringWidth(text) / 2f;
		float baseY = -H / 2f + 42;
		for (int i = 0; i < text.length(); i++)
		{
			String c = String.valueOf(text.charAt(i));
			float y = baseY + (float) Math.sin(t / 130.0 + i * 0.55) * 3.5f;
			g.setColor(new Color(40, 0, 50, 200));
			g.drawString(c, x + 2, y + 2);
			g.setPaint(new GradientPaint(0, y - 26, new Color(255, 245, 190), 0, y, GOLD));
			g.drawString(c, x, y);
			x += fm.stringWidth(c);
		}
	}

	private void drawItem(Graphics2D g, Popup p, float t, float pulse)
	{
		float cy = -H / 2f + 92 + (float) Math.sin(t / 380.0) * 3;
		float halo = 40 + 6 * pulse;
		g.setPaint(new RadialGradientPaint(0, cy, halo,
			new float[]{0f, 1f},
			new Color[]{new Color(255, 240, 200, 200), new Color(255, 200, 80, 0)}));
		g.fill(new Ellipse2D.Float(-halo, cy - halo, halo * 2, halo * 2));

		BufferedImage img = itemManager.getImage(p.loot.getItemId());
		if (img != null)
		{
			int iw = img.getWidth() * 2;
			int ih = img.getHeight() * 2;
			g.drawImage(img, -iw / 2, (int) (cy - ih / 2f), iw, ih, null);
		}
	}

	private void drawText(Graphics2D g, Popup p, float t)
	{
		float y = -H / 2f + 152;

		g.setFont(FontManager.getRunescapeBoldFont().deriveFont(20f));
		centered(g, p.loot.getDisplayName(), y, new Color(240, 215, 255), new Color(60, 0, 80));

		y += 20;
		g.setFont(FontManager.getRunescapeFont());
		centered(g, p.price, y, GOLD, Color.BLACK);

		if (t > QUIP_START_MS)
		{
			int chars = Math.min(p.quip.length(), (int) ((t - QUIP_START_MS) / QUIP_MS_PER_CHAR));
			g.setFont(FontManager.getRunescapeFont());
			FontMetrics fm = g.getFontMetrics();
			List<String> lines = wrap(p.quip.substring(0, chars), fm, W - 40);
			float ly = y + 22;
			for (String line : lines)
			{
				centered(g, line, ly, Color.WHITE, new Color(80, 0, 90));
				ly += fm.getHeight() - 2;
			}
		}

		if (p.footer != null)
		{
			g.setFont(FontManager.getRunescapeSmallFont());
			FontMetrics fm = g.getFontMetrics();
			String footer = p.footer;
			while (fm.stringWidth(footer) > W - 30 && footer.length() > 4)
			{
				footer = footer.substring(0, footer.length() - 4) + "..";
			}
			centered(g, footer, H / 2f - 10, new Color(170, 150, 190), Color.BLACK);
		}
	}

	private static void centered(Graphics2D g, String s, float y, Color color, Color shadow)
	{
		FontMetrics fm = g.getFontMetrics();
		float x = -fm.stringWidth(s) / 2f;
		g.setColor(shadow);
		g.drawString(s, x + 1, y + 1);
		g.setColor(color);
		g.drawString(s, x, y);
	}

	private static List<String> wrap(String text, FontMetrics fm, int width)
	{
		List<String> lines = new ArrayList<>();
		StringBuilder line = new StringBuilder();
		for (String word : text.split(" ", -1))
		{
			String next = line.length() == 0 ? word : line + " " + word;
			if (fm.stringWidth(next) > width && line.length() > 0)
			{
				lines.add(line.toString());
				line = new StringBuilder(word);
			}
			else
			{
				line = new StringBuilder(next);
			}
		}
		if (line.length() > 0)
		{
			lines.add(line.toString());
		}
		return lines;
	}

	private static Shape star(float x, float y, float r)
	{
		float in = r * 0.28f;
		GeneralPath s = new GeneralPath();
		s.moveTo(x, y - r);
		s.lineTo(x + in, y - in);
		s.lineTo(x + r, y);
		s.lineTo(x + in, y + in);
		s.lineTo(x, y + r);
		s.lineTo(x - in, y + in);
		s.lineTo(x - r, y);
		s.lineTo(x - in, y - in);
		s.closePath();
		return s;
	}

	private static float clamp(float v)
	{
		return Math.max(0f, Math.min(1f, v));
	}

	private static float easeOutBack(float x)
	{
		float c1 = 1.9f;
		float c3 = c1 + 1;
		return (float) (1 + c3 * Math.pow(x - 1, 3) + c1 * Math.pow(x - 1, 2));
	}

	private static Color withAlpha(Color c, int a)
	{
		return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, a)));
	}

	private static Color lerp(Color a, Color b, float f)
	{
		return new Color(
			(int) (a.getRed() + (b.getRed() - a.getRed()) * f),
			(int) (a.getGreen() + (b.getGreen() - a.getGreen()) * f),
			(int) (a.getBlue() + (b.getBlue() - a.getBlue()) * f));
	}
}
