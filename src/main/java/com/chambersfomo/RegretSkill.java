package com.chambersfomo;

/**
 * The fake "Regret" skill. It uses the same XP table as a real skill: level 99
 * at 13,034,431 XP, with XP going on to 200M.
 *
 * Rates are tuned like Agility, topping out around 55k XP/hr:
 * <ul>
 * <li>Each reroll gives {@link #BASE_XP}, plus 1 XP per {@link #GP_PER_BONUS_XP} gp the
 * layout would have given you. The bonus caps at {@link #MAX_COMMON_BONUS_XP} for common
 * loot, so a normal reroll is at most 410 XP, and at {@link #MAX_PURPLE_BONUS_XP} with a purple.</li>
 * <li>A reroll faster than {@link #FULL_XP_SECONDS} seconds after the last one gives
 * proportionally less, so spamming can't beat about 133 rerolls' worth an hour
 * (about 55k XP/hr). Purples and the pet are rare spikes on top, like a lucky lap.</li>
 * </ul>
 */
final class RegretSkill
{
	static final String NAME = "Regret";
	static final int MAX_LEVEL = 99;
	static final long MAX_XP = 200_000_000L;

	static final int BASE_XP = 250;
	static final int GP_PER_BONUS_XP = 2_500;
	static final int MAX_COMMON_BONUS_XP = 160;
	static final int MAX_PURPLE_BONUS_XP = 1_000;
	/** Untradeable pets have no price, so they give a flat bonus instead. */
	static final int PET_BONUS_XP = 1_000;
	static final int FULL_XP_SECONDS = 27;

	/** XP needed for each level; index 1 is level 1. */
	private static final long[] XP_FOR_LEVEL = new long[MAX_LEVEL + 1];

	static
	{
		double points = 0;
		for (int level = 1; level <= MAX_LEVEL; level++)
		{
			XP_FOR_LEVEL[level] = (long) Math.floor(points / 4);
			points += Math.floor(level + 300 * Math.pow(2, level / 7.0));
		}
	}

	private RegretSkill()
	{
	}

	/**
	 * XP for one reroll.
	 *
	 * @param gpValue what the layout's loot is worth
	 * @param purple whether it had a purple (or pet, dust or kit)
	 * @param pet whether it had an Olmlet
	 * @param secondsSinceLast seconds since the previous reroll; a negative value means
	 * there was none this session, which gives full XP
	 */
	static long xpForRoll(long gpValue, boolean purple, boolean pet, double secondsSinceLast)
	{
		int cap = purple ? MAX_PURPLE_BONUS_XP : MAX_COMMON_BONUS_XP;
		long xp = BASE_XP + Math.min(cap, Math.max(0, gpValue) / GP_PER_BONUS_XP) + (pet ? PET_BONUS_XP : 0);
		if (secondsSinceLast >= 0 && secondsSinceLast < FULL_XP_SECONDS)
		{
			xp = Math.round(xp * secondsSinceLast / FULL_XP_SECONDS);
		}
		return Math.max(1, xp);
	}

	static int levelFor(long xp)
	{
		for (int level = MAX_LEVEL; level > 1; level--)
		{
			if (xp >= XP_FOR_LEVEL[level])
			{
				return level;
			}
		}
		return 1;
	}

	static long xpForLevel(int level)
	{
		return XP_FOR_LEVEL[Math.max(1, Math.min(MAX_LEVEL, level))];
	}
}
