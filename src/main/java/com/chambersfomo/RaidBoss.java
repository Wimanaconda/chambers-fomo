package com.chambersfomo;

import java.util.Random;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.runelite.api.gameval.ItemID;

/**
 * The room you reset a Challenge Mode in, and the tiny boss (a metamorphic Olmlet
 * form) that turns up by the chest to laugh about it.
 */
@Getter
@RequiredArgsConstructor
enum RaidBoss
{
	TEKTON("Tekton", "Tektiny", ItemID.TEKTONPET, ItemID.TEKTONENRAGEDPET,
		new String[]{"Tekton", "Tekton (enraged)"},
		new String[]{
			"I won't tell anyone that just happened.",
			"Bad Tekton? I thought I was great.",
			"Hammer time is over. Loot time too.",
			"Back to the anvil with me. Back to the bank with you.",
			"You reset on ME? I'm the easy one.",
		},
		new String[]{
			"I won't tell anyone that just happened. *clang*",
			"That's not a speedrun, that's a lie-down.",
			"I hit you once and you quit the whole raid?",
		}),
	VESPULA("Vespula", "Vespina", ItemID.VESPULAPET, ItemID.VESPULAFLYINGPET,
		new String[]{"Vespula", "Abyssal portal", "Lux grub", "Vespine soldier"},
		new String[]{
			"Bzzz! I won't tell anyone that just happened.",
			"The portal survived. Your run didn't.",
			"Buzz off. The purple's mine now.",
			"You couldn't even feed the grubs.",
		},
		new String[]{
			"Stung, died, reset. A classic.",
			"Bzz bzz bzz! That was the funny bit.",
		}),
	VANGUARDS("Vanguards", "Vanguard", ItemID.VANGUARDPET, ItemID.VANGUARDPET,
		new String[]{"Vanguard"},
		new String[]{
			"We won't tell anyone that just happened. All three of us.",
			"Ranger, mager, melee... and a quitter.",
			"You hit us unevenly. We reset too, you know.",
		},
		new String[]{
			"Three of us. One of you. Zero of you, actually.",
			"We won't tell anyone. We're still laughing though.",
		}),
	VASA("Vasa Nistirio", "Vasa Minirio", ItemID.VASAPET, ItemID.VASAPET,
		new String[]{"Vasa Nistirio", "Glowing crystal"},
		new String[]{
			"I won't tell anyone that just happened. I'm a rock.",
			"Crystals: 4. You: 0.",
			"I teleported you once and you gave up?",
		},
		new String[]{
			"Rock beats speedrunner.",
			"I won't tell anyone. Rocks can't talk. Mostly.",
		}),
	MUTTADILES("Muttadiles", "Puppadile", ItemID.DOGADILEPET, ItemID.DOGADILEPET,
		new String[]{"Muttadile"},
		new String[]{
			"Snap snap! I won't tell anyone.",
			"Mum ate the meat tree. You ate the reset.",
			"You left before Mum even got hungry.",
		},
		new String[]{
			"Mum says you were delicious.",
			"Snap! That was you. Snapped.",
		}),
	/** Every other room: Olm's baby saw the whole thing. */
	OLM("the chambers", "Olmlet", ItemID.OLMPET, ItemID.OLMPET,
		new String[]{"Great Olm", "Lizardman shaman", "Skeletal Mystic", "Guardian", "Ice demon", "Deathly ranger", "Deathly mage", "Jewelled Crab"},
		new String[]{
			"I won't tell anyone that just happened.",
			"Hehehe. Dad says thanks for the loot.",
			"I saw that. I see everything. I'm mostly eyes.",
			"Your splits were fine. Your nerve wasn't.",
		},
		new String[]{
			"I won't tell anyone you died there. Hehehe.",
			"Dad didn't even need to wake up for that one.",
		});

	/** The room name used in the panel and footer. */
	private final String room;
	/** The tiny boss doing the laughing. */
	private final String miniName;
	private final int itemId;
	/** The angrier form, used when you died before resetting. */
	private final int angryItemId;
	private final String[] npcNames;
	private final String[] lines;
	private final String[] diedLines;

	/** The boss whose room an NPC belongs to, or null if it is not one we know. */
	static RaidBoss forNpc(String name)
	{
		if (name == null)
		{
			return null;
		}
		for (RaidBoss boss : values())
		{
			for (String n : boss.npcNames)
			{
				if (n.equalsIgnoreCase(name))
				{
					return boss;
				}
			}
		}
		return null;
	}

	/** The room name for an NPC, which for Olmlet's rooms is the NPC's own room. */
	static String roomFor(RaidBoss boss, String npcName)
	{
		if (boss != OLM)
		{
			return boss.room;
		}
		switch (npcName)
		{
			case "Great Olm":
				return "Olm";
			case "Lizardman shaman":
				return "Shamans";
			case "Skeletal Mystic":
				return "Mystics";
			case "Guardian":
				return "Guardians";
			case "Ice demon":
				return "Ice demon";
			case "Jewelled Crab":
				return "Crabs";
			default:
				return npcName;
		}
	}

	String line(boolean died, Random random)
	{
		String[] pool = died && random.nextInt(3) > 0 ? diedLines : lines;
		return pool[random.nextInt(pool.length)];
	}
}
