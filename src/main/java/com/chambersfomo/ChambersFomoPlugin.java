package com.chambersfomo;

import com.google.gson.Gson;
import com.google.inject.Provides;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.ActorDeath;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.ClientTick;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.gameval.SoundEffectID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.chat.ChatColorType;
import net.runelite.client.chat.ChatMessageBuilder;
import net.runelite.client.chat.ChatMessageManager;
import net.runelite.client.chat.QueuedMessage;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.events.RuneScapeProfileChanged;
import net.runelite.client.game.ItemManager;
import net.runelite.client.input.MouseAdapter;
import net.runelite.client.input.MouseManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.plugins.raids.Raid;
import net.runelite.client.plugins.raids.RaidRoom;
import net.runelite.client.plugins.raids.RoomType;
import net.runelite.client.plugins.raids.events.RaidScouted;
import net.runelite.client.plugins.raids.solver.Layout;
import net.runelite.client.plugins.raids.solver.Room;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.QuantityFormatter;
import net.runelite.client.util.Text;

@Slf4j
@PluginDescriptor(
	name = "Chambers FOMO",
	description = "Tracks every Chambers of Xeric layout you reroll and shows the purples you would have got",
	tags = {"cox", "chambers", "xeric", "raids", "reroll", "loot", "purple", "fomo"}
)
public class ChambersFomoPlugin extends Plugin
{
	private static final String DATA_KEY = "data";
	private static final String RAID_START_MESSAGE = "The raid has begun!";
	private static final String RAID_COMPLETE_MESSAGE = "Congratulations - your raid is complete!";
	private static final String CHAT_PREFIX = "[Chambers FOMO] ";
	/** How long a chest with a laughing boss stays up, at least. */
	private static final int TAUNT_POPUP_MS = 6_000;

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private ConfigManager configManager;

	@Inject
	private ChambersFomoConfig config;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private PhantomPopupOverlay popupOverlay;

	@Inject
	private XpDropOverlay xpDropOverlay;

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private MouseManager mouseManager;

	/** Closes the popup on any click, without eating the click. */
	private final MouseAdapter clickToClose = new MouseAdapter()
	{
		@Override
		public MouseEvent mousePressed(MouseEvent event)
		{
			if (config.clickToClose())
			{
				popupOverlay.dismiss();
			}
			return event;
		}
	};

	@Inject
	private ItemManager itemManager;

	@Inject
	private ChatMessageManager chatMessageManager;

	@Inject
	private Gson gson;

	private final Random random = new Random();
	private final LootSimulator simulator = new LootSimulator(random);

	private FomoPanel panel;
	private NavigationButton navButton;
	private FomoData data = new FomoData();

	/** This session's Regret XP, for XP/hr. The session starts at the first XP gained. */
	private long sessionStart;
	private long sessionXp;
	private int sessionRerolls;
	/** When the last reroll gave XP, for the fast-reroll limit. */
	private long lastRerollAt;

	/** Bump when the Regret XP rates change, so old saves are recomputed. */
	private static final int XP_VERSION = 3;
	private boolean profileLoaded;

	/** The in-raid varbit as last seen. */
	private boolean inRaid;
	/** A layout is loaded that has not been started, so leaving it counts as a reroll. */
	private boolean pendingRoll;
	private String pendingLayout;

	/** A raid has begun and not finished, so leaving it counts as a reset. */
	private boolean runStarted;
	private long runStartAt;
	private String runLayout;
	private boolean runCm;
	/** The boss room you were last near during the run, and whether you died. */
	private RaidBoss runBoss;
	private String runRoom;
	private boolean runDied;
	/** How close a boss NPC must be to count as the room you're in. */
	private static final int ROOM_RADIUS = 18;

