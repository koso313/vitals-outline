package com.vitalshud;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class SpecialAttacksTest
{
	@Test
	public void normaliseStripsVariantSuffix()
	{
		assertEquals("armadyl godsword", SpecialAttacks.normalise("Armadyl godsword (or)"));
		assertEquals("abyssal whip", SpecialAttacks.normalise("ABYSSAL WHIP"));
		assertEquals("dragon claws", SpecialAttacks.normalise("  Dragon claws  "));
	}

	@Test
	public void variantsCostTheSameAsTheBaseWeapon()
	{
		assertEquals(50, SpecialAttacks.cost("Armadyl godsword"));
		assertEquals(50, SpecialAttacks.cost("Armadyl godsword (or)"));
		assertEquals(50, SpecialAttacks.cost("Abyssal whip (l)"));
	}

	@Test
	public void costsAreReadBack()
	{
		assertEquals(25, SpecialAttacks.cost("Dragon dagger"));
		assertEquals(50, SpecialAttacks.cost("Dragon claws"));
		assertEquals(55, SpecialAttacks.cost("Dragon scimitar"));
		assertEquals(100, SpecialAttacks.cost("Bandos godsword"));
	}

	@Test
	public void anUnknownWeaponCostsNothing()
	{
		// Zero is the signal to fall back on the configured percentage, so a weapon
		// with no special attack and one the table has never heard of look alike.
		assertEquals(0, SpecialAttacks.cost("Ghrazi rapier"));
		assertEquals(0, SpecialAttacks.cost("Twisted bow"));
		assertEquals(0, SpecialAttacks.cost(null));
	}
}
