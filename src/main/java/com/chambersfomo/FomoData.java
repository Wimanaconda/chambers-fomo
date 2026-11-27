package com.chambersfomo;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Everything the plugin saves per RuneScape profile, stored as JSON. */
class FomoData
{
	/** How many history rows are kept. The counters below keep counting past this. */
	static final int MAX_HISTORY = 300;

	/** Rerolled layouts that got a phantom loot roll. */
	int rerolls;

	/** Raids the player actually started (no phantom roll for those). */
	int raidsStarted;
	/** Rerolls since the last phantom purple. */
	int rollsSinceLastPurple;
	/** The worst miss so far, in gp at the time it happened. */
	long biggestMissGp;
	String biggestMissName;
	/** Total XP in the fake Regret skill. */
	long xp;
	/** Which XP rates {@link #xp} was earned with; older saves get recomputed. */
	int xpVersion;
	/** Phantom purple counts. */
	Map<Loot, Integer> counts = new EnumMap<>(Loot.class);
	/** Phantom common loot totals. */
	Map<CommonLoot, Long> commonCounts = new EnumMap<>(CommonLoot.class);
	/** Newest first. */
	List<Roll> history = new ArrayList<>();

	static class Roll
	{
		long time;
		/** Room names in order, or null if the layout was not scouted. */
		String layout;
		/** Purples (and pet, dust, kit). */
		List<Loot> loot = new ArrayList<>();
		/** Common loot, only when there was no purple. */
		List<Drop> common = new ArrayList<>();
		/** Regret XP this reroll gave. */
		long xp;
	}

	static class Drop
	{
		CommonLoot item;
		int quantity;

		Drop(CommonLoot item, int quantity)
		{
			this.item = item;
			this.quantity = quantity;
		}
	}

	void add(Roll roll)
	{
		rerolls++;
		if (roll.loot.isEmpty())
		{
			rollsSinceLastPurple++;
		}
		else
		{
			rollsSinceLastPurple = 0;
		}
		for (Loot loot : roll.loot)
		{
			counts.merge(loot, 1, Integer::sum);
		}
		for (Drop drop : roll.common)
		{
			commonCounts.merge(drop.item, (long) drop.quantity, Long::sum);
		}
		history.add(0, roll);
		while (history.size() > MAX_HISTORY)
		{
			history.remove(history.size() - 1);
		}
	}

	/** Gson leaves fields null when they are missing from old saves. */
	FomoData fixNulls()
	{
		if (counts == null)
		{
			counts = new EnumMap<>(Loot.class);
		}
		else
		{
			counts.remove(null);
		}
		if (commonCounts == null)
		{
			commonCounts = new EnumMap<>(CommonLoot.class);
		}
		else
		{
			commonCounts.remove(null);
		}
		if (history == null)
		{
			history = new ArrayList<>();
		}
		for (Roll roll : history)
		{
			if (roll.loot == null)
			{
				roll.loot = new ArrayList<>();
			}
			roll.loot.removeIf(l -> l == null);
			if (roll.common == null)
			{
				roll.common = new ArrayList<>();
			}
			roll.common.removeIf(d -> d == null || d.item == null);
		}
		return this;
	}
}