	@Provides
	ChambersFomoConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(ChambersFomoConfig.class);
	}

	@Override
	protected void startUp()
	{
		overlayManager.add(popupOverlay);
		xpDropOverlay.setIcon(icon());
		overlayManager.add(xpDropOverlay);
		mouseManager.registerMouseListener(clickToClose);
		panel = new FomoPanel(this, itemManager);
		navButton = NavigationButton.builder()
			.tooltip("Chambers FOMO")
			.icon(icon())
			.priority(8)
			.panel(panel)
			.build();
		clientToolbar.addNavigation(navButton);

		clientThread.invokeLater(() ->
		{
			inRaid = client.getGameState() == GameState.LOGGED_IN
				&& client.getVarbitValue(VarbitID.RAIDS_CLIENT_INDUNGEON) == 1;
			loadData();
		});
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(popupOverlay);
		overlayManager.remove(xpDropOverlay);
		mouseManager.unregisterMouseListener(clickToClose);
		xpDropOverlay.clear();
		popupOverlay.clear();
		clientToolbar.removeNavigation(navButton);
		panel = null;
		navButton = null;
		pendingRoll = false;
		pendingLayout = null;
		clearRun();
		inRaid = false;
	}

	@Subscribe
	public void onRuneScapeProfileChanged(RuneScapeProfileChanged event)
	{
		sessionStart = 0;
		sessionXp = 0;
		sessionRerolls = 0;
		loadData();
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (ChambersFomoConfig.GROUP.equals(event.getGroup()) && !DATA_KEY.equals(event.getKey()))
		{
			clientThread.invokeLater(this::refreshPanel);
		}
	}

	@Subscribe
	public void onVarbitChanged(VarbitChanged event)
	{
		if (event.getVarbitId() != VarbitID.RAIDS_CLIENT_INDUNGEON)
		{
			return;
		}

		boolean nowIn = event.getValue() == 1;
		if (nowIn && !inRaid && !pendingRoll)
		{
			// A fresh raid instance: a new layout roll.
			pendingRoll = true;
			pendingLayout = null;
		}
		else if (!nowIn && inRaid)
		{
			if (pendingRoll)
			{
				resolvePending();
			}
			else if (runStarted)
			{
				resolveReset();
			}
			clearRun();
		}
		inRaid = nowIn;
	}

	@Subscribe
	public void onRaidScouted(RaidScouted event)
	{
		// The core Chambers of Xeric plugin found the layout. It can fire before or after the varbit.
		String layout = layoutOf(event.getRaid());
		if (layout == null)
		{
			return;
		}
		if (!pendingRoll && client.getVarbitValue(VarbitID.RAIDS_CLIENT_PROGRESS) == 0)
		{
			pendingRoll = true;
			pendingLayout = null;
		}
		if (pendingRoll && (event.isFirstScout() || pendingLayout == null))
		{
			pendingLayout = layout;
		}
	}

	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		if (event.getType() != ChatMessageType.FRIENDSCHATNOTIFICATION
			&& event.getType() != ChatMessageType.GAMEMESSAGE)
		{
			return;
		}
		String message = Text.removeTags(event.getMessage());
		if (RAID_START_MESSAGE.equals(message))
		{
			// They committed to this layout. It only gets a phantom roll if they leave before the end.
			runStarted = true;
			runStartAt = System.currentTimeMillis();
			runLayout = pendingLayout;
			runCm = isChallengeModeRaid();
			log.debug("Raid began: challenge mode varbit {}, layout {}",
				client.getVarbitValue(VarbitID.RAIDS_CHALLENGE_MODE), runLayout);
			if (pendingRoll)
			{
				pendingRoll = false;
				pendingLayout = null;
				data.raidsStarted++;
				save();
			}
		}
		else if (message.startsWith(RAID_COMPLETE_MESSAGE))
		{
			// A real finish, with a real chest. Nothing to regret here.
			clearRun();
		}
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		GameState state = event.getGameState();
		if (state == GameState.LOGIN_SCREEN || state == GameState.HOPPING)
		{
			// Logging out drops you from the raid, but the profile is already gone, so it is not counted.
			pendingRoll = false;
			pendingLayout = null;
			clearRun();
			inRaid = false;
		}
	}

	@Subscribe
	public void onClientTick(ClientTick event)
	{
		List<Integer> sounds = popupOverlay.dueSounds(System.currentTimeMillis());
		if (sounds.isEmpty())
		{
			return;
		}
		int volume = Math.round(config.soundVolume() * 127 / 100f);
		if (volume <= 0)
		{
			return;
		}
		for (int id : sounds)
		{
			client.playSoundEffect(id, volume);
		}
	}

	private void resolvePending()
	{
		if (!pendingRoll)
		{
			return;
		}
		pendingRoll = false;
		String layout = pendingLayout;
		pendingLayout = null;
		rollPhantom(false, layout, config.challengeMode() || isChallengeModeRaid(), 0);
	}

	/** They left a raid that had begun, before the end: a speedrun reset, or they left the chat. */
	private void resolveReset()
	{
		boolean cm = runCm || isChallengeModeRaid();
		ChambersFomoConfig.ResetMode mode = config.rollResets();
		log.debug("Left a started raid: challenge mode {} (varbit now {}), reset mode {}",
			cm, client.getVarbitValue(VarbitID.RAIDS_CHALLENGE_MODE), mode);
		if (mode == ChambersFomoConfig.ResetMode.OFF
			|| (mode == ChambersFomoConfig.ResetMode.CHALLENGE_MODE && !cm))
		{
			return;
		}
		int seconds = (int) ((System.currentTimeMillis() - runStartAt) / 1000);
		PhantomPopupOverlay.Taunt taunt = null;
		if (cm && config.bossTaunts())
		{
			// Only a real Challenge Mode gets laughed at.
			RaidBoss boss = runBoss != null ? runBoss : RaidBoss.OLM;
			taunt = new PhantomPopupOverlay.Taunt(runDied ? boss.getAngryItemId() : boss.getItemId(),
				boss.getMiniName(), boss.line(runDied, random));
		}
		pendingTaunt = taunt;
		pendingRoom = runRoom;
		rollPhantom(true, runLayout, cm || config.challengeMode(), seconds);
		pendingTaunt = null;
		pendingRoom = null;
	}

	/** Handed from resolveReset to the roll it starts. */
	private PhantomPopupOverlay.Taunt pendingTaunt;
	private String pendingRoom;

	/** Keeps track of which boss room you're in, so a reset knows who to send. */
	@Subscribe
	public void onGameTick(GameTick event)
	{
		if (!runStarted)
		{
			return;
		}
		Player me = client.getLocalPlayer();
		if (me == null)
		{
			return;
		}
		WorldPoint here = me.getWorldLocation();
		int best = Integer.MAX_VALUE;
		for (NPC npc : client.getTopLevelWorldView().npcs())
		{
			RaidBoss boss = RaidBoss.forNpc(npc.getName());
			if (boss == null || npc.getWorldLocation().getPlane() != here.getPlane())
			{
				continue;
			}
			int distance = npc.getWorldLocation().distanceTo2D(here);
			if (distance <= ROOM_RADIUS && distance < best)
			{
				best = distance;
				runBoss = boss;
				runRoom = RaidBoss.roomFor(boss, npc.getName());
			}
		}
	}

	@Subscribe
	public void onActorDeath(ActorDeath event)
	{
		if (runStarted && event.getActor() == client.getLocalPlayer())
		{
			runDied = true;
		}
	}

	private void clearRun()
	{
		runStarted = false;
		runStartAt = 0;
		runLayout = null;
		runCm = false;
		runBoss = null;
		runRoom = null;
		runDied = false;
	}

	/** Whether the game says the current raid is a Challenge Mode. */
	private boolean isChallengeModeRaid()
	{
		return client.getVarbitValue(VarbitID.RAIDS_CHALLENGE_MODE) != 0;
	}

	private void rollPhantom(boolean reset, String layout, boolean cm, int runSeconds)
	{
		FomoData.Roll roll = new FomoData.Roll();
		roll.time = System.currentTimeMillis();
		roll.layout = layout;
		roll.reset = reset;
		roll.cm = cm;
		roll.runSeconds = runSeconds;
		roll.room = reset ? pendingRoom : null;
		int personal = cm ? config.cmPersonalPoints() : config.personalPoints();
		int team = cm ? config.cmTeamPoints() : config.teamPoints();
		int variation = config.pointsVariation();
		if (variation > 0 && personal > 0)
		{
			// Anywhere from -variation to +variation, evenly. The team total moves by the same share.
			int varied = Math.max(0, personal + random.nextInt(2 * variation + 1) - variation);
			team = team > 0 ? (int) Math.round(team * (double) varied / personal) : 0;
			personal = varied;
			roll.points = personal;
		}
		LootSimulator.RaidLoot raidLoot = simulator.roll(personal, team, cm);
		roll.loot = raidLoot.uniques;
		roll.common = raidLoot.common;

		long now = System.currentTimeMillis();
		double sinceLast = lastRerollAt == 0 ? -1 : (now - lastRerollAt) / 1000.0;
		lastRerollAt = now;
		roll.xp = xpFor(roll, RegretSkill.levelFor(data.xp), sinceLast);

		data.add(roll);
		gainXp(roll.xp);
		for (Loot loot : roll.loot)
		{
			long price = priceOf(loot);
			if (price > data.biggestMissGp)
			{
				data.biggestMissGp = price;
				data.biggestMissName = loot.getDisplayName();
			}
		}
		save();
		announce(roll);
	}

	/** Regret XP for a roll at a level, from what its loot is worth today. */
	private long xpFor(FomoData.Roll roll, int level, double sinceLast)
	{
		long gp = 0;
		for (Loot loot : roll.loot)
		{
			gp += priceOf(loot);
		}
		for (FomoData.Drop drop : roll.common)
		{
			gp += (long) itemManager.getItemPrice(drop.item.getItemId()) * drop.quantity;
		}
		boolean purple = !roll.loot.isEmpty();
		boolean pet = roll.loot.contains(Loot.OLMLET);
		return roll.reset
			? RegretSkill.xpForReset(level, gp, purple, pet, sinceLast)
			: RegretSkill.xpForRoll(level, gp, purple, pet, sinceLast);
	}

	/** "That layout" for a reroll, "Finishing that Challenge Mode" for a reset. */
	private static String whatWouldHave(FomoData.Roll roll)
	{
		if (!roll.reset)
		{
			return "That layout would have given you ";
		}
		return roll.cm
			? "Finishing that Challenge Mode would have given you "
			: "Finishing that raid would have given you ";
	}

	private static String footerFor(FomoData.Roll roll)
	{
		String points = roll.points > 0 ? QuantityFormatter.formatNumber(roll.points) + " pts - " : "";
		if (!roll.reset)
		{
			return points + (roll.layout != null ? "Rerolled: " + roll.layout : "Rerolled layout");
		}
		String what = (roll.cm ? "CM reset at " : "Reset at ") + runTime(roll.runSeconds)
			+ (roll.room == null ? "" : " in " + roll.room);
		return points + (roll.layout != null ? what + " - " + roll.layout : what);
	}

	static String runTime(int seconds)
	{
		return String.format("%d:%02d", seconds / 60, seconds % 60);
	}

	private void announce(FomoData.Roll roll)
	{
		List<Loot> loot = roll.loot;
		List<FomoData.Drop> common = roll.common;
		if (loot.isEmpty())
		{
			showCommonChest(common, roll.reset ? Quips.resetCommon(random) : Quips.common(random), pendingTaunt);
			if (config.chatDryRolls() && !common.isEmpty())
			{
				StringBuilder items = new StringBuilder();
				long gp = 0;
				for (FomoData.Drop drop : common)
				{
					if (items.length() > 0)
					{
						items.append(", ");
					}
					items.append(QuantityFormatter.formatNumber(drop.quantity)).append(" x ").append(drop.item.getDisplayName());
					gp += (long) itemManager.getItemPrice(drop.item.getItemId()) * drop.quantity;
				}
				chat(new ChatMessageBuilder()
					.append(ChatColorType.HIGHLIGHT).append(CHAT_PREFIX)
					.append(ChatColorType.NORMAL)
					.append("No purple. " + whatWouldHave(roll) + items
						+ " (" + QuantityFormatter.quantityToStackSize(gp) + " gp). Also not yours.")
					.build());
			}
			return;
		}

		// Items turned off under Rare items still dropped, but get no fanfare.
		List<Loot> hyped = new ArrayList<>();
		for (Loot l : loot)
		{
			if (rareEnabled(l))
			{
				hyped.add(l);
			}
		}

		long total = 0;
		List<int[]> items = new ArrayList<>();
		for (Loot l : loot)
		{
			total += priceOf(l);
			items.add(new int[]{l.getItemId(), 1});
		}
		String value = total > 0 ? "Value: " + QuantityFormatter.quantityToStackSize(total) + " gp" : "Value: priceless";

		if (hyped.isEmpty())
		{
			if (config.showCommonPopup())
			{
				int ms = pendingTaunt == null ? config.commonPopupSeconds() * 1000
					: Math.max(config.commonPopupSeconds() * 1000, TAUNT_POPUP_MS);
				PhantomPopupOverlay.Popup popup = new PhantomPopupOverlay.Popup(items, null, Quips.muted(random), value, null,
					ms, ChambersFomoConfig.FomoSound.NONE);
				popup.taunt = pendingTaunt;
				popupOverlay.show(popup);
			}
			return;
		}

		// One chest per roll, headlined by its rarest wanted item.
		Loot headline = hyped.get(0);
		for (Loot l : hyped)
		{
			if (rank(l) > rank(headline))
			{
				headline = l;
			}
		}
		String quip = roll.reset ? Quips.reset(headline, random) : Quips.forLoot(headline, random);
		if (config.chatMessages())
		{
			for (Loot l : hyped)
			{
				chat(new ChatMessageBuilder()
					.append(ChatColorType.HIGHLIGHT).append(CHAT_PREFIX)
					.append(ChatColorType.NORMAL).append(whatWouldHave(roll))
					.append(Color.MAGENTA, l.getDisplayName())
					.append(ChatColorType.NORMAL).append(" (" + priceText(l) + "). " + (l == headline ? quip : ""))
					.build());
			}
		}
		if (config.showPopup())
		{
			PhantomPopupOverlay.Popup popup = new PhantomPopupOverlay.Popup(
				items, headline, quip, value, footerFor(roll), config.popupSeconds() * 1000, config.sound());
			popup.taunt = pendingTaunt;
			popupOverlay.show(popup);
		}
	}

	/** Whether a rare item gets the full popup, from the Rare items settings. */
	private boolean rareEnabled(Loot loot)
	{
		switch (loot)
		{
			case TWISTED_BOW:
				return config.rareTwistedBow();
			case KODAI_INSIGNIA:
				return config.rareKodai();
			case ELDER_MAUL:
				return config.rareElderMaul();
			case DRAGON_CLAWS:
				return config.rareDragonClaws();
			case ANCESTRAL_HAT:
			case ANCESTRAL_ROBE_TOP:
			case ANCESTRAL_ROBE_BOTTOM:
				return config.rareAncestral();
			case DINHS_BULWARK:
				return config.rareBulwark();
			case DRAGON_HUNTER_CROSSBOW:
				return config.rareDhcb();
			case TWISTED_BUCKLER:
				return config.rareBuckler();
			case DEXTEROUS_PRAYER_SCROLL:
				return config.rareDexScroll();
			case ARCANE_PRAYER_SCROLL:
				return config.rareArcaneScroll();
			case OLMLET:
				return config.rareOlmlet();
			case METAMORPHIC_DUST:
				return config.rareDust();
			case TWISTED_ANCESTRAL_KIT:
				return config.rareKit();
			default:
				return true;
		}
	}

	/** Shows the brief common-loot chest. */
	private void showCommonChest(List<FomoData.Drop> common, String quip, PhantomPopupOverlay.Taunt taunt)
	{
		if (common.isEmpty() || (!config.showCommonPopup() && taunt == null))
		{
			return;
		}
		long total = 0;
		List<int[]> items = new ArrayList<>();
		for (FomoData.Drop drop : common)
		{
			total += (long) itemManager.getItemPrice(drop.item.getItemId()) * drop.quantity;
			items.add(new int[]{drop.item.getItemId(), drop.quantity});
		}
		// A laughing boss needs a few seconds to finish its line.
		int ms = taunt == null ? config.commonPopupSeconds() * 1000
			: Math.max(config.commonPopupSeconds() * 1000, TAUNT_POPUP_MS);
		PhantomPopupOverlay.Popup popup = new PhantomPopupOverlay.Popup(items, null, quip,
			"Value: " + QuantityFormatter.quantityToStackSize(total) + " gp", null,
			ms, ChambersFomoConfig.FomoSound.NONE);
		popup.taunt = taunt;
		popupOverlay.show(popup);
	}

	private static int rank(Loot loot)
	{
		switch (loot.getTier())
		{
			case MEGA:
				return 3;
			case PET:
				return 2;
			case PURPLE:
				return 1;
			default:
				return 0;
		}
	}

	/** Adds Regret XP, shows the drop and announces level-ups. Client thread. */
	private void gainXp(long xp)
	{
		int before = RegretSkill.levelFor(data.xp);
		data.xp = Math.min(RegretSkill.MAX_XP, data.xp + xp);
		int after = RegretSkill.levelFor(data.xp);

		long now = System.currentTimeMillis();
		if (sessionStart == 0)
		{
			sessionStart = now;
		}
		sessionXp += xp;
		sessionRerolls++;

		if (config.showXpDrops())
		{
			xpDropOverlay.drop(xp);
		}
		if (after > before)
		{
			announceLevel(after);
		}
	}

	private void announceLevel(int level)
	{
		String text = level >= RegretSkill.MAX_LEVEL
			? "Congratulations, you've reached the highest possible " + RegretSkill.NAME
				+ " level of 99. You may now buy a Skillcape of Regret. It is not for you."
			: "Congratulations, you've just advanced your " + RegretSkill.NAME + " level. You are now level " + level + ".";
		chat(new ChatMessageBuilder()
			.append(ChatColorType.HIGHLIGHT).append(text)
			.build());
		int volume = Math.round(config.soundVolume() * 127 / 100f);
		if (volume > 0)
		{
			client.playSoundEffect(SoundEffectID.BLING4, volume);
		}
	}

	// ---- Called by the panel's buttons (on the Swing thread) ----

	void resetSession()
	{
		clientThread.invokeLater(() ->
		{
			sessionStart = 0;
			sessionXp = 0;
			sessionRerolls = 0;
			lastRerollAt = 0;
			refreshPanel();
		});
	}

	void resetHistory()
	{
		clientThread.invokeLater(() ->
		{
			data = new FomoData();
			save();
		});
	}

	// ---- Saving and the panel ----

	private void loadData()
	{
		String json = configManager.getRSProfileConfiguration(ChambersFomoConfig.GROUP, DATA_KEY);
		profileLoaded = configManager.getRSProfileKey() != null;
		FomoData loaded = null;
		if (json != null)
		{
			try
			{
				loaded = gson.fromJson(json, FomoData.class);
			}
			catch (RuntimeException e)
			{
				log.warn("Could not read saved Chambers FOMO data", e);
			}
		}
		data = loaded == null ? new FomoData() : loaded.fixNulls();
		if (data.xpVersion < XP_VERSION)
		{
			recomputeXp();
		}
		refreshPanel();
	}

	/** Re-scores every saved reroll with the current XP rates and today's prices. */
	private void recomputeXp()
	{
		long total = 0;
		// Oldest first, so each reroll is scored at the level you were when you made it.
		for (int i = data.history.size() - 1; i >= 0; i--)
		{
			FomoData.Roll roll = data.history.get(i);
			roll.xp = xpFor(roll, RegretSkill.levelFor(total), -1);
			total += roll.xp;
		}
		data.xp = Math.min(RegretSkill.MAX_XP, total);
		data.xpVersion = XP_VERSION;
		if (!data.history.isEmpty())
		{
			save();
		}
	}

	private void save()
	{
		if (configManager.getRSProfileKey() != null)
		{
			configManager.setRSProfileConfiguration(ChambersFomoConfig.GROUP, DATA_KEY, gson.toJson(data));
		}
		refreshPanel();
	}

	/** Builds a snapshot on the client thread (prices need it) and hands it to the panel. */
	private void refreshPanel()
	{
		FomoPanel p = panel;
		if (p == null)
		{
			return;
		}
		FomoData copy = gson.fromJson(gson.toJson(data), FomoData.class).fixNulls();
		Map<Loot, Long> prices = new EnumMap<>(Loot.class);
		for (Loot loot : Loot.values())
		{
			prices.put(loot, priceOf(loot));
		}
		Map<CommonLoot, Long> commonPrices = new EnumMap<>(CommonLoot.class);
		for (CommonLoot loot : CommonLoot.values())
		{
			commonPrices.put(loot, (long) itemManager.getItemPrice(loot.getItemId()));
		}
		boolean cm = config.challengeMode();
		double chance = cm
			? LootSimulator.chanceOfYourPurple(config.cmPersonalPoints(), config.cmTeamPoints())
			: LootSimulator.chanceOfYourPurple(config.personalPoints(), config.teamPoints());
		boolean loaded = profileLoaded;
		FomoPanel.Session session = new FomoPanel.Session(sessionStart, sessionXp, sessionRerolls);
		SwingUtilities.invokeLater(() -> p.update(copy, prices, commonPrices, chance, cm, loaded, session));
	}

	private long priceOf(Loot loot)
	{
		return itemManager.getItemPrice(loot.getItemId());
	}

	private String priceText(Loot loot)
	{
		long price = priceOf(loot);
		if (price <= 0)
		{
			return "priceless, and not yours";
		}
		return QuantityFormatter.quantityToStackSize(price) + " gp";
	}

	private void chat(String message)
	{
		chatMessageManager.queue(QueuedMessage.builder()
			.type(ChatMessageType.GAMEMESSAGE)
			.runeLiteFormattedMessage(message)
			.build());
	}

	/** The combat and puzzle rooms of a scouted raid, in order. */
	private static String layoutOf(Raid raid)
	{
		if (raid == null || raid.getLayout() == null)
		{
			return null;
		}
		Layout layout = raid.getLayout();
		List<String> names = new ArrayList<>();
		for (Room room : layout.getRooms())
		{
			RaidRoom raidRoom = raid.getRoom(room.getPosition());
			if (raidRoom != null && Arrays.asList(RoomType.COMBAT, RoomType.PUZZLE).contains(raidRoom.getType()))
			{
				names.add(raidRoom.getName());
			}
		}
		return names.isEmpty() ? null : String.join(", ", names);
	}

	/** A little glowing purple orb for the sidebar. */
	static BufferedImage icon()
	{
		BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = img.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setPaint(new GradientPaint(0, 0, new Color(225, 160, 255), 16, 16, new Color(110, 20, 170)));
		g.fill(new Ellipse2D.Float(1.5f, 1.5f, 13, 13));
		g.setStroke(new BasicStroke(1.2f));
		g.setColor(new Color(255, 205, 70));
		g.draw(new Ellipse2D.Float(1.5f, 1.5f, 13, 13));
		g.setColor(Color.WHITE);
		g.fill(new Ellipse2D.Float(4.5f, 4f, 3.5f, 3.5f));
		g.dispose();
		return img;
	}
}
