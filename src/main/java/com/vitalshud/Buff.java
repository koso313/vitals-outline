package com.vitalshud;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import net.runelite.api.Skill;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.VarbitID;

/**
 * An effect the client counts down while it lasts, and the item whose icon
 * stands for it.
 *
 * <p>Each carries two varbits. The first says whether the effect is up; the
 * second holds the countdown, which is usually the same varbit but not always -
 * stamina, for one, reports its state and its remaining time separately.
 *
 * <p>The countdown's units differ from effect to effect: some tick down once a
 * tick, others once every ten or thirty. The seed below is a starting guess that
 * {@link VitalsHudPlugin} corrects by watching how fast the number actually
 * falls, so a wrong guess fixes itself rather than showing a wrong clock.
 */
enum Buff
{
	OVERLOAD(VarbitID.RAIDS_OVERLOAD_TIMER, ItemID.RAIDS_VIAL_OVERLOAD_4, 1, Skill.STRENGTH),
	NZONE_OVERLOAD(VarbitID.NZONE_OVERLOAD_POTION_EFFECTS, ItemID.NZONE4DOSEOVERLOADPOTION, 1,
		Skill.STRENGTH),

	DIVINE_COMBAT(VarbitID.DIVINECOMBAT_POTION_TIME, ItemID._4DOSEDIVINECOMBAT, 1, Skill.STRENGTH),
	DIVINE_BASTION(VarbitID.DIVINEBASTION_POTION_TIME, ItemID._4DOSEDIVINEBASTION, 1, Skill.RANGED),
	DIVINE_BATTLEMAGE(VarbitID.DIVINEBATTLEMAGE_POTION_TIME, ItemID._4DOSEDIVINEBATTLEMAGE, 1,
		Skill.MAGIC),
	DIVINE_ATTACK(VarbitID.DIVINEATTACK_POTION_TIME, ItemID._4DOSEDIVINEATTACK, 1, Skill.ATTACK),
	DIVINE_STRENGTH(VarbitID.DIVINESTRENGTH_POTION_TIME, ItemID._4DOSEDIVINESTRENGTH, 1,
		Skill.STRENGTH),
	DIVINE_DEFENCE(VarbitID.DIVINEDEFENCE_POTION_TIME, ItemID._4DOSEDIVINEDEFENCE, 1,
		Skill.DEFENCE),
	DIVINE_RANGING(VarbitID.DIVINERANGE_POTION_TIME, ItemID._4DOSEDIVINERANGE, 1, Skill.RANGED),
	DIVINE_MAGIC(VarbitID.DIVINEMAGIC_POTION_TIME, ItemID._4DOSEDIVINEMAGIC, 1, Skill.MAGIC),

	SUPER_ANTIFIRE(VarbitID.SUPER_ANTIFIRE_POTION, ItemID._4DOSE3ANTIDRAGON, 30, null),
	ANTIFIRE(VarbitID.ANTIFIRE_POTION, ItemID._4DOSE1ANTIDRAGON, 30, null),

	STAMINA(VarbitID.STAMINA_ACTIVE, VarbitID.STAMINA_DURATION, ItemID._4DOSESTAMINA, 10, null),
	GOADING(VarbitID.GOADING_POTION_TIMER, ItemID._4DOSEGOADING, 1, null),

	SATURATED_HEART(VarbitID.SATURATED_HEART_TIME, ItemID.SATURATED_HEART, 1, Skill.MAGIC),
	IMBUED_HEART(VarbitID.IMBUED_HEART_TIMER, ItemID.IMBUED_HEART, 1, Skill.MAGIC);

	/**
	 * Effects that are only ever up because a stronger one is, so showing both
	 * would say the same thing twice. Drinking a divine super combat, for
	 * instance, sets the attack, strength and defence timers as well as its own.
	 */
	private static final Map<Buff, Set<Buff>> SUPERSEDES = new EnumMap<>(Buff.class);

	static
	{
		SUPERSEDES.put(DIVINE_COMBAT, EnumSet.of(DIVINE_ATTACK, DIVINE_STRENGTH, DIVINE_DEFENCE));
		SUPERSEDES.put(DIVINE_BASTION, EnumSet.of(DIVINE_RANGING, DIVINE_DEFENCE));
		SUPERSEDES.put(DIVINE_BATTLEMAGE, EnumSet.of(DIVINE_MAGIC, DIVINE_DEFENCE));
		SUPERSEDES.put(SUPER_ANTIFIRE, EnumSet.of(ANTIFIRE));
		SUPERSEDES.put(SATURATED_HEART, EnumSet.of(IMBUED_HEART));
	}

	private final int activeVarbit;
	private final int durationVarbit;
	private final int icon;
	private final int seedTicksPerUnit;
	private final Skill skill;

	Buff(int activeVarbit, int durationVarbit, int icon, int seedTicksPerUnit, Skill skill)
	{
		this.activeVarbit = activeVarbit;
		this.durationVarbit = durationVarbit;
		this.icon = icon;
		this.seedTicksPerUnit = seedTicksPerUnit;
		this.skill = skill;
	}

	Buff(int varbit, int icon, int seedTicksPerUnit, Skill skill)
	{
		this(varbit, varbit, icon, seedTicksPerUnit, skill);
	}

	/**
	 * The skill this effect boosts, or null when it boosts nothing - an antifire
	 * or a stamina has a duration but no level to report.
	 */
	Skill skill()
	{
		return skill;
	}

	/**
	 * The effects a combined potion is made of, where there are enough of them to
	 * recognise the combination by its parts alone.
	 *
	 * <p>Some combined potions set their components' timers without setting one of
	 * their own, so the combination can only be spotted by seeing every part of it
	 * running at once. A single-part relationship - a super antifire over an
	 * antifire - is excluded, since one part is no evidence of a whole.
	 */
	Set<Buff> components()
	{
		Set<Buff> parts = supersedes();
		return parts.size() >= 2 ? parts : Collections.emptySet();
	}

	int activeVarbit()
	{
		return activeVarbit;
	}

	int durationVarbit()
	{
		return durationVarbit;
	}

	int icon()
	{
		return icon;
	}

	int seedTicksPerUnit()
	{
		return seedTicksPerUnit;
	}

	Set<Buff> supersedes()
	{
		return SUPERSEDES.getOrDefault(this, Collections.emptySet());
	}

	/**
	 * Icon for poison immunity, which has no timer varbit of its own.
	 */
	static int immunityIcon()
	{
		return ItemID.ANTIVENOM4;
	}
}
