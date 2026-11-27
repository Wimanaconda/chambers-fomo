package com.chambersfomo;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.runelite.api.gameval.SoundEffectID;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;
import net.runelite.client.config.Units;

@ConfigGroup(ChambersFomoConfig.GROUP)
public interface ChambersFomoConfig extends Config
{
	String GROUP = "chambersfomo";

	@ConfigSection(
		name = "Loot odds",
		description = "How each rerolled layout is treated when it rolls loot",
		position = 0
	)
	String oddsSection = "odds";

	@ConfigSection(
		name = "Popup",
		description = "The phantom purple popup",
		position = 1
	)
	String popupSection = "popup";

	@ConfigSection(
		name = "Rare items",
		description = "Which rare items get the full purple popup. A turned-off item still drops and still counts, it just shows in the quiet chest instead.",
		position = 2,
		closedByDefault = true
	)
	String rareSection = "rare";

	@ConfigItem(
		keyName = "personalPoints",
		name = "Your points",
		description = "The points you would have finished the raid with. Deathless is assumed.",
		section = oddsSection,
		position = 0
	)
	@Range(min = 0, max = 1_000_000)
	default int personalPoints()
	{
		return 30_000;
	}

	@ConfigItem(
		keyName = "teamPoints",
		name = "Team points",
		description = "The whole team's points. Leave at 0 for solo raids.",
		section = oddsSection,
		position = 1
	)
	@Range(min = 0, max = 5_000_000)
	default int teamPoints()
	{
		return 0;
	}

	@ConfigItem(
		keyName = "challengeMode",
		name = "Challenge Mode",
		description = "Also roll the Twisted ancestral colour kit (1/75) and Metamorphic dust (1/400), as if every run were timed",
		section = oddsSection,
		position = 2
	)
	default boolean challengeMode()
	{
		return false;
	}

	@ConfigItem(
		keyName = "showPopup",
		name = "Show popup",
		description = "Show the glowing popup when a rerolled layout would have given a purple",
		section = popupSection,
		position = 0
	)
	default boolean showPopup()
	{
		return true;
	}

