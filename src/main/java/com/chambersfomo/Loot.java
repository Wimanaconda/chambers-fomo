package com.chambersfomo;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.runelite.api.gameval.ItemID;

/**
 * The rare Chambers of Xeric rewards the plugin tracks.
 *
 * Table items carry their published weights: out of 60 in normal mode and out of 56
 * in Challenge Mode, since the 12 August 2026 reweight. The pet and the Challenge
 * Mode extras are rolled separately, so their weight is 0.
 */
@Getter
@RequiredArgsConstructor
public enum Loot
{
	DEXTEROUS_PRAYER_SCROLL("Dexterous prayer scroll", ItemID.RAIDS_PRAYERSCROLL, 14, 12, Tier.SCROLL),
	ARCANE_PRAYER_SCROLL("Arcane prayer scroll", ItemID.RAIDS_PRAYERSCROLL_AUGURY, 14, 12, Tier.SCROLL),
	TWISTED_BUCKLER("Twisted buckler", ItemID.TWISTED_BUCKLER, 4, 4, Tier.PURPLE),
	DRAGON_HUNTER_CROSSBOW("Dragon hunter crossbow", ItemID.DRAGONHUNTER_XBOW, 4, 4, Tier.PURPLE),
	DINHS_BULWARK("Dinh's bulwark", ItemID.DINHS_BULWARK, 3, 3, Tier.PURPLE),
	ANCESTRAL_HAT("Ancestral hat", ItemID.ANCESTRAL_HAT, 4, 4, Tier.PURPLE),
	ANCESTRAL_ROBE_TOP("Ancestral robe top", ItemID.ANCESTRAL_ROBE_TOP, 4, 4, Tier.PURPLE),
	ANCESTRAL_ROBE_BOTTOM("Ancestral robe bottom", ItemID.ANCESTRAL_ROBE_BOTTOM, 4, 4, Tier.PURPLE),
	DRAGON_CLAWS("Dragon claws", ItemID.DRAGON_CLAWS, 3, 3, Tier.PURPLE),
	ELDER_MAUL("Elder maul", ItemID.ELDER_MAUL, 2, 2, Tier.PURPLE),
	KODAI_INSIGNIA("Kodai insignia", ItemID.KODAI_INSIGNIA, 2, 2, Tier.PURPLE),
	TWISTED_BOW("Twisted bow", ItemID.TWISTED_BOW, 2, 2, Tier.MEGA),

	OLMLET("Olmlet", ItemID.OLMPET, 0, 0, Tier.PET),
	METAMORPHIC_DUST("Metamorphic dust", ItemID.RAIDS_CHALLENGE_MORPH, 0, 0, Tier.PURPLE),
	TWISTED_ANCESTRAL_KIT("Twisted ancestral colour kit", ItemID.ANCESTRAL_ROBES_TWISTED_KIT, 0, 0, Tier.PURPLE);

	/** The sum of the normal-mode weights (since the 12 August 2026 reweight). */
	public static final int TABLE_TOTAL = 60;
	/** The sum of the Challenge Mode weights. */
	public static final int TABLE_TOTAL_CM = 56;

	private final String displayName;
	private final int itemId;
	/** Weight in the normal-mode table. */
	private final int weight;
	/** Weight in the Challenge Mode table. */
	private final int weightCm;
	private final Tier tier;

	public enum Tier
	{
		/** Prayer scrolls: technically purple, emotionally beige. */
		SCROLL,
		PURPLE,
		MEGA,
		PET
	}
}
