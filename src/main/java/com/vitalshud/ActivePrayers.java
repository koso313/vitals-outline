package com.vitalshud;

import java.awt.Color;
import net.runelite.api.Prayer;

/**
 * Labels and colours for the active prayer row.
 *
 * <p>Both are derived from the prayer's name rather than a hand-written table,
 * so prayers added to the game later show up with a sensible chip instead of
 * needing a code change.
 */
final class ActivePrayers
{
	private static final Color PROTECTION = new Color(96, 156, 220);
	private static final Color MELEE = new Color(206, 92, 78);
	private static final Color RANGED = new Color(104, 190, 104);
	private static final Color MAGIC = new Color(150, 122, 220);
	private static final Color RECOIL = new Color(214, 154, 76);
	private static final Color OTHER = new Color(160, 160, 160);

	/**
	 * Up to three letters: the initials of a multi-word prayer, or the opening of
	 * a single-word one.
	 */
	static String label(Prayer prayer)
	{
		String name = prayer.name();

		// Ruinous powers are prefixed in the API; the prefix says nothing useful
		// on a chip that is only three letters wide.
		if (name.startsWith("RP_"))
		{
			name = name.substring(3);
		}

		String[] words = name.split("_");
		if (words.length == 1)
		{
			return capitalise(words[0], 3);
		}

		StringBuilder initials = new StringBuilder(3);
		for (String word : words)
		{
			if (initials.length() == 3 || word.isEmpty())
			{
				break;
			}

			// "Of" and "From" are filler in prayer names and waste a slot.
			if (word.equals("OF") || word.equals("FROM"))
			{
				continue;
			}

			initials.append(word.charAt(0));
		}

		return initials.toString();
	}

	/**
	 * Whether the game already draws this prayer as an icon over your head.
	 *
	 * <p>Matched on the name rather than listed, so the ruinous equivalents and
	 * anything added later are covered without a code change.
	 */
	static boolean isOverhead(Prayer prayer)
	{
		String name = prayer.name();

		// Protect Item is deliberately absent: it protects an item on death but
		// puts nothing over your head, so hiding it would lose the only place you
		// could see it.
		return name.contains("PROTECT_FROM")
			|| name.contains("DAMPEN")
			|| name.contains("RETRIBUTION")
			|| name.contains("REDEMPTION")
			|| name.contains("SMITE")
			|| name.contains("WRATH")
			|| name.contains("REBUKE");
	}

	static Color color(Prayer prayer)
	{
		String name = prayer.name();

		if (name.contains("PROTECT"))
		{
			return PROTECTION;
		}

		if (name.contains("RETRIBUTION") || name.contains("REDEMPTION") || name.contains("SMITE")
			|| name.contains("WRATH"))
		{
			return RECOIL;
		}

		if (name.contains("STRENGTH") || name.contains("PIETY") || name.contains("CHIVALRY")
			|| name.contains("REFLEXES") || name.contains("SKIN") || name.contains("CLARITY"))
		{
			return MELEE;
		}

		if (name.contains("EYE") || name.contains("RIGOUR") || name.contains("SIGHT"))
		{
			return RANGED;
		}

		if (name.contains("MYSTIC") || name.contains("AUGURY") || name.contains("MAGIC")
			|| name.contains("WILL") || name.contains("LORE"))
		{
			return MAGIC;
		}

		return OTHER;
	}

	private static String capitalise(String word, int length)
	{
		String trimmed = word.length() <= length ? word : word.substring(0, length);
		return trimmed.charAt(0) + trimmed.substring(1).toLowerCase();
	}

	private ActivePrayers()
	{
	}
}
