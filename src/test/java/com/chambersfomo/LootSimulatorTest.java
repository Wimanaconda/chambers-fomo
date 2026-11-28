package com.chambersfomo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;
import java.util.EnumMap;
import java.util.Map;
import java.util.Random;
import org.junit.Test;

public class LootSimulatorTest
{
	@Test
	public void tableWeightsAddUp()
	{
		int normal = 0;
		int cm = 0;
		for (Loot loot : Loot.values())
		{
			normal += loot.getWeight();
			cm += loot.getWeightCm();
		}
		assertEquals(Loot.TABLE_TOTAL, normal);
		assertEquals(Loot.TABLE_TOTAL_CM, cm);
		assertEquals(60, normal);
		assertEquals(56, cm);
	}

	@Test
	public void commonTableHas33Items()
	{
		int onTable = 0;
		for (CommonLoot loot : CommonLoot.values())
		{
			if (loot.onTable())
			{
				onTable++;
			}
		}
		assertEquals(CommonLoot.TABLE_SIZE, onTable);
	}

	@Test
	public void uniqueChanceMatchesPublishedRate()
	{
		assertEquals(0.01, LootSimulator.uniqueChance(8676), 1e-9);
		// Capped at 570,000 points, which is 65.7%.
		assertEquals(0.657, LootSimulator.uniqueChance(10_000_000), 0.001);
	}

	@Test
	public void soloRaidHitsAtTheExpectedRate()
	{
		LootSimulator sim = new LootSimulator(new Random(1));
		int raids = 200_000;
		int hits = 0;
		for (int i = 0; i < raids; i++)
		{
			LootSimulator.RaidLoot loot = sim.roll(30_000, 0, false);
			if (loot.uniques.stream().anyMatch(l -> l.getWeight() > 0))
			{
				hits++;
			}
		}
		double expected = 30_000 / 867_600.0;
		assertEquals(expected, hits / (double) raids, 0.002);
		assertEquals(expected, LootSimulator.chanceOfYourPurple(30_000, 0), 1e-9);
	}

	@Test
	public void teamShareLowersYourOdds()
	{
		// A third of the points in a 90k team raid is the same as 30k solo for the first roll.
		assertEquals(LootSimulator.chanceOfYourPurple(30_000, 0),
			LootSimulator.chanceOfYourPurple(30_000, 90_000), 1e-9);
		// Same team, smaller share: worse odds.
		assertTrue(LootSimulator.chanceOfYourPurple(10_000, 90_000) < LootSimulator.chanceOfYourPurple(30_000, 90_000));
	}

	@Test
	public void tableDistributionFollowsWeights()
	{
		for (boolean cm : new boolean[]{false, true})
		{
			LootSimulator sim = new LootSimulator(new Random(7));
			Map<Loot, Integer> counts = new EnumMap<>(Loot.class);
			int n = 600_000;
			for (int i = 0; i < n; i++)
			{
				counts.merge(sim.rollTable(cm), 1, Integer::sum);
			}
			for (Loot loot : Loot.values())
			{
				double expected = cm ? loot.getWeightCm() / 56.0 : loot.getWeight() / 60.0;
				assertEquals(loot.name(), expected, counts.getOrDefault(loot, 0) / (double) n, 0.003);
			}
		}
	}

	@Test
	public void commonLootIsTwoDifferentItemsOnlyWithoutAPurple()
	{
		LootSimulator sim = new LootSimulator(new Random(3));
		int clues = 0;
		int dry = 0;
		for (int i = 0; i < 50_000; i++)
		{
			LootSimulator.RaidLoot loot = sim.roll(30_000, 0, false);
			if (loot.uniques.isEmpty())
			{
				dry++;
				long tableItems = loot.common.stream().filter(d -> d.item.onTable()).count();
				assertEquals(2, tableItems);
				assertNotEquals(loot.common.get(0).item, loot.common.get(1).item);
				clues += loot.common.size() - 2;
			}
			else
			{
				assertTrue(loot.common.isEmpty());
			}
		}
		assertEquals(1 / 12.0, clues / (double) dry, 0.006);
	}

	@Test
	public void commonQuantityScalesWithPoints()
	{
		// 131,071 / 3,640 = 36 points per death rune.
		assertEquals(833, CommonLoot.DEATH_RUNE.quantity(30_000));
		assertEquals(3640, CommonLoot.DEATH_RUNE.quantity(131_071));
		assertEquals(3640, CommonLoot.DEATH_RUNE.quantity(500_000));
		assertEquals(1, CommonLoot.RUNITE_ORE.quantity(100));
		assertEquals(1, CommonLoot.DARK_RELIC.quantity(30_000));
		assertEquals(65535, CommonLoot.PURE_ESSENCE.quantity(131_071));
	}

	@Test
	public void soloChallengeModeAt60kPoints()
	{
		// 60,000 / 8,676 = 6.92% for one solo CM.
		assertEquals(0.0692, LootSimulator.chanceOfYourPurple(60_000, 0), 0.0001);
	}
}
