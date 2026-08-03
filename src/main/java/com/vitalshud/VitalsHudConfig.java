package com.vitalshud;

import java.awt.Color;
import net.runelite.client.config.Alpha;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;

@ConfigGroup(VitalsHudConfig.GROUP)
public interface VitalsHudConfig extends Config
{
	String GROUP = "vitals-hud";

	@ConfigSection(
		name = "Segments",
		description = "Which vitals the brackets carry, their colours and where each sits",
		position = 0
	)
	String segmentsSection = "segmentsSection";

	@ConfigSection(
		name = "Outline",
		description = "Thickness, glow, size and shape of the brackets",
		position = 1
	)
	String outlineSection = "outlineSection";

	@ConfigSection(
		name = "Animation",
		description = "How segments move between values",
		position = 2,
		closedByDefault = true
	)
	String animationSection = "animationSection";

	@ConfigSection(
		name = "Alerts",
		description = "What happens when a vital drops past its threshold",
		position = 3,
		closedByDefault = true
	)
	String alertsSection = "alertsSection";

	@ConfigSection(
		name = "Visibility",
		description = "When the brackets are on screen and how solid they are",
		position = 4,
		closedByDefault = true
	)
	String visibilitySection = "visibilitySection";

	@ConfigSection(
		name = "Effects",
		description = "Restore preview, damage flash, overheal and the poison tint",
		position = 5,
		closedByDefault = true
	)
	String effectsSection = "effectsSection";

	@ConfigSection(
		name = "Text style",
		description = "Font, outline, colour and opacity shared by every value",
		position = 6,
		closedByDefault = true
	)
	String textSection = "textSection";

	@ConfigSection(
		name = "Values on brackets",
		description = "Each vital's value written against its own bracket",
		position = 7,
		closedByDefault = true
	)
	String bracketValuesSection = "bracketValuesSection";

	@ConfigSection(
		name = "Values in a row",
		description = "Every value gathered into one line above or below your character",
		position = 8,
		closedByDefault = true
	)
	String rowValuesSection = "rowValuesSection";

	@ConfigSection(
		name = "Prayer icons",
		description = "Icons for the prayers you have on",
		position = 9,
		closedByDefault = true
	)
	String prayersSection = "prayersSection";

	@ConfigSection(
		name = "Boost icons",
		description = "Your combat levels as they stand, boosted or drained",
		position = 10,
		closedByDefault = true
	)
	String boostsSection = "boostsSection";

	@ConfigSection(
		name = "Bar icons",
		description = "The orb icons on their matching bars",
		position = 11,
		closedByDefault = true
	)
	String barIconsSection = "barIconsSection";

	// ---------------------------------------------------------------- Segments

	@Alpha
	@ConfigItem(
		keyName = "hitpointsColor",
		name = "Hitpoints colour",
		description = "Colour of the hitpoints bracket",
		section = segmentsSection,
		position = 0
	)
	default Color hitpointsColor()
	{
		return new Color(255, 0, 0);
	}

	@Range(min = 0, max = 100)
	@ConfigItem(
		keyName = "hitpointsThreshold",
		name = "Hitpoints low (%)",
		description = "Below this percentage hitpoints counts as low and can alert",
		section = segmentsSection,
		position = 1
	)
	default int hitpointsThreshold()
	{
		return 40;
	}

	@ConfigItem(
		keyName = "hitpointsSide",
		name = "Hitpoints side",
		description = "Which side of your character the hitpoints bracket takes",
		section = segmentsSection,
		position = 2
	)
	default HorizontalSide hitpointsSide()
	{
		return HorizontalSide.LEFT;
	}

	@Alpha
	@ConfigItem(
		keyName = "prayerColor",
		name = "Prayer colour",
		description = "Colour of the prayer bracket",
		section = segmentsSection,
		position = 3
	)
	default Color prayerColor()
	{
		return new Color(122, 182, 245);
	}

	@Range(min = 0, max = 100)
	@ConfigItem(
		keyName = "prayerThreshold",
		name = "Prayer low (%)",
		description = "Below this percentage prayer counts as low and can alert",
		section = segmentsSection,
		position = 4
	)
	default int prayerThreshold()
	{
		return 30;
	}

	@ConfigItem(
		keyName = "prayerSide",
		name = "Prayer side",
		description = "Which side of your character the prayer bracket takes",
		section = segmentsSection,
		position = 5
	)
	default HorizontalSide prayerSide()
	{
		return HorizontalSide.RIGHT;
	}

	@ConfigItem(
		keyName = "runEnabled",
		name = "Add run energy",
		description = "Draw a bracket for run energy",
		section = segmentsSection,
		position = 6
	)
	default boolean runEnabled()
	{
		return false;
	}

	@Alpha
	@ConfigItem(
		keyName = "runColor",
		name = "Run energy colour",
		description = "Colour of the run energy bracket",
		section = segmentsSection,
		position = 7
	)
	default Color runColor()
	{
		return new Color(255, 255, 0);
	}

