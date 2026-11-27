package com.chambersfomo;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.util.QuantityFormatter;

/** Fake XP drops for the Regret skill, floating up by the XP orb like real ones. */
@Singleton
class XpDropOverlay extends Overlay
{
	private static final int LIFE_MS = 2200;
	private static final int RISE_PX = 70;
	/** Drops that arrive close together stack below each other. */
	private static final int STACK_PX = 18;

	private final Client client;
	private final List<long[]> drops = new ArrayList<>();
	private BufferedImage icon;

	@Inject
	XpDropOverlay(Client client)
	{
		this.client = client;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
	}

	void setIcon(BufferedImage icon)
	{
		this.icon = icon;
	}

	synchronized void drop(long xp)
	{
		drops.add(new long[]{System.currentTimeMillis(), xp});
	}

	synchronized void clear()
	{
		drops.clear();
	}

	@Override
	public synchronized Dimension render(Graphics2D g)
	{
		long now = System.currentTimeMillis();
		Iterator<long[]> it = drops.iterator();
		while (it.hasNext())
		{
			if (now - it.next()[0] > LIFE_MS)
			{
				it.remove();
			}
		}
		if (drops.isEmpty())
		{
			return null;
		}

		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
		g.setFont(FontManager.getRunescapeBoldFont());
		FontMetrics fm = g.getFontMetrics();
		int right = client.getViewportXOffset() + client.getViewportWidth() - 140;
		int startY = client.getViewportYOffset() + 110;

		for (int i = 0; i < drops.size(); i++)
		{
			long[] drop = drops.get(i);
			float t = (now - drop[0]) / (float) LIFE_MS;
			int y = startY + i * STACK_PX - (int) (t * RISE_PX);
			float alpha = t < 0.75f ? 1f : (1f - t) / 0.25f;
			String text = "+" + QuantityFormatter.formatNumber(drop[1]);
			int x = right - fm.stringWidth(text);

			if (icon != null)
			{
				g.drawImage(icon, x - icon.getWidth() - 3, y - icon.getHeight() + 2, null);
			}
			g.setColor(new Color(0, 0, 0, (int) (255 * alpha)));
			g.drawString(text, x + 1, y + 1);
			g.setColor(new Color(235, 200, 255, (int) (255 * alpha)));
			g.drawString(text, x, y);
		}
		return null;
	}
}
