package com.chambersfomo;

/**
 * The fake "Regret" skill. It uses the same XP table as a real skill: level 99
 * at 13,034,431 XP, with XP going on to 200M.
 *
 * Rates are tuned like Agility: slow at level 1 and climbing as you level, the way
 * better courses unlock, until they top out around 55k XP/hr in the 90s:
 * <ul>
 * <li>At the top, each reroll gives {@link #BASE_XP}, plus 1 XP per {@link #GP_PER_BONUS_XP} gp
 * the layout would have given you. The bonus caps at {@link #MAX_COMMON_BONUS_XP} for common
 * loot, so a normal reroll is at most 410 XP, and at {@link #MAX_PURPLE_BONUS_XP} with a purple.</li>
 * <li>Below the top, all of that is scaled down by {@link #rateMultiplier(int)}.</li>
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
	/**
	 * A reset raid gives this much more than a reroll: you sat through part of a run
	 * first, so resets come much slower than rerolls and never beat the reroll rate.
	 */
	static final double RESET_XP_MULTIPLIER = 1.4;

	/** The XP/hr ceiling at the top, which every level's rate is a share of. */
	static final int TOP_XP_PER_HOUR = 55_000;

	/**
	 * Max XP/hr by level, like moving up Agility courses: {level, XP/hr} points,
	 * with straight lines between them.
	 */
	private static final int[][] RATE_BY_LEVEL = {
		{1, 6_000},
		{10, 9_000},
		{20, 13_000},
		{30, 18_000},
		{40, 24_000},
		{50, 31_000},
		{60, 38_000},
		{70, 44_000},
		{80, 49_000},
		{90, 55_000},
		{99, 55_000},
	};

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
	 * @param level your Regret level before this reroll
	 * @param gpValue what the layout's loot is worth
	 * @param purple whether it had a purple (or pet, dust or kit)
	 * @param pet whether it had an Olmlet
	 * @param secondsSinceLast seconds since the previous reroll; a negative value means
	 * there was none this session, which gives full XP
	 */
	static long xpForRoll(int level, long gpValue, boolean purple, boolean pet, double secondsSinceLast)
	{
		int cap = purple ? MAX_PURPLE_BONUS_XP : MAX_COMMON_BONUS_XP;
		double xp = BASE_XP + Math.min(cap, Math.max(0, gpValue) / GP_PER_BONUS_XP) + (pet ? PET_BONUS_XP : 0);
		xp *= rateMultiplier(level);
		if (secondsSinceLast >= 0 && secondsSinceLast < FULL_XP_SECONDS)
		{
			xp = xp * secondsSinceLast / FULL_XP_SECONDS;
		}
		return Math.max(1, Math.round(xp));
	}

	/** XP for one reset raid: like a reroll, but {@link #RESET_XP_MULTIPLIER} times as much. */
	static long xpForReset(int level, long gpValue, boolean purple, boolean pet, double secondsSinceLast)
	{
		return Math.round(xpForRoll(level, gpValue, purple, pet, secondsSinceLast) * RESET_XP_MULTIPLIER);
	}

	/** The max XP/hr at a level. */
	static int maxXpPerHour(int level)
	{
		int l = Math.max(1, Math.min(MAX_LEVEL, level));
		for (int i = 1; i < RATE_BY_LEVEL.length; i++)
		{
			int[] lo = RATE_BY_LEVEL[i - 1];
			int[] hi = RATE_BY_LEVEL[i];
			if (l <= hi[0])
			{
				return lo[1] + (hi[1] - lo[1]) * (l - lo[0]) / (hi[0] - lo[0]);
			}
		}
		return TOP_XP_PER_HOUR;
	}

	/** This level's share of the top rate, from about 0.11 at level 1 to 1 in the 90s. */
	static double rateMultiplier(int level)
	{
		return maxXpPerHour(level) / (double) TOP_XP_PER_HOUR;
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