	@Range(min = 0, max = 100)
	@ConfigItem(
		keyName = "runThreshold",
		name = "Run energy low (%)",
		description = "Below this percentage run energy counts as low and can alert",
		section = segmentsSection,
		position = 8
	)
	default int runThreshold()
	{
		return 20;
	}

	@ConfigItem(
		keyName = "runSide",
		name = "Run energy side",
		description = "Which side of your character the run energy bracket takes",
		section = segmentsSection,
		position = 9
	)
	default VerticalSide runSide()
	{
		return VerticalSide.BOTTOM;
	}

	@ConfigItem(
		keyName = "specialEnabled",
		name = "Add special attack",
		description = "Draw a bracket for special attack energy",
		section = segmentsSection,
		position = 10
	)
	default boolean specialEnabled()
	{
		return false;
	}

	@Alpha
	@ConfigItem(
		keyName = "specialColor",
		name = "Special attack colour",
		description = "Colour of the special attack bracket",
		section = segmentsSection,
		position = 11
	)
	default Color specialColor()
	{
		return new Color(0, 255, 0);
	}

	@Range(min = 0, max = 100)
	@ConfigItem(
		keyName = "specialThreshold",
		name = "Special attack low (%)",
		description = "Below this percentage special attack counts as low and can alert",
		section = segmentsSection,
		position = 12
	)
	default int specialThreshold()
	{
		return 25;
	}

	@ConfigItem(
		keyName = "specialSide",
		name = "Special attack side",
		description = "Which side of your character the special attack bracket takes",
		section = segmentsSection,
		position = 13
	)
	default VerticalSide specialSide()
	{
		return VerticalSide.TOP;
	}

	@ConfigItem(
		keyName = "specReadyPulse",
		name = "Pulse when spec is ready",
		description = "Pulse the special attack bracket once it reaches the level below",
		section = segmentsSection,
		position = 14
	)
	default boolean specReadyPulse()
	{
		return true;
	}

	@ConfigItem(
		keyName = "specReadyFromWeapon",
		name = "Ready when the weapon can spec",
		description = "Take the level that counts as ready from what your equipped weapon's special"
			+ " attack actually costs, rather than a fixed percentage."
			+ " Weapons the plugin does not know fall back to the percentage below",
		section = segmentsSection,
		position = 15
	)
	default boolean specReadyFromWeapon()
	{
		return true;
	}

	@Range(min = 25, max = 100)
	@ConfigItem(
		keyName = "specReadyAt",
		name = "Spec ready at (%)",
		description = "Special attack energy that counts as ready, used when the weapon's own cost"
			+ " is not known or the setting above is off",
		section = segmentsSection,
		position = 16
	)
	default int specReadyAt()
	{
		return 100;
	}

	@ConfigItem(
		keyName = "greyOutNoSpecial",
		name = "Grey out with no special",
		description = "Dim the special attack bracket while the weapon in your hand has no special"
			+ " attack. Follows the same weapon list as the setting above, so a weapon the plugin"
			+ " has not heard of reads as having none",
		section = segmentsSection,
		position = 17
	)
	default boolean greyOutNoSpecial()
	{
		return true;
	}

	@Alpha
	@ConfigItem(
		keyName = "specialIdleColor",
		name = "No-special colour",
		description = "Colour the special attack bracket takes while your weapon has no special",
		section = segmentsSection,
		position = 18
	)
	default Color specialIdleColor()
	{
		return new Color(120, 120, 125);
	}

	// ----------------------------------------------------------------- Outline

	@Range(min = 1, max = 12)
	@ConfigItem(
		keyName = "thickness",
		name = "Thickness",
		description = "How thick the brackets are drawn",
		section = outlineSection,
		position = 0
	)
	default int thickness()
	{
		return 3;
	}

	@Range(min = 0, max = 6)
	@ConfigItem(
		keyName = "glow",
		name = "Glow",
		description = "Soft halo passes around a bracket. Zero for a hard edge",
		section = outlineSection,
		position = 1
	)
	default int glow()
	{
		return 2;
	}

	@Range(min = 25, max = 300)
	@ConfigItem(
		keyName = "frameWidth",
		name = "Width (%)",
		description = "How far apart the left and right brackets sit, against your character's width."
			+ " 100 sits on them; above that gives clearance",
		section = outlineSection,
		position = 2
	)
	default int frameWidth()
	{
		return 118;
	}

	@Range(min = 25, max = 300)
	@ConfigItem(
		keyName = "frameHeight",
		name = "Height (%)",
		description = "How tall the brackets are, against your character's height."
			+ " 100 spans them from feet to the top of their head",
		section = outlineSection,
		position = 3
	)
	default int frameHeight()
	{
		return 106;
	}

	@Range(min = 0, max = 50)
	@ConfigItem(
		keyName = "footLength",
		name = "Return length (%)",
		description = "Length of the short turn at each end of a bar, as a share of its long side."
			+ " Zero leaves four plain bars with no corners; anything above turns them into"
			+ " brackets. Capped so two returns can never meet",
		section = outlineSection,
		position = 4
	)
	default int footLength()
	{
		return 0;
	}

