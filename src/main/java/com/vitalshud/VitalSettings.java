package com.vitalshud;

import java.awt.Color;
import java.util.EnumMap;
import java.util.Map;
import net.runelite.api.gameval.SpriteID;

/**
 * Everything the config says about one vital, gathered in one place.
 *
 * <p>The settings are per vital but the drawing code is not, so every reader
 * used to carry its own switch over the four - one for the side, one for the
 * colour, one for the threshold, and so on down to nine of them. Adding a
 * setting meant writing a tenth. Reading them all at once instead leaves the
 * switch in a single method and gives the drawing code plain fields.
 */
final class VitalSettings
{
	final BracketSide side;
	final Color color;
	final int threshold;

	final boolean showValue;

	final boolean showIcon;
	final int iconSize;
	final int iconX;
	final int iconY;

	private VitalSettings(BracketSide side, Color color, int threshold, boolean showValue,
		boolean showIcon, int iconSize, int iconX, int iconY)
	{
		this.side = side;
		this.color = color;
		this.threshold = threshold;
		this.showValue = showValue;
		this.showIcon = showIcon;
		this.iconSize = iconSize;
		this.iconX = iconX;
		this.iconY = iconY;
	}

	/**
	 * Reads the lot for every vital. Called once a frame, which is cheap enough
	 * against the drawing that follows it.
	 */
	static Map<VitalType, VitalSettings> read(VitalsHudConfig config)
	{
		Map<VitalType, VitalSettings> settings = new EnumMap<>(VitalType.class);

		settings.put(VitalType.HITPOINTS, new VitalSettings(
			config.hitpointsSide().bracketSide(), config.hitpointsColor(), config.hitpointsThreshold(),
			config.hitpointsBarValue(),
			config.hitpointsBarIcon(), config.hitpointsBarIconSize(),
			config.hitpointsBarIconX(), config.hitpointsBarIconY()));

		settings.put(VitalType.PRAYER, new VitalSettings(
			config.prayerSide().bracketSide(), config.prayerColor(), config.prayerThreshold(),
			config.prayerBarValue(),
			config.prayerBarIcon(), config.prayerBarIconSize(),
			config.prayerBarIconX(), config.prayerBarIconY()));

		settings.put(VitalType.RUN, new VitalSettings(
			config.runSide().bracketSide(), config.runColor(), config.runThreshold(),
			config.runBarValue(),
			config.runBarIcon(), config.runBarIconSize(),
			config.runBarIconX(), config.runBarIconY()));

		settings.put(VitalType.SPECIAL, new VitalSettings(
			config.specialSide().bracketSide(), config.specialColor(), config.specialThreshold(),
			config.specialBarValue(),
			config.specialBarIcon(), config.specialBarIconSize(),
			config.specialBarIconX(), config.specialBarIconY()));

		return settings;
	}

	/**
	 * The icon a vital's bar carries, by name.
	 *
	 * <p>Run energy has more states than the API names, so the overlay reads its
	 * live icon off the orb and falls back to the stamina pair here.
	 */
	static int sprite(VitalType type, boolean staminaActive)
	{
		switch (type)
		{
			case HITPOINTS:
				return SpriteID.OrbIcon.HITPOINTS;
			case PRAYER:
				return SpriteID.OrbIcon.PRAYER;
			case RUN:
				return staminaActive
					? SpriteID.OrbIcon.RUN_ICON_SLOWED_DEPLETION
					: SpriteID.OrbIcon.RUN;
			default:
				return SpriteID.OrbIcon.SPECIAL;
		}
	}
}
