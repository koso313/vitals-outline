package com.vitalshud;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class RestoreValuesTest
{
	@Test
	public void normaliseStripsDoseAndCase()
	{
		assertEquals("prayer potion", RestoreValues.normalise("Prayer potion(4)"));
		assertEquals("prayer potion", RestoreValues.normalise("PRAYER POTION(1)"));
		assertEquals("shark", RestoreValues.normalise("  Shark  "));
	}

	@Test
	public void normaliseStripsBlightedPrefix()
	{
		assertEquals("super restore", RestoreValues.normalise("Blighted super restore(4)"));
		assertEquals("manta ray", RestoreValues.normalise("Blighted manta ray"));
	}

	@Test
	public void everyDoseResolvesToOneEntry()
	{
		RestoreValues.Restore one = RestoreValues.forItem("Super restore(1)");
		RestoreValues.Restore four = RestoreValues.forItem("Super restore(4)");

		assertNotNull(one);
		assertEquals(one, four);
	}

	@Test
	public void foodRestoresAFlatAmount()
	{
		RestoreValues.Restore shark = RestoreValues.forItem("Shark");

		assertNotNull(shark);
		assertEquals(VitalType.HITPOINTS, shark.type);

		// Food does not scale, so the level it is handed makes no difference.
		assertEquals(20, shark.amount(99, false));
		assertEquals(20, shark.amount(10, false));
	}

	@Test
	public void prayerPotionScalesWithLevel()
	{
		RestoreValues.Restore potion = RestoreValues.forItem("Prayer potion(4)");

		assertNotNull(potion);
		assertEquals(VitalType.PRAYER, potion.type);
		assertEquals(7 + 24, potion.amount(99, false));
		assertEquals(7 + 10, potion.amount(43, false));
	}

	@Test
	public void holyWrenchOnlyHelpsPrayerPotions()
	{
		RestoreValues.Restore potion = RestoreValues.forItem("Prayer potion(4)");
		RestoreValues.Restore brew = RestoreValues.forItem("Ancient brew(4)");
		RestoreValues.Restore shark = RestoreValues.forItem("Shark");

		assertNotNull(potion);
		assertNotNull(brew);
		assertNotNull(shark);

		assertTrue(potion.amount(99, true) > potion.amount(99, false));
		assertEquals(brew.amount(99, false), brew.amount(99, true));
		assertEquals(shark.amount(99, false), shark.amount(99, true));
	}

	@Test
	public void brewsMayExceedTheMaximum()
	{
		RestoreValues.Restore brew = RestoreValues.forItem("Saradomin brew(4)");

		assertNotNull(brew);
		assertTrue(brew.overheals);
		assertEquals(2 + 14, brew.amount(99, false));
	}

	@Test
	public void unknownItemsHaveNoRestore()
	{
		assertNull(RestoreValues.forItem("Dragon scimitar"));
		assertNull(RestoreValues.forItem(null));
	}
}