	@Range(min = 0, max = 20)
	@ConfigItem(
		keyName = "cornerRadius",
		name = "Corner radius",
		description = "How rounded a bracket's corners are. Zero for square corners",
		section = outlineSection,
		position = 5
	)
	default int cornerRadius()
	{
		return 4;
	}

	@ConfigItem(
		keyName = "showTrack",
		name = "Show drained part",
		description = "Draw the used-up part of each bracket in a dim colour."
			+ " Switch off to let the bracket disappear as a vital drains",
		section = outlineSection,
		position = 6
	)
	default boolean showTrack()
	{
		return true;
	}

	@Alpha
	@ConfigItem(
		keyName = "trackColor",
		name = "Drained colour",
		description = "Colour of the used-up part of a bracket",
		section = outlineSection,
		position = 7
	)
	default Color trackColor()
	{
		return new Color(18, 20, 26, 150);
	}

	@Range(min = 25, max = 300)
	@ConfigItem(
		keyName = "scalePercent",
		name = "Scale (%)",
		description = "Overall size of the brackets and their text",
		section = outlineSection,
		position = 8
	)
	default int scalePercent()
	{
		return 100;
	}

	// --------------------------------------------------------------- Animation

	@ConfigItem(
		keyName = "animate",
		name = "Smooth motion",
		description = "Drain and refill segments smoothly instead of snapping",
		section = animationSection,
		position = 0
	)
	default boolean animate()
	{
		return true;
	}

	@Range(min = 50, max = 2000)
	@ConfigItem(
		keyName = "dropMillis",
		name = "Drop time (ms)",
		description = "How long a segment takes to drain after damage. Slower than the recovery"
			+ " so a hit is easy to catch",
		section = animationSection,
		position = 1
	)
	default int dropMillis()
	{
		return 450;
	}

	@Range(min = 50, max = 2000)
	@ConfigItem(
		keyName = "recoverMillis",
		name = "Recovery time (ms)",
		description = "How long a segment takes to refill after a heal or restore",
		section = animationSection,
		position = 2
	)
	default int recoverMillis()
	{
		return 200;
	}

	// ------------------------------------------------------------------ Alerts

	@ConfigItem(
		keyName = "alertMode",
		name = "Low-vital alert",
		description = "What lights up when a vital drops past its threshold",
		section = alertsSection,
		position = 0
	)
	default AlertMode alertMode()
	{
		return AlertMode.BAR;
	}

	@Range(min = 0, max = 100)
	@ConfigItem(
		keyName = "alertBrighten",
		name = "Brighten (%)",
		description = "How much brighter a segment goes once it is low",
		section = alertsSection,
		position = 1
	)
	default int alertBrighten()
	{
		return 45;
	}

	@ConfigItem(
		keyName = "alertPulse",
		name = "Pulse",
		description = "Fade the alert in and out rather than holding it steady, which is far"
			+ " easier to catch out of the corner of your eye",
		section = alertsSection,
		position = 2
	)
	default boolean alertPulse()
	{
		return true;
	}

	@Range(min = 0, max = 100)
	@ConfigItem(
		keyName = "pulseStrength",
		name = "Pulse strength (%)",
		description = "How hard a pulse swings. Raise it for a pulse that is hard to miss, lower it"
			+ " for a gentler one; zero holds steady instead of pulsing."
			+ " Applies to the low-vital alert and the spec-ready pulse alike",
		section = alertsSection,
		position = 3
	)
	default int pulseStrength()
	{
		return 100;
	}

	@ConfigItem(
		keyName = "alertUseWarningColor",
		name = "Use warning colour",
		description = "Also flip the segment to a warning colour once it is low",
		section = alertsSection,
		position = 4
	)
	default boolean alertUseWarningColor()
	{
		return false;
	}

	@Alpha
	@ConfigItem(
		keyName = "alertWarningColor",
		name = "Warning colour",
		description = "Colour a low segment flips to",
		section = alertsSection,
		position = 5
	)
	default Color alertWarningColor()
	{
		return new Color(232, 76, 62);
	}

	@ConfigItem(
		keyName = "alertSound",
		name = "Play a sound",
		description = "Sound once each time a vital crosses its threshold on the way down."
			+ " It does not repeat until the vital has recovered",
		section = alertsSection,
		position = 6
	)
	default boolean alertSound()
	{
		return false;
	}

	// -------------------------------------------------------------- Visibility

	@Range(min = 5, max = 100)
	@ConfigItem(
		keyName = "restingOpacity",
		name = "Resting opacity (%)",
		description = "Opacity of the brackets while you are out of combat",
		section = visibilitySection,
		position = 0
	)
	default int restingOpacity()
	{
		return 60;
	}

	@Range(min = 5, max = 100)
	@ConfigItem(
		keyName = "activeOpacity",
		name = "Active opacity (%)",
		description = "Opacity of the brackets while you are in combat",
		section = visibilitySection,
		position = 1
	)
	default int activeOpacity()
	{
		return 100;
	}

