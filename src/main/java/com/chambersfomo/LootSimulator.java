package com.chambersfomo;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Rolls the rare rewards of one deathless Chambers of Xeric completion,
 * using the published rates:
 * <ul>
 * <li>Every 8,675 team points gives 1% chance of a unique, capped at
 * 570,000 points (65.7%) per roll. Points past the cap roll again, up to six uniques.</li>
 * <li>Each unique goes to a player weighted by their share of the points.</li>
 * <li>The item comes from the weighted table (out of 69).</li>
 * <li>Each unique you receive carries a 1/53 Olmlet roll.</li>
 * <li>A timed Challenge Mode completion has a 1/75 kit and a 1/400 dust chance.</li>
 * </ul>
 */
public final class LootSimulator
{
	public static final double POINTS_PER_PERCENT = 8675.0;
	public static final int POINTS_CAP_PER_ROLL = 570_000;
	public static final int MAX_UNIQUES = 6;
	public static final int OLMLET_RATE = 53;
	public static final int KIT_RATE = 75;
	public static final int DUST_RATE = 400;

	private final Random random;

	public LootSimulator(Random random)
	{
		this.random = random;
	}

	/** The chance one unique roll hits for the given points (already capped). */
	public static double uniqueChance(int points)
	{
		return Math.min(points, POINTS_CAP_PER_ROLL) / (POINTS_PER_PERCENT * 100.0);
	}

	/**
	 * The chance that a raid gives you at least one unique, for display.
	 */
	public static double chanceOfYourPurple(int personalPoints, int teamPoints)
	{
		int team = Math.max(teamPoints, personalPoints);
		if (team <= 0)
		{
			return 0;
		}
		double share = personalPoints / (double) team;
		double none = 1.0;
		int left = team;
		for (int i = 0; i < MAX_UNIQUES && left > 0; i++)
		{
			none *= 1.0 - uniqueChance(left) * share;
			left -= POINTS_CAP_PER_ROLL;
		}
		return 1.0 - none;
	}

	/**
	 * Rolls one raid and returns the rare loot that went to you (usually nothing).
	 *
	 * @param personalPoints your points
	 * @param teamPoints the whole team's points; a value below personalPoints means solo
	 */
	public List<Loot> roll(int personalPoints, int teamPoints, boolean challengeMode)
	{
		List<Loot> drops = new ArrayList<>();
		int team = Math.max(teamPoints, personalPoints);
		if (team <= 0)
		{
			return drops;
		}

		double share = personalPoints / (double) team;
		int left = team;
		for (int i = 0; i < MAX_UNIQUES && left > 0; i++)
		{
			if (random.nextDouble() < uniqueChance(left) && random.nextDouble() < share)
			{
				drops.add(rollTable());
				if (random.nextInt(OLMLET_RATE) == 0)
				{
					drops.add(Loot.OLMLET);
				}
			}
			left -= POINTS_CAP_PER_ROLL;
		}

		if (challengeMode)
		{
			if (random.nextInt(KIT_RATE) == 0)
			{
				drops.add(Loot.TWISTED_ANCESTRAL_KIT);
			}
			if (random.nextInt(DUST_RATE) == 0)
			{
				drops.add(Loot.METAMORPHIC_DUST);
			}
		}
		return drops;
	}

	/** Picks one item from the weighted unique table. */
	public Loot rollTable()
	{
		int pick = random.nextInt(Loot.TABLE_TOTAL);
		for (Loot loot : Loot.values())
		{
			pick -= loot.getWeight();
			if (pick < 0)
			{
				return loot;
			}
		}
		throw new IllegalStateException("unique table weights do not add up to " + Loot.TABLE_TOTAL);
	}
}
