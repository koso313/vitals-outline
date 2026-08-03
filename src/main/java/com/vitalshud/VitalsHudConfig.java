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
		name = "Extras",
		description = "Restore preview, overheal, poison tint, values, prayers and target",
		position = 5,
		closedByDefault = true
	)
	String extrasSection = "extrasSection";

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
		return new Color(242, 122, 122);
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
	default BracketSide hitpointsSide()
	{
		return BracketSide.LEFT;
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
	default BracketSide prayerSide()
	{
		return BracketSide.RIGHT;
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
		return new Color(238, 226, 138);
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
	default BracketSide runSide()
	{
		return BracketSide.BOTTOM;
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
		return new Color(198, 154, 242);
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
	default BracketSide specialSide()
	{
		return BracketSide.TOP;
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

	@Range(min = 25, max = 100)
	@ConfigItem(
		keyName = "specReadyAt",
		name = "Spec ready at (%)",
		description = "Special attack energy that counts as ready",
		section = segmentsSection,
		position = 15
	)
	default int specReadyAt()
	{
		return 100;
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

	@Range(min = 5, max = 50)
	@ConfigItem(
		keyName = "footLength",
		name = "Return length (%)",
		description = "Length of the short turn at each end of a bracket, as a share of its long side."
			+ " Capped so the two returns can never meet",
		section = outlineSection,
		position = 4
	)
	default int footLength()
	{
		return 25;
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

	@ConfigItem(
		keyName = "alertUseWarningColor",
		name = "Use warning colour",
		description = "Also flip the segment to a warning colour once it is low",
		section = alertsSection,
		position = 3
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
		position = 4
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
		position = 5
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

	// ------------------------------------------------------------------ Extras

	@ConfigItem(
		keyName = "healPreview",
		name = "Restore preview",
		description = "Hovering food or a potion shows what it would restore as a lighter"
			+ " extension of that segment",
		section = extrasSection,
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
		section = extrasSection,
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
		section = extrasSection,
		position = 2
	)
	default boolean hitFlash()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showOverheal",
		name = "Show overheal",
		description = "Light the hitpoints bracket in a separate colour while you are above"
			+ " your normal maximum",
		section = extrasSection,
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
		description = "Colour the hitpoints bracket takes while overhealed",
		section = extrasSection,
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
		section = extrasSection,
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
		section = extrasSection,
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
		section = extrasSection,
		position = 7
	)
	default Color venomColor()
	{
		return new Color(40, 70, 24);
	}

	@ConfigItem(
		keyName = "extrasPosition",
		name = "Extras position",
		description = "Whether the value text, prayer row and target bar sit below or above"
			+ " your character",
		section = extrasSection,
		position = 8
	)
	default ExtrasPosition extrasPosition()
	{
		return ExtrasPosition.BELOW;
	}

	@Range(min = 5, max = 100)
	@ConfigItem(
		keyName = "extrasOpacity",
		name = "Extras opacity (%)",
		description = "Opacity of the value text, prayer row and target bar. Kept separate from the"
			+ " brackets so a faded resting HUD does not drag the readouts down with it",
		section = extrasSection,
		position = 9
	)
	default int extrasOpacity()
	{
		return 100;
	}

	@ConfigItem(
		keyName = "readout",
		name = "Value text",
		description = "Values written beside your character. Drawn at a fixed size, so it stays"
			+ " readable however far you zoom out",
		section = extrasSection,
		position = 10
	)
	default ValueReadout readout()
	{
		return ValueReadout.NONE;
	}

	@Range(min = 0, max = 24)
	@ConfigItem(
		keyName = "textSize",
		name = "Text size",
		description = "Size of the value text, in pixels. Zero removes the text without changing"
			+ " what it was set to show",
		section = extrasSection,
		position = 11
	)
	default int textSize()
	{
		return 11;
	}

	@ConfigItem(
		keyName = "textFont",
		name = "Text font",
		description = "Typeface for the value text and the target label",
		section = extrasSection,
		position = 12
	)
	default TextFont textFont()
	{
		return TextFont.RUNESCAPE_SMALL;
	}

	@ConfigItem(
		keyName = "matchTextColors",
		name = "Colour text to match",
		description = "Write each value in its own bracket's colour. Switch off for plain white",
		section = extrasSection,
		position = 13
	)
	default boolean matchTextColors()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showPrayers",
		name = "Show active prayers",
		description = "A row of the prayers you currently have on",
		section = extrasSection,
		position = 14
	)
	default boolean showPrayers()
	{
		return false;
	}

	@Range(min = 8, max = 32)
	@ConfigItem(
		keyName = "prayerChipSize",
		name = "Prayer row size",
		description = "Size of each entry in the active prayer row, in pixels",
		section = extrasSection,
		position = 15
	)
	default int prayerChipSize()
	{
		return 16;
	}

	@ConfigItem(
		keyName = "showTargetBar",
		name = "Show target bar",
		description = "A bar for whatever you are fighting",
		section = extrasSection,
		position = 16
	)
	default boolean showTargetBar()
	{
		return false;
	}

	@ConfigItem(
		keyName = "targetLabel",
		name = "Target label",
		description = "What to write on the target bar",
		section = extrasSection,
		position = 17
	)
	default TargetLabel targetLabel()
	{
		return TargetLabel.NAME;
	}

	@Alpha
	@ConfigItem(
		keyName = "targetColor",
		name = "Target colour",
		description = "Fill colour of the target bar",
		section = extrasSection,
		position = 18
	)
	default Color targetColor()
	{
		return new Color(212, 84, 76);
	}
}