	@Range(min = 1, max = 60)
	@ConfigItem(
		keyName = "combatTimeout",
		name = "Combat lasts (seconds)",
		description = "How long after the last hit you still count as in combat, which is what"
			+ " the active opacity follows",
		section = visibilitySection,
		position = 2
	)
	default int combatTimeout()
	{
		return 8;
	}

	@ConfigItem(
		keyName = "hideOutOfCombat",
		name = "Hide out of combat",
		description = "Hide the brackets once you have been out of combat for a while",
		section = visibilitySection,
		position = 3
	)
	default boolean hideOutOfCombat()
	{
		return false;
	}

	@Range(min = 1, max = 60)
	@ConfigItem(
		keyName = "hideDelay",
		name = "Hide after (seconds)",
		description = "How long out of combat before the brackets go away",
		section = visibilitySection,
		position = 4
	)
	default int hideDelay()
	{
		return 6;
	}

	@ConfigItem(
		keyName = "idleHold",
		name = "An active prayer keeps up",
		description = "What stays on screen while a prayer is running, so the drain is visible",
		section = visibilitySection,
		position = 5
	)
	default IdleHold idleHold()
	{
		return IdleHold.PRAYER_BAR;
	}

	// ----------------------------------------------------------------- Effects

	@ConfigItem(
		keyName = "healPreview",
		name = "Restore preview",
		description = "Hovering food or a potion shows what it would restore as a lighter"
			+ " extension of that bracket",
		section = effectsSection,
		position = 0
	)
	default boolean healPreview()
	{
		return true;
	}

	@Alpha
	@ConfigItem(
		keyName = "healPreviewColor",
		name = "Preview colour",
		description = "Colour of the restore preview",
		section = effectsSection,
		position = 1
	)
	default Color healPreviewColor()
	{
		return new Color(255, 255, 255, 150);
	}

