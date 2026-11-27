package com.chambersfomo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.junit.Test;

public class LootSimulatorTest
{
	@Test
	public void tableWeightsAddUpTo69()
	{
		int total = 0;
		for (Loot loot : Loot.values())
		{
			total += loot.getWeight();
		}
		assertEquals(Loot.TABLE_TOTAL, total);
	}

	@Test
	public void uniqueChanceMatchesPublishedRate()
	{
		assertEquals(0.01, LootSimulator.uniqueChance(8675), 1e-9);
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
			List<Loot> loot = sim.roll(30_000, 0, false);
			if (loot.stream().anyMatch(l -> l.getWeight() > 0))
			{
				hits++;
			}
		}
		double expected = 30_000 / 867_500.0;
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
		LootSimulator sim = new LootSimulator(new Random(7));
		Map<Loot, Integer> counts = new EnumMap<>(Loot.class);
		int n = 690_000;
		for (int i = 0; i < n; i++)
		{
			counts.merge(sim.rollTable(), 1, Integer::sum);
		}
		for (Loot loot : Loot.values())
		{
			double expected = loot.getWeight() / 69.0;
			assertEquals(loot.name(), expected, counts.getOrDefault(loot, 0) / (double) n, 0.003);
		}
	}
}
