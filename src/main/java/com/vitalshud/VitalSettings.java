package com.vitalshud;

import java.awt.Color;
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
	 * Reads the lot for every vital into the given map, which is refilled rather
	 * than replaced so a frame costs no allocation.
	 */
	static void read(VitalsHudConfig config, Map<VitalType, VitalSettings> settings)
	{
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
	}

	/**
	 * The icon a vital's bar carries, by name.
	 *
	 * <p>Run energy is read live off its orb by the overlay, which tracks whatever
	 * the game shows without enumerating the cases. These stand in for the frames
	 * where the orb is not on screen to ask.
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
