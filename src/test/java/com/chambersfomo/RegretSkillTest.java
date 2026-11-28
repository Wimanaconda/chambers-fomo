package com.chambersfomo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class RegretSkillTest
{
	@Test
	public void usesTheRealXpCurve()
	{
		assertEquals(0, RegretSkill.xpForLevel(1));
		assertEquals(83, RegretSkill.xpForLevel(2));
		assertEquals(6_517_253, RegretSkill.xpForLevel(92));
		assertEquals(13_034_431, RegretSkill.xpForLevel(99));
	}

	@Test
	public void levelsFromXp()
	{
		assertEquals(1, RegretSkill.levelFor(0));
		assertEquals(1, RegretSkill.levelFor(82));
		assertEquals(2, RegretSkill.levelFor(83));
		assertEquals(98, RegretSkill.levelFor(13_034_430));
		assertEquals(99, RegretSkill.levelFor(13_034_431));
		assertEquals(99, RegretSkill.levelFor(200_000_000));
	}

	@Test
	public void xpForARollAtTheTop()
	{
		assertEquals(250, RegretSkill.xpForRoll(99, 0, false, false, -1));
		assertEquals(250 + 120, RegretSkill.xpForRoll(99, 300_000, false, false, -1));
		// Common loot bonus caps at 160, purples at 1,000.
		assertEquals(410, RegretSkill.xpForRoll(99, 50_000_000, false, false, -1));
		assertEquals(1_250, RegretSkill.xpForRoll(99, 1_500_000_000, true, false, -1));
		assertEquals(250 + 1_000, RegretSkill.xpForRoll(99, 0, true, true, -1));
		// Twice as fast as the full-XP pace gives half.
		assertEquals(205, RegretSkill.xpForRoll(99, 50_000_000, false, false, 13.5));
	}

	@Test
	public void lowLevelsEarnLess()
	{
		assertEquals(6_000, RegretSkill.maxXpPerHour(1));
		assertEquals(31_000, RegretSkill.maxXpPerHour(50));
		assertEquals(55_000, RegretSkill.maxXpPerHour(90));
		assertEquals(55_000, RegretSkill.maxXpPerHour(99));
		assertEquals(45, RegretSkill.xpForRoll(1, 50_000_000, false, false, -1));
		assertTrue(RegretSkill.xpForRoll(40, 50_000_000, false, false, -1)
			< RegretSkill.xpForRoll(60, 50_000_000, false, false, -1));
	}

	@Test
	public void ratesNeverBeatTheLevelCeiling()
	{
		// Rerolling at different speeds with rich common loot, for an hour.
		for (int level : new int[]{1, 30, 60, 99})
		{
			for (double gap : new double[]{5, 15, 27, 45})
			{
				long xp = 0;
				for (double t = 0; t < 3600; t += gap)
				{
					xp += RegretSkill.xpForRoll(level, 10_000_000, false, false, t == 0 ? -1 : gap);
				}
				assertTrue("level " + level + " gap " + gap + "s gave " + xp,
					xp <= RegretSkill.maxXpPerHour(level) * 1.02);
			}
		}
	}

	@Test
	public void ninetyNineTakesAboutAsLongAsAgility()
	{
		double hours = 0;
		for (int level = 1; level < 99; level++)
		{
			hours += (RegretSkill.xpForLevel(level + 1) - RegretSkill.xpForLevel(level))
				/ (double) RegretSkill.maxXpPerHour(level);
		}
		assertTrue("hours to 99: " + hours, hours > 230 && hours < 280);
	}

	@Test
	public void resetsGiveABitMoreThanRerolls()
	{
		assertEquals(574, RegretSkill.xpForReset(99, 50_000_000, false, false, -1));
		assertTrue(RegretSkill.xpForReset(50, 0, false, false, -1) > RegretSkill.xpForRoll(50, 0, false, false, -1));
		// A reset seconds after the last roll is still throttled.
		assertTrue(RegretSkill.xpForReset(99, 0, false, false, 5) < RegretSkill.xpForRoll(99, 0, false, false, -1));
	}
}
