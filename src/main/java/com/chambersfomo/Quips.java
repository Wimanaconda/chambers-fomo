package com.chambersfomo;

import java.util.Random;

/** The lines shown under a phantom drop. */
final class Quips
{
	private static final String[] GENERIC = {
		"Ouuuuu sorry, this actually isn't for you..",
		"Wow! Look at that! Anyway, it's gone now.",
		"This one was yours. Was. Past tense.",
		"Congratulations to whoever runs that layout next!",
		"The Great Olm wanted you to have this. You said 'nah, bad layout'.",
		"Purple light! ...for a raid that never happened.",
		"Imagine the clan broadcast. Keep imagining.",
		"You rerolled this. On purpose. With your own hands.",
		"Xeric has noted your lack of commitment.",
		"Hope that Vasa-free layout was worth it.",
		"Not for you, champ. Not for you.",
		"Smell that? That's the smell of a purple leaving.",
		"Loot is temporary. Regret is forever.",
		"Somewhere, a pker felt a great disturbance.",
		"Your collection log just sighed audibly.",
		"Plot twist: you were never going to click the chest.",
		"Filed under: things you'll think about at 3am.",
		"It's okay. The next layout will be better. (It won't.)",
		"Ooooh shiny! Hands off, it's not yours.",
		"That's a lovely purple. It belongs to the void now.",
	};

	private static final String[] MEGA = {
		"A TWISTED BOW. You rerolled a TWISTED BOW.",
		"Ouuuuu sorry, this actually isn't for you.. It really, REALLY isn't.",
		"Your bank was about to be very different. Was.",
		"Tekton-first layout? Fine. You only gave up a tbow for it.",
		"Please sit down before reading the GE price.",
		"The rarest item in the chambers. Gone. Like your hope.",
		"In an alternate timeline, you are posting this on Reddit right now.",
	};

	private static final String[] SCROLL = {
		"Ouuuuu sorry, this actually isn't for you.. Honestly, no great loss.",
		"A prayer scroll. You dodged a dust-coloured bullet.",
		"Purple? Technically. Exciting? Debatable.",
		"The purple everyone pretends to be happy about.",
		"Congrats on not getting a scroll! Wait.",
		"Even in your imagination, it's a scroll.",
	};

	private static final String[] PET = {
		"A tiny Olm would have followed you home. It's staying here.",
		"PET! Ouuuuu sorry, this little guy isn't for you..",
		"Olmlet looked at you with its big eyes. You rerolled it.",
		"No pet for you. The Olmlet has chosen a better owner.",
		"You'd have had a pet. You'd have NAMED it.",
	};

	private static final String[] COMMON = {
		"Not yours either.",
		"Also not for you.",
		"You couldn't even keep the runes.",
		"Imagine. Just imagine.",
		"Rerolled into the void.",
		"Somebody else's herb run now.",
		"Gone, like your Vasa-free dreams.",
		"Xeric thanks you for your donation.",
	};

	/** For raids that were started and then reset. */
	private static final String[] RESET = {
		"Bad Tekton? Tekton wasn't the problem.",
		"You reset the run. The loot did not reset with you.",
		"Ouuuuu sorry, this run actually wasn't for you..",
		"Off PB pace. Way off purple pace now.",
		"That Tekton was fine. You just didn't believe in it.",
		"Left the chat, left the loot.",
		"The timer stopped. The regret didn't.",
		"Speedrunners reset runs. Runs reset speedrunners.",
		"Should've just finished it. Olm was right there. Kind of.",
		"A slow run with a purple is still a purple. Was.",
		"Reset for the PB, lost the drop. Classic.",
		"Your splits looked bad. Your loot looked great.",
	};

	private static final String[] RESET_MEGA = {
		"You reset a TWISTED BOW run. For a split.",
		"Imagine telling your clan you reset a tbow for a Tekton.",
		"The run was slow. The bow was fast. Gone.",
	};

	private static final String[] RESET_COMMON = {
		"Reset the run, kept nothing.",
		"Not even the herbs survived the reset.",
		"Reset. Again.",
		"The chest stays shut for quitters.",
		"Bad split, worse loot. Also not yours.",
	};

	/** For rare items the player turned off: they still dropped, just without the fanfare. */
	private static final String[] MUTED = {
		"You said you didn't care about this one. Sure.",
		"Muted. Still not yours.",
		"Not on your list. Not in your bank either.",
		"Filtered out, like your hopes.",
	};

	static String muted(Random random)
	{
		return MUTED[random.nextInt(MUTED.length)];
	}

	static String common(Random random)
	{
		return COMMON[random.nextInt(COMMON.length)];
	}

	static String reset(Loot headline, Random random)
	{
		String[] lines = headline != null && headline.getTier() == Loot.Tier.MEGA && random.nextBoolean() ? RESET_MEGA : RESET;
		return lines[random.nextInt(lines.length)];
	}

	static String resetCommon(Random random)
	{
		return RESET_COMMON[random.nextInt(RESET_COMMON.length)];
	}

	private Quips()
	{
	}

	static String forLoot(Loot loot, Random random)
	{
		String[] lines;
		switch (loot.getTier())
		{
			case MEGA:
				lines = MEGA;
				break;
			case SCROLL:
				lines = SCROLL;
				break;
			case PET:
				lines = PET;
				break;
			default:
				lines = GENERIC;
		}
		return lines[random.nextInt(lines.length)];
	}
}