	@ConfigItem(
		keyName = "hitFlash",
		name = "Flash on damage",
		description = "Briefly brighten the hitpoints bracket when you are hit",
		section = effectsSection,
		position = 2
	)
	default boolean hitFlash()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showOverheal",
		name = "Show overheal",
		description = "Light the stretch above your normal maximum in a separate colour",
		section = effectsSection,
		position = 3
	)
	default boolean showOverheal()
	{
		return true;
	}

	@Alpha
	@ConfigItem(
		keyName = "overhealColor",
		name = "Overheal colour",
		description = "Colour of the stretch above your normal maximum",
		section = effectsSection,
		position = 4
	)
	default Color overhealColor()
	{
		return new Color(238, 255, 150);
	}

	@ConfigItem(
		keyName = "poisonTint",
		name = "Tint while poisoned",
		description = "Darken the hitpoints bracket while poisoned, and further under venom",
		section = effectsSection,
		position = 5
	)
	default boolean poisonTint()
	{
		return true;
	}

	@Alpha
	@ConfigItem(
		keyName = "poisonColor",
		name = "Poison colour",
		description = "Colour the hitpoints bracket is blended towards while poisoned",
		section = effectsSection,
		position = 6
	)
	default Color poisonColor()
	{
		return new Color(74, 130, 40);
	}

	@Alpha
	@ConfigItem(
		keyName = "venomColor",
		name = "Venom colour",
		description = "Colour the hitpoints bracket is blended towards under venom",
		section = effectsSection,
		position = 7
	)
	default Color venomColor()
	{
		return new Color(40, 70, 24);
	}

	// -------------------------------------------------------------- Text style

	@Range(min = 5, max = 100)
	@ConfigItem(
		keyName = "extrasOpacity",
		name = "Opacity (%)",
		description = "Opacity of every value and icon. Kept separate from the brackets so a faded"
			+ " resting HUD does not drag the readouts down with it",
		section = textSection,
		position = 0
	)
	default int extrasOpacity()
	{
		return 100;
	}

	@ConfigItem(
		keyName = "textFont",
		name = "Font",
		description = "Typeface for every value",
		section = textSection,
		position = 1
	)
	default TextFont textFont()
	{
		return TextFont.RUNESCAPE_SMALL;
	}

	@Range(min = 0, max = 4)
	@ConfigItem(
		keyName = "textOutline",
		name = "Outline",
		description = "Thickness of the dark outline drawn behind every value, in pixels."
			+ " Raise it to keep numbers readable over a bright scene; zero for none",
		section = textSection,
		position = 2
	)
	default int textOutline()
	{
		return 2;
	}

	@Alpha
	@ConfigItem(
		keyName = "textOutlineColor",
		name = "Outline colour",
		description = "Colour of that outline",
		section = textSection,
		position = 3
	)
	default Color textOutlineColor()
	{
		return new Color(0, 0, 0, 230);
	}

	@ConfigItem(
		keyName = "matchTextColors",
		name = "Colour text to match",
		description = "Write each value in its own bracket's colour. Switch off for plain white",
		section = textSection,
		position = 4
	)
	default boolean matchTextColors()
	{
		return true;
	}

	// ------------------------------------------------------ Values on brackets

	@ConfigItem(
		keyName = "showBarValues",
		name = "Show values on brackets",
		description = "Write each vital's value against its own bracket",
		section = bracketValuesSection,
		position = 0
	)
	default boolean showBarValues()
	{
		return true;
	}

	@ConfigItem(
		keyName = "hitpointsBarValue",
		name = "Hitpoints",
		description = "Write the hitpoints value against its bracket",
		section = bracketValuesSection,
		position = 1
	)
	default boolean hitpointsBarValue()
	{
		return true;
	}

	@ConfigItem(
		keyName = "prayerBarValue",
		name = "Prayer",
		description = "Write the prayer value against its bracket",
		section = bracketValuesSection,
		position = 2
	)
	default boolean prayerBarValue()
	{
		return true;
	}

	@ConfigItem(
		keyName = "runBarValue",
		name = "Run energy",
		description = "Write the run energy value against its bracket",
		section = bracketValuesSection,
		position = 3
	)
	default boolean runBarValue()
	{
		return true;
	}

	@ConfigItem(
		keyName = "specialBarValue",
		name = "Special attack",
		description = "Write the special attack value against its bracket",
		section = bracketValuesSection,
		position = 4
	)
	default boolean specialBarValue()
	{
		return true;
	}

	@ConfigItem(
		keyName = "barValueScale",
		name = "Scale with character",
		description = "Grow and shrink the values with your character as you zoom, so a value stays"
			+ " in proportion to its bar and to the icon it sits on",
		section = bracketValuesSection,
		position = 5
	)
	default boolean barValueScale()
	{
		return true;
	}

	@ConfigItem(
		keyName = "barValueStyle",
		name = "Style",
		description = "What to write against each bracket: the value on its own, against its"
			+ " maximum, as a percentage, or the value and percentage together",
		section = bracketValuesSection,
		position = 6
	)
	default ValueReadout barValueStyle()
	{
		return ValueReadout.CURRENT_MAX;
	}

	@Range(min = 6, max = 24)
	@ConfigItem(
		keyName = "barValueSize",
		name = "Size",
		description = "Size of the values written against the brackets, in pixels",
		section = bracketValuesSection,
		position = 7
	)
	default int barValueSize()
	{
		return 12;
	}

	@Range(min = 0, max = 60)
	@ConfigItem(
		keyName = "barValueDistance",
		name = "Distance",
		description = "How far each value sits outside its own bar, in pixels."
			+ " Zero centres it on the bar, which puts it over the bar's icon;"
			+ " which way it moves follows the side the bar is on",
		section = bracketValuesSection,
		position = 8
	)
	default int barValueDistance()
	{
		return 0;
	}

	@Range(min = -150, max = 150)
	@ConfigItem(
		keyName = "hitpointsValueX",
		name = "Hitpoints nudge X",
		description = "Moves the hitpoints value sideways from where it would otherwise sit",
		section = bracketValuesSection,
		position = 9
	)
	default int hitpointsValueX()
	{
		return 0;
	}

	@Range(min = -150, max = 150)
	@ConfigItem(
		keyName = "hitpointsValueY",
		name = "Hitpoints nudge Y",
		description = "Moves the hitpoints value up or down from where it would otherwise sit",
		section = bracketValuesSection,
		position = 10
	)
	default int hitpointsValueY()
	{
		return 0;
	}

	@Range(min = -150, max = 150)
	@ConfigItem(
		keyName = "prayerValueX",
		name = "Prayer nudge X",
		description = "Moves the prayer value sideways from where it would otherwise sit",
		section = bracketValuesSection,
		position = 11
	)
	default int prayerValueX()
	{
		return 0;
	}

	@Range(min = -150, max = 150)
	@ConfigItem(
		keyName = "prayerValueY",
		name = "Prayer nudge Y",
		description = "Moves the prayer value up or down from where it would otherwise sit",
		section = bracketValuesSection,
		position = 12
	)
	default int prayerValueY()
	{
		return 0;
	}

	@Range(min = -150, max = 150)
	@ConfigItem(
		keyName = "runValueX",
		name = "Run energy nudge X",
		description = "Moves the run energy value sideways from where it would otherwise sit",
		section = bracketValuesSection,
		position = 13
	)
	default int runValueX()
	{
		return 0;
	}

	@Range(min = -150, max = 150)
	@ConfigItem(
		keyName = "runValueY",
		name = "Run energy nudge Y",
		description = "Moves the run energy value up or down from where it would otherwise sit",
		section = bracketValuesSection,
		position = 14
	)
	default int runValueY()
	{
		return 0;
	}

	@Range(min = -150, max = 150)
	@ConfigItem(
		keyName = "specialValueX",
		name = "Special attack nudge X",
		description = "Moves the special attack value sideways from where it would otherwise sit",
		section = bracketValuesSection,
		position = 15
	)
	default int specialValueX()
	{
		return 0;
	}

	@Range(min = -150, max = 150)
	@ConfigItem(
		keyName = "specialValueY",
		name = "Special attack nudge Y",
		description = "Moves the special attack value up or down from where it would otherwise sit",
		section = bracketValuesSection,
		position = 16
	)
	default int specialValueY()
	{
		return 0;
	}

	// -------------------------------------------------------- Values in a row

	@ConfigItem(
		keyName = "showValueRow",
		name = "Show values in a row",
		description = "Gather every value into one line beside your character."
			+ " Independent of the values on the brackets - have either, both or neither",
		section = rowValuesSection,
		position = 0
	)
	default boolean showValueRow()
	{
		return false;
	}

	@ConfigItem(
		keyName = "hitpointsRowValue",
		name = "Hitpoints",
		description = "Include hitpoints in the row",
		section = rowValuesSection,
		position = 1
	)
	default boolean hitpointsRowValue()
	{
		return true;
	}

	@ConfigItem(
		keyName = "prayerRowValue",
		name = "Prayer",
		description = "Include prayer in the row",
		section = rowValuesSection,
		position = 2
	)
	default boolean prayerRowValue()
	{
		return true;
	}

	@ConfigItem(
		keyName = "runRowValue",
		name = "Run energy",
		description = "Include run energy in the row",
		section = rowValuesSection,
		position = 3
	)
	default boolean runRowValue()
	{
		return true;
	}

	@ConfigItem(
		keyName = "specialRowValue",
		name = "Special attack",
		description = "Include special attack in the row",
		section = rowValuesSection,
		position = 5
	)
	default boolean specialRowValue()
	{
		return true;
	}

	@ConfigItem(
		keyName = "readout",
		name = "Style",
		description = "What the row writes: the value on its own, against its maximum, as a"
			+ " percentage, or the value and percentage together",
		section = rowValuesSection,
		position = 5
	)
	default ValueReadout readout()
	{
		return ValueReadout.CURRENT_MAX;
	}

	@Range(min = 6, max = 24)
	@ConfigItem(
		keyName = "textSize",
		name = "Size",
		description = "Size of the row's text, in pixels",
		section = rowValuesSection,
		position = 6
	)
	default int textSize()
	{
		return 11;
	}

	@ConfigItem(
		keyName = "extrasPosition",
		name = "Position",
		description = "Whether the row sits below or above your character",
		section = rowValuesSection,
		position = 7
	)
	default ExtrasPosition extrasPosition()
	{
		return ExtrasPosition.BELOW;
	}

	// ------------------------------------------------------------ Prayer icons

	@ConfigItem(
		keyName = "showPrayers",
		name = "Show active prayers",
		description = "Icons for the prayers you currently have on",
		section = prayersSection,
		position = 0
	)
	default boolean showPrayers()
	{
		return false;
	}

	@ConfigItem(
		keyName = "hideOverheadPrayers",
		name = "Hide overheads",
		description = "Leave out the prayers the game already draws over your head - the"
			+ " protections, Retribution, Redemption and Smite - so the icons only tell you"
			+ " what the overhead does not. Protect Item is kept, having no overhead",
		section = prayersSection,
		position = 1
	)
	default boolean hideOverheadPrayers()
	{
		return true;
	}

	@Range(min = 8, max = 32)
	@ConfigItem(
		keyName = "prayerChipSize",
		name = "Icon size",
		description = "Size of each prayer icon, in pixels",
		section = prayersSection,
		position = 2
	)
	default int prayerChipSize()
	{
		return 16;
	}

	@ConfigItem(
		keyName = "prayerScaleWithCharacter",
		name = "Scale with character",
		description = "Grow and shrink the icons with your character as you zoom, so they stay in"
			+ " proportion. Off, they hold a fixed size on screen",
		section = prayersSection,
		position = 3
	)
	default boolean prayerScaleWithCharacter()
	{
		return true;
	}

	@ConfigItem(
		keyName = "prayerLayout",
		name = "Layout",
		description = "Attach the prayers to the prayer bracket - taking its side and running along"
			+ " it - or leave them stacked with the value row",
		section = prayersSection,
		position = 4
	)
	default PrayerLayout prayerLayout()
	{
		return PrayerLayout.ATTACHED;
	}

	@Range(min = 0, max = 80)
	@ConfigItem(
		keyName = "prayerDistance",
		name = "Distance",
		description = "How far the prayers sit outside the prayer bracket, in pixels."
			+ " Which way that is follows the side the bracket is on",
		section = prayersSection,
		position = 5
	)
	default int prayerDistance()
	{
		return 14;
	}

	@Range(min = -150, max = 150)
	@ConfigItem(
		keyName = "prayerNudgeX",
		name = "Nudge X",
		description = "Moves the prayers sideways from where they would otherwise sit",
		section = prayersSection,
		position = 6
	)
	default int prayerNudgeX()
	{
		return 0;
	}

	@Range(min = -150, max = 150)
	@ConfigItem(
		keyName = "prayerNudgeY",
		name = "Nudge Y",
		description = "Moves the prayers up or down from where they would otherwise sit",
		section = prayersSection,
		position = 7
	)
	default int prayerNudgeY()
	{
		return 0;
	}

	// ------------------------------------------------------------ Boost icons

	@ConfigItem(
		keyName = "showBoosts",
		name = "Show boosted levels",
		description = "An icon per combat skill showing the level it is currently at, so a potion,"
			+ " an imbued heart or a drain all read the same way",
		section = boostsSection,
		position = 0
	)
	default boolean showBoosts()
	{
		return false;
	}

	@ConfigItem(
		keyName = "showUnboosted",
		name = "Show unboosted skills",
		description = "Keep every skill on screen at its ordinary level. Off, a skill only appears"
			+ " while it is boosted or drained",
		section = boostsSection,
		position = 1
	)
	default boolean showUnboosted()
	{
		return false;
	}

	@Range(min = 8, max = 40)
	@ConfigItem(
		keyName = "boostIconSize",
		name = "Icon size",
		description = "Size of each skill icon, in pixels",
		section = boostsSection,
		position = 2
	)
	default int boostIconSize()
	{
		return 22;
	}

	@Range(min = 1, max = 5)
	@ConfigItem(
		keyName = "boostWrap",
		name = "Icons per line",
		description = "How many icons before the run wraps onto another line",
		section = boostsSection,
		position = 3
	)
	default int boostWrap()
	{
		return 5;
	}

	@Range(min = 6, max = 20)
	@ConfigItem(
		keyName = "boostLabelSize",
		name = "Level size",
		description = "Size of the level written over each icon, in pixels",
		section = boostsSection,
		position = 4
	)
	default int boostLabelSize()
	{
		return 12;
	}

	@ConfigItem(
		keyName = "showSlayerCount",
		name = "Show slayer task count",
		description = "A slayer icon alongside the combat levels, carrying the kills left on your"
			+ " current task. It stays away while you have no task",
		section = boostsSection,
		position = 5
	)
	default boolean showSlayerCount()
	{
		return false;
	}

	@Alpha
	@ConfigItem(
		keyName = "slayerCountColor",
		name = "Slayer colour",
		description = "Colour of the task count written on the slayer icon",
		section = boostsSection,
		position = 6
	)
	default Color slayerCountColor()
	{
		return new Color(190, 110, 255);
	}

	@ConfigItem(
		keyName = "boostScaleWithCharacter",
		name = "Scale with character",
		description = "Grow and shrink the icons with your character as you zoom, so they stay in"
			+ " proportion. Off, they hold a fixed size on screen",
		section = boostsSection,
		position = 7
	)
	default boolean boostScaleWithCharacter()
	{
		return true;
	}

	@Alpha
	@ConfigItem(
		keyName = "attackLevelColor",
		name = "Attack colour",
		description = "Colour of the level written on the attack icon",
		section = boostsSection,
		position = 8
	)
	default Color attackLevelColor()
	{
		return new Color(255, 0, 0);
	}

	@Alpha
	@ConfigItem(
		keyName = "strengthLevelColor",
		name = "Strength colour",
		description = "Colour of the level written on the strength icon",
		section = boostsSection,
		position = 9
	)
	default Color strengthLevelColor()
	{
		return new Color(255, 0, 0);
	}

	@Alpha
	@ConfigItem(
		keyName = "defenceLevelColor",
		name = "Defence colour",
		description = "Colour of the level written on the defence icon",
		section = boostsSection,
		position = 10
	)
	default Color defenceLevelColor()
	{
		return new Color(255, 0, 0);
	}

	@Alpha
	@ConfigItem(
		keyName = "rangedLevelColor",
		name = "Ranged colour",
		description = "Colour of the level written on the ranged icon",
		section = boostsSection,
		position = 11
	)
	default Color rangedLevelColor()
	{
		return new Color(0, 255, 0);
	}

	@Alpha
	@ConfigItem(
		keyName = "magicLevelColor",
		name = "Magic colour",
		description = "Colour of the level written on the magic icon",
		section = boostsSection,
		position = 12
	)
	default Color magicLevelColor()
	{
		return new Color(70, 145, 255);
	}

	@Range(min = 0, max = 80)
	@ConfigItem(
		keyName = "boostDistance",
		name = "Distance",
		description = "How far the icons sit outside the hitpoints bracket, in pixels."
			+ " Which way that is follows the side the bracket is on",
		section = boostsSection,
		position = 13
	)
	default int boostDistance()
	{
		return 16;
	}

	@Range(min = -150, max = 150)
	@ConfigItem(
		keyName = "boostNudgeX",
		name = "Nudge X",
		description = "Moves the icons sideways from where they would otherwise sit",
		section = boostsSection,
		position = 14
	)
	default int boostNudgeX()
	{
		return 0;
	}

	@Range(min = -150, max = 150)
	@ConfigItem(
		keyName = "boostNudgeY",
		name = "Nudge Y",
		description = "Moves the icons up or down from where they would otherwise sit",
		section = boostsSection,
		position = 15
	)
	default int boostNudgeY()
	{
		return 0;
	}

	// -------------------------------------------------------------- Bar icons

	@ConfigItem(
		keyName = "barIconsScale",
		name = "Scale with character",
		description = "Grow and shrink the icons with your character as you zoom, so they stay in"
			+ " proportion to the bar they sit on",
		section = barIconsSection,
		position = 0
	)
	default boolean barIconsScale()
	{
		return true;
	}

	@ConfigItem(
		keyName = "hitpointsBarIcon",
		name = "Hitpoints icon",
		description = "Put the hitpoints orb icon on the hitpoints bar",
		section = barIconsSection,
		position = 1
	)
	default boolean hitpointsBarIcon()
	{
		return true;
	}

	@Range(min = 6, max = 40)
	@ConfigItem(
		keyName = "hitpointsBarIconSize",
		name = "Hitpoints size",
		description = "Size of the hitpoints icon, in pixels",
		section = barIconsSection,
		position = 2
	)
	default int hitpointsBarIconSize()
	{
		return 16;
	}

	@Range(min = -200, max = 200)
	@ConfigItem(
		keyName = "hitpointsBarIconX",
		name = "Hitpoints nudge X",
		description = "Moves the hitpoints icon sideways along or off its bar",
		section = barIconsSection,
		position = 3
	)
	default int hitpointsBarIconX()
	{
		return 0;
	}

	@Range(min = -200, max = 200)
	@ConfigItem(
		keyName = "hitpointsBarIconY",
		name = "Hitpoints nudge Y",
		description = "Moves the hitpoints icon up or down its bar",
		section = barIconsSection,
		position = 4
	)
	default int hitpointsBarIconY()
	{
		return 0;
	}

	@ConfigItem(
		keyName = "prayerBarIcon",
		name = "Prayer icon",
		description = "Put the prayer orb icon on the prayer bar",
		section = barIconsSection,
		position = 5
	)
	default boolean prayerBarIcon()
	{
		return true;
	}

	@Range(min = 6, max = 40)
	@ConfigItem(
		keyName = "prayerBarIconSize",
		name = "Prayer size",
		description = "Size of the prayer icon, in pixels",
		section = barIconsSection,
		position = 6
	)
	default int prayerBarIconSize()
	{
		return 16;
	}

	@Range(min = -200, max = 200)
	@ConfigItem(
		keyName = "prayerBarIconX",
		name = "Prayer nudge X",
		description = "Moves the prayer icon sideways along or off its bar",
		section = barIconsSection,
		position = 7
	)
	default int prayerBarIconX()
	{
		return 0;
	}

	@Range(min = -200, max = 200)
	@ConfigItem(
		keyName = "prayerBarIconY",
		name = "Prayer nudge Y",
		description = "Moves the prayer icon up or down its bar",
		section = barIconsSection,
		position = 8
	)
	default int prayerBarIconY()
	{
		return 0;
	}

	@ConfigItem(
		keyName = "runBarIcon",
		name = "Run energy icon",
		description = "Put the run icon on the run energy bar. It switches to the stamina symbol"
			+ " while a stamina potion is up, as the orb does",
		section = barIconsSection,
		position = 9
	)
	default boolean runBarIcon()
	{
		return true;
	}

	@Range(min = 6, max = 40)
	@ConfigItem(
		keyName = "runBarIconSize",
		name = "Run energy size",
		description = "Size of the run energy icon, in pixels",
		section = barIconsSection,
		position = 10
	)
	default int runBarIconSize()
	{
		return 16;
	}

	@Range(min = -200, max = 200)
	@ConfigItem(
		keyName = "runBarIconX",
		name = "Run energy nudge X",
		description = "Moves the run energy icon sideways along or off its bar",
		section = barIconsSection,
		position = 11
	)
	default int runBarIconX()
	{
		return 0;
	}

	@Range(min = -200, max = 200)
	@ConfigItem(
		keyName = "runBarIconY",
		name = "Run energy nudge Y",
		description = "Moves the run energy icon up or down its bar",
		section = barIconsSection,
		position = 12
	)
	default int runBarIconY()
	{
		return 0;
	}

	@ConfigItem(
		keyName = "specialBarIcon",
		name = "Special attack icon",
		description = "Put the special attack orb icon on the special attack bar",
		section = barIconsSection,
		position = 13
	)
	default boolean specialBarIcon()
	{
		return true;
	}

	@Range(min = 6, max = 40)
	@ConfigItem(
		keyName = "specialBarIconSize",
		name = "Special attack size",
		description = "Size of the special attack icon, in pixels",
		section = barIconsSection,
		position = 14
	)
	default int specialBarIconSize()
	{
		return 16;
	}

	@Range(min = -200, max = 200)
	@ConfigItem(
		keyName = "specialBarIconX",
		name = "Special attack nudge X",
		description = "Moves the special attack icon sideways along or off its bar",
		section = barIconsSection,
		position = 15
	)
	default int specialBarIconX()
	{
		return 0;
	}

	@Range(min = -200, max = 200)
	@ConfigItem(
		keyName = "specialBarIconY",
		name = "Special attack nudge Y",
		description = "Moves the special attack icon up or down its bar",
		section = barIconsSection,
		position = 16
	)
	default int specialBarIconY()
	{
		return 0;
	}
}
