package com.vitalshud;

import java.util.HashMap;
import java.util.Map;

/**
 * What a weapon's special attack costs, as a percentage of the special bar.
 *
 * <p>The client publishes how much energy you have but not what the weapon in
 * your hand would spend, and no varbit or script carries it either, so it has to
 * be listed. Keyed by name so that ornament kits, imbues and locked variants all
 * fall onto one entry.
 *
 * <p>The table is hand-kept and will not know every weapon. An unknown one is
 * reported as zero, which leaves the plugin to fall back on a fixed percentage
 * rather than guessing.
 */
final class SpecialAttacks
{
	private static final Map<String, Integer> COSTS = new HashMap<>();

	private static void cost(int percent, String... weapons)
	{
		for (String weapon : weapons)
		{
			COSTS.put(weapon, percent);
		}
	}

	static
	{
		cost(25, "dragon dagger", "dragon longsword", "dragon mace", "dragon spear",
			"zamorakian spear", "zamorakian hasta", "dragon knife", "dragon thrownaxe",
			"osmumten's fang");

		cost(30, "dragon halberd", "crystal halberd");

		cost(35, "statius's warhammer");

		cost(40, "dragon sword", "armadyl crossbow");

		cost(50, "dragon warhammer", "dragon claws", "abyssal whip", "abyssal tentacle",
			"abyssal dagger", "abyssal bludgeon", "armadyl godsword", "saradomin godsword",
			"zamorak godsword", "ancient godsword", "granite maul", "toxic blowpipe",
			"elder maul", "barrelchest anchor", "dinh's bulwark", "voidwaker", "craw's bow",
			"webweaver bow", "viggora's chainmace", "ursine chainmace", "thammaron's sceptre",
			"accursed sceptre");

		cost(55, "dragon scimitar", "dark bow", "magic shortbow", "volatile nightmare staff");

		cost(60, "dragon 2h sword", "dragon crossbow", "granite hammer");

		cost(65, "saradomin's blessed sword");

		cost(75, "bone dagger", "dorgeshuun crossbow", "zaryte crossbow",
			"eldritch nightmare staff");

		cost(100, "bandos godsword", "saradomin sword", "leaf-bladed battleaxe",
			"excalibur", "enhanced excalibur", "ancient mace", "staff of the dead",
			"toxic staff of the dead", "seercull", "dragon axe", "infernal axe", "crystal axe",
			"dragon pickaxe", "infernal pickaxe", "crystal pickaxe", "dragon harpoon",
			"infernal harpoon", "crystal harpoon");
	}

	/**
	 * The weapon's special attack cost, or 0 when it is unknown or the weapon has
	 * no special attack at all.
	 */
	static int cost(String weaponName)
	{
		if (weaponName == null)
		{
			return 0;
		}

		Integer cost = COSTS.get(normalise(weaponName));
		return cost == null ? 0 : cost;
	}

	/**
	 * Reduces a weapon name to its table key: lower case, and without the
	 * bracketed suffix that ornament kits, imbues and locked copies carry.
	 */
	static String normalise(String weaponName)
	{
		String name = weaponName.toLowerCase().trim();

		int bracket = name.indexOf('(');
		if (bracket > 0)
		{
			name = name.substring(0, bracket).trim();
		}

		return name;
	}

	private SpecialAttacks()
	{
	}
}
