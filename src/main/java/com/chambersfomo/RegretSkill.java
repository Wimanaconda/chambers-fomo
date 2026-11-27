package com.chambersfomo;

/**
 * The fake "Regret" skill. It levels on the same XP curve as a real skill,
 * from 1 to 99, and caps at 200M XP.
 *
 * XP for a reroll is a flat amount for the effort of scouting, plus 1 XP per
 * 100 gp the layout would have given you.
 */
final class RegretSkill
{
	static final String NAME = "Regret";
	static final int MAX_LEVEL = 99;
	static final long MAX_XP = 200_000_000L;
	static final int XP_PER_REROLL = 25;
	static final int GP_PER_XP = 100;
	/** Untradeable pets have no price, so they get a flat bonus instead. */
	static final int PET_BONUS_XP = 500_000;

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

	static long xpForRoll(long gpValue, boolean pet)
	{
		return XP_PER_REROLL + Math.max(0, gpValue) / GP_PER_XP + (pet ? PET_BONUS_XP : 0);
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