	@ConfigItem(
		keyName = "clickToClose",
		name = "Click to close",
		description = "Close the popup as soon as you click the game. The click still goes through to the game.",
		section = popupSection,
		position = 2
	)
	default boolean clickToClose()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showCommonPopup",
		name = "Common loot chest",
		description = "Briefly show the reward chest with the common loot on rerolls without a purple",
		section = popupSection,
		position = 3
	)
	default boolean showCommonPopup()
	{
		return true;
	}

	@ConfigItem(
		keyName = "commonPopupSeconds",
		name = "Common chest duration",
		description = "How long the common loot chest stays up. It never blocks clicks, and the next roll replaces it.",
		section = popupSection,
		position = 4
	)
	@Units(Units.SECONDS)
	@Range(min = 1, max = 10)
	default int commonPopupSeconds()
	{
		return 2;
	}

	@ConfigItem(
		keyName = "popupSeconds",
		name = "Purple popup duration",
		description = "How long the purple chest stays on screen",
		section = popupSection,
		position = 5
	)
	@Units(Units.SECONDS)
	@Range(min = 3, max = 30)
	default int popupSeconds()
	{
		return 9;
	}

	@ConfigItem(
		keyName = "sound",
		name = "Sound",
		description = "The in-game sound played with the purple popup",
		section = popupSection,
		position = 6
	)
	default FomoSound sound()
	{
		return FomoSound.JACKPOT;
	}

	@ConfigItem(
		keyName = "soundVolume",
		name = "Sound volume",
		description = "Volume of the popup sound. It plays even when game sound effects are muted.",
		section = popupSection,
		position = 7
	)
	@Range(max = 100)
	@Units(Units.PERCENT)
	default int soundVolume()
	{
		return 70;
	}

	@ConfigItem(
		keyName = "showXpDrops",
		name = "Regret XP drops",
		description = "Show fake XP drops for the Regret skill when you reroll",
		position = 10
	)
	default boolean showXpDrops()
	{
		return true;
	}

	@ConfigItem(
		keyName = "chatMessages",
		name = "Chat message on purple",
		description = "Post a game chat message when a rerolled layout would have given a purple",
		position = 11
	)
	default boolean chatMessages()
	{
		return true;
	}

	@ConfigItem(
		keyName = "chatDryRolls",
		name = "Chat message on dry rolls",
		description = "Also post the common loot when a rerolled layout would have given no purple",
		position = 12
	)
	default boolean chatDryRolls()
	{
		return false;
	}

	@ConfigItem(
		keyName = "rareTwistedBow",
		name = "Twisted bow",
		description = "The big one. Turning this off is a cry for help.",
		section = rareSection,
		position = 0
	)
	default boolean rareTwistedBow()
	{
		return true;
	}

	@ConfigItem(
		keyName = "rareKodai",
		name = "Kodai insignia",
		description = "The mage weapon piece.",
		section = rareSection,
		position = 1
	)
	default boolean rareKodai()
	{
		return true;
	}

	@ConfigItem(
		keyName = "rareElderMaul",
		name = "Elder maul",
		description = "Big hammer, bigger regret.",
		section = rareSection,
		position = 2
	)
	default boolean rareElderMaul()
	{
		return true;
	}

	@ConfigItem(
		keyName = "rareDragonClaws",
		name = "Dragon claws",
		description = "Spec, spec, gone.",
		section = rareSection,
		position = 3
	)
	default boolean rareDragonClaws()
	{
		return true;
	}

	@ConfigItem(
		keyName = "rareAncestral",
		name = "Ancestral pieces",
		description = "Hat, robe top and robe bottom.",
		section = rareSection,
		position = 4
	)
	default boolean rareAncestral()
	{
		return true;
	}

	@ConfigItem(
		keyName = "rareBulwark",
		name = "Dinh's bulwark",
		description = "For the tanks among us.",
		section = rareSection,
		position = 5
	)
	default boolean rareBulwark()
	{
		return true;
	}

	@ConfigItem(
		keyName = "rareDhcb",
		name = "Dragon hunter crossbow",
		description = "Dragons everywhere breathe a sigh of relief.",
		section = rareSection,
		position = 6
	)
	default boolean rareDhcb()
	{
		return true;
	}

	@ConfigItem(
		keyName = "rareBuckler",
		name = "Twisted buckler",
		description = "A shield made of regret.",
		section = rareSection,
		position = 7
	)
	default boolean rareBuckler()
	{
		return true;
	}

	@ConfigItem(
		keyName = "rareDexScroll",
		name = "Dexterous prayer scroll",
		description = "Rigour. Technically purple.",
		section = rareSection,
		position = 8
	)
	default boolean rareDexScroll()
	{
		return true;
	}

	@ConfigItem(
		keyName = "rareArcaneScroll",
		name = "Arcane prayer scroll",
		description = "Augury. Also technically purple.",
		section = rareSection,
		position = 9
	)
	default boolean rareArcaneScroll()
	{
		return true;
	}

	@ConfigItem(
		keyName = "rareOlmlet",
		name = "Olmlet",
		description = "The tiny Olm that follows you home. Or would have.",
		section = rareSection,
		position = 10
	)
	default boolean rareOlmlet()
	{
		return true;
	}

	@ConfigItem(
		keyName = "rareDust",
		name = "Metamorphic dust",
		description = "Challenge Mode only.",
		section = rareSection,
		position = 11
	)
	default boolean rareDust()
	{
		return true;
	}

	@ConfigItem(
		keyName = "rareKit",
		name = "Twisted ancestral colour kit",
		description = "Challenge Mode only.",
		section = rareSection,
		position = 12
	)
	default boolean rareKit()
	{
		return true;
	}

	@Getter
	@RequiredArgsConstructor
	enum FomoSound
	{
		JACKPOT("Jackpot (bling + coins)", new int[]{SoundEffectID.BLING, SoundEffectID.BLING3, SoundEffectID.COINS_JINGLE_2}, new int[]{0, 450, 900}),
		BLING("Bling", new int[]{SoundEffectID.BLING}, new int[]{0}),
		BLING_2("Bling 2", new int[]{SoundEffectID.BLING2}, new int[]{0}),
		BLING_3("Bling 3", new int[]{SoundEffectID.BLING3}, new int[]{0}),
		BLING_4("Bling 4", new int[]{SoundEffectID.BLING4}, new int[]{0}),
		DOUBLE_BLING("Double bling", new int[]{SoundEffectID.BLING, SoundEffectID.BLING2}, new int[]{0, 350}),
		COINS("Coins", new int[]{SoundEffectID.COINS_JINGLE_2}, new int[]{0}),
		NONE("None", new int[0], new int[0]);

		private final String label;
		/** Sound effect ids, played in order. */
		private final int[] ids;
		/** When each one plays, in ms after the popup appears. */
		private final int[] delaysMs;

		@Override
		public String toString()
		{
			return label;
		}
	}
}
