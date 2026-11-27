package com.chambersfomo;

import static org.junit.Assert.assertEquals;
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
		assertEquals(25, RegretSkill.xpForRoll(0, false));
		assertEquals(25 + 3_000, RegretSkill.xpForRoll(300_000, false));
		assertEquals(25 + 500_000, RegretSkill.xpForRoll(0, true));
	}
}
