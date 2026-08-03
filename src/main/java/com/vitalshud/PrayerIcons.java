package com.vitalshud;

import java.util.EnumMap;
import java.util.Map;
import net.runelite.api.Prayer;
import net.runelite.api.gameval.SpriteID;

/**
 * The game's own icon for each prayer.
 *
 * <p>Mapped by name rather than by position: the sprite sheet and the API's
 * prayer list hold the same prayers in a different order, so lining them up by
 * index would quietly hand back the wrong icon.
 *
 * <p>Only the standard book is covered. Ruinous powers are drawn from a
 * different sheet that the API does not name, so those fall back to a lettered
 * chip - see {@link ActivePrayers}.
 */
final class PrayerIcons
{
	private static final Map<Prayer, Integer> SPRITES = new EnumMap<>(Prayer.class);

	static
	{
		SPRITES.put(Prayer.THICK_SKIN, SpriteID.Prayeron.THICK_SKIN);
		SPRITES.put(Prayer.BURST_OF_STRENGTH, SpriteID.Prayeron.BURST_OF_STRENGTH);
		SPRITES.put(Prayer.CLARITY_OF_THOUGHT, SpriteID.Prayeron.CLARITY_OF_THOUGHT);
		SPRITES.put(Prayer.SHARP_EYE, SpriteID.Prayeron.SHARP_EYE);
		SPRITES.put(Prayer.MYSTIC_WILL, SpriteID.Prayeron.MYSTIC_WILL);
		SPRITES.put(Prayer.ROCK_SKIN, SpriteID.Prayeron.ROCK_SKIN);
		SPRITES.put(Prayer.SUPERHUMAN_STRENGTH, SpriteID.Prayeron.SUPERHUMAN_STRENGTH);
		SPRITES.put(Prayer.IMPROVED_REFLEXES, SpriteID.Prayeron.IMPROVED_REFLEXES);
		SPRITES.put(Prayer.RAPID_RESTORE, SpriteID.Prayeron.RAPID_RESTORE);
		SPRITES.put(Prayer.RAPID_HEAL, SpriteID.Prayeron.RAPID_HEAL);
		SPRITES.put(Prayer.PROTECT_ITEM, SpriteID.Prayeron.PROTECT_ITEM);
		SPRITES.put(Prayer.HAWK_EYE, SpriteID.Prayeron.HAWK_EYE);
		SPRITES.put(Prayer.MYSTIC_LORE, SpriteID.Prayeron.MYSTIC_LORE);
		SPRITES.put(Prayer.STEEL_SKIN, SpriteID.Prayeron.STEEL_SKIN);
		SPRITES.put(Prayer.ULTIMATE_STRENGTH, SpriteID.Prayeron.ULTIMATE_STRENGTH);
		SPRITES.put(Prayer.INCREDIBLE_REFLEXES, SpriteID.Prayeron.INCREDIBLE_REFLEXES);
		SPRITES.put(Prayer.PROTECT_FROM_MAGIC, SpriteID.Prayeron.PROTECT_FROM_MAGIC);
		SPRITES.put(Prayer.PROTECT_FROM_MISSILES, SpriteID.Prayeron.PROTECT_FROM_MISSILES);
		SPRITES.put(Prayer.PROTECT_FROM_MELEE, SpriteID.Prayeron.PROTECT_FROM_MELEE);
		SPRITES.put(Prayer.EAGLE_EYE, SpriteID.Prayeron.EAGLE_EYE);
		SPRITES.put(Prayer.MYSTIC_MIGHT, SpriteID.Prayeron.MYSTIC_MIGHT);
		SPRITES.put(Prayer.RETRIBUTION, SpriteID.Prayeron.RETRIBUTION);
		SPRITES.put(Prayer.REDEMPTION, SpriteID.Prayeron.REDEMPTION);
		SPRITES.put(Prayer.SMITE, SpriteID.Prayeron.SMITE);
		SPRITES.put(Prayer.CHIVALRY, SpriteID.Prayeron.CHIVALRY);
		SPRITES.put(Prayer.DEADEYE, SpriteID.Prayeron.DEADEYE);
		SPRITES.put(Prayer.MYSTIC_VIGOUR, SpriteID.Prayeron.MYSTIC_VIGOUR);
		SPRITES.put(Prayer.PIETY, SpriteID.Prayeron.PIETY);
		SPRITES.put(Prayer.PRESERVE, SpriteID.Prayeron.PRESERVE);
		SPRITES.put(Prayer.RIGOUR, SpriteID.Prayeron.RIGOUR);
		SPRITES.put(Prayer.AUGURY, SpriteID.Prayeron.AUGURY);
	}

	/**
	 * Sprite id for a prayer, or null if the game has no named icon for it.
	 */
	static Integer spriteId(Prayer prayer)
	{
		return SPRITES.get(prayer);
	}

	private PrayerIcons()
	{
	}
}
