package com.vitalshud;

import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.VarbitID;

/**
 * A potion effect the client tells us is running, and the item whose icon stands
 * for it.
 *
 * <p>Every one of these is a varbit the game counts down while the effect lasts,
 * so a non-zero value means it is up. Poison immunity is the exception and is
 * handled separately, being a negative value on the poison varp rather than a
 * timer of its own.
 */
enum Buff
{
	OVERLOAD(VarbitID.RAIDS_OVERLOAD_TIMER, ItemID.RAIDS_VIAL_OVERLOAD_4),
	NZONE_OVERLOAD(VarbitID.NZONE_OVERLOAD_POTION_EFFECTS, ItemID.NZONE4DOSEOVERLOADPOTION),

	DIVINE_COMBAT(VarbitID.DIVINECOMBAT_POTION_TIME, ItemID._4DOSEDIVINECOMBAT),
	DIVINE_BASTION(VarbitID.DIVINEBASTION_POTION_TIME, ItemID._4DOSEDIVINEBASTION),
	DIVINE_BATTLEMAGE(VarbitID.DIVINEBATTLEMAGE_POTION_TIME, ItemID._4DOSEDIVINEBATTLEMAGE),
	DIVINE_ATTACK(VarbitID.DIVINEATTACK_POTION_TIME, ItemID._4DOSEDIVINEATTACK),
	DIVINE_STRENGTH(VarbitID.DIVINESTRENGTH_POTION_TIME, ItemID._4DOSEDIVINESTRENGTH),
	DIVINE_DEFENCE(VarbitID.DIVINEDEFENCE_POTION_TIME, ItemID._4DOSEDIVINEDEFENCE),
	DIVINE_RANGING(VarbitID.DIVINERANGE_POTION_TIME, ItemID._4DOSEDIVINERANGE),
	DIVINE_MAGIC(VarbitID.DIVINEMAGIC_POTION_TIME, ItemID._4DOSEDIVINEMAGIC),

	SUPER_ANTIFIRE(VarbitID.SUPER_ANTIFIRE_POTION, ItemID._4DOSE3ANTIDRAGON),
	ANTIFIRE(VarbitID.ANTIFIRE_POTION, ItemID._4DOSE1ANTIDRAGON),

	STAMINA(VarbitID.STAMINA_ACTIVE, ItemID._4DOSESTAMINA),
	GOADING(VarbitID.GOADING_POTION_TIMER, ItemID._4DOSEGOADING);

	private final int varbit;
	private final int icon;

	Buff(int varbit, int icon)
	{
		this.varbit = varbit;
		this.icon = icon;
	}

	int varbit()
	{
		return varbit;
	}

	int icon()
	{
		return icon;
	}

	/**
	 * Icon for poison immunity, which has no timer varbit of its own.
	 */
	static int immunityIcon()
	{
		return ItemID.ANTIVENOM4;
	}
}
