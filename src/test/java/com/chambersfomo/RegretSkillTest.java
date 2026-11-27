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
	public void xpForARoll()
	{
		assertEquals(250, RegretSkill.xpForRoll(0, false, false, -1));
		assertEquals(250 + 120, RegretSkill.xpForRoll(300_000, false, false, -1));
		// Common loot bonus caps at 160, purples at 1,000.
		assertEquals(410, RegretSkill.xpForRoll(50_000_000, false, false, -1));
		assertEquals(1_250, RegretSkill.xpForRoll(1_500_000_000, true, false, -1));
		assertEquals(250 + 1_000, RegretSkill.xpForRoll(0, true, true, -1));
		// Twice as fast as the full-XP pace gives half.
		assertEquals(205, RegretSkill.xpForRoll(50_000_000, false, false, 13.5));
	}

	@Test
	public void ratesCapNear55kAnHour()
	{
		// Rerolling every few seconds with rich common loot, for an hour.
		for (double gap : new double[]{5, 15, 27, 45})
		{
			long xp = 0;
			for (double t = 0; t < 3600; t += gap)
			{
				xp += RegretSkill.xpForRoll(10_000_000, false, false, t == 0 ? -1 : gap);
			}
			assertTrue("gap " + gap + "s gave " + xp, xp <= 56_000);
		}
		// About 238 hours of max-rate rerolling for 99, like Agility.
		double hoursTo99 = RegretSkill.xpForLevel(99) / 54_666.0;
		assertTrue(hoursTo99 > 200 && hoursTo99 < 260);
	}
}
