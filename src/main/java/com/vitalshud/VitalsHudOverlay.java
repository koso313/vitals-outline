package com.vitalshud;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.inject.Inject;
import net.runelite.api.Actor;
import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.Perspective;
import net.runelite.api.Player;
import net.runelite.api.Point;
import net.runelite.api.Prayer;
import net.runelite.api.coords.LocalPoint;
import net.runelite.client.game.SpriteManager;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

/**
 * Draws a bracket per vital around your character, plus the optional readouts
 * beside them.
 */
public class VitalsHudOverlay extends Overlay
{
	private static final int EXTRA_GAP = 4;
	private static final int TARGET_BAR_WIDTH = 110;
	private static final int TARGET_BAR_HEIGHT = 11;

	/**
	 * How far the poison and venom tints pull the hitpoints colour down.
	 */
	private static final float POISON_BLEND = 0.45f;
	private static final float VENOM_BLEND = 0.7f;

	/**
	 * How far a damage flash pulls the hitpoints bracket towards white.
	 */
	private static final float FLASH_BLEND = 0.6f;

	/**
	 * Length of one alert pulse, in milliseconds.
	 */
	private static final double PULSE_PERIOD = 900d;

	/**
	 * World height a character is measured as. A fixed value rather than the
	 * model's logical height, so a halberd, a tall hat or an animation cannot
	 * change how big the brackets come out.
	 */
	private static final int PLAYER_HEIGHT = 200;

	/**
	 * Side of one tile in world units, which is the ruler the player's own tile
	 * polygon provides.
	 */
	private static final double TILE_SIZE = 128d;

	/**
	 * Half-length of the rulers laid on the ground when the tile itself cannot be
	 * measured.
	 */
	private static final int RULER = 64;

	/**
	 * Directions the ruler is laid in, as local offsets. A ruler pointing across
	 * the camera keeps its full length on screen while one pointing away from it
	 * is squashed by the camera's pitch, so the longest of several directions is
	 * the one that measures true.
	 */
	private static final int[][] RULER_DIRECTIONS = {{1, 0}, {0, 1}, {1, 1}, {1, -1}};

	/**
	 * Frame width as a share of the character's height, before the width setting
	 * is applied.
	 */
	private static final double ASPECT = 0.45d;

	/**
	 * On-screen character height that the thickness, glow and text sizes are
	 * expressed against.
	 */
	private static final double REFERENCE_HEIGHT = 130d;

	/**
	 * Bounds on the measured camera squash, guarding against a reading taken from
	 * a projection that came back nonsense.
	 */
	private static final double MIN_SQUASH = 0.15d;
	private static final double MAX_SQUASH = 1.2d;

	/**
	 * Cap on a bracket's return, as a share of the frame's other side. Without it
	 * a tall narrow frame gives returns long enough to meet in the middle.
	 */
	private static final double MAX_FOOT = 0.4d;

	private static final float MIN_SCALE = 0.25f;
	private static final float MAX_SCALE = 6f;

	private final Client client;
	private final VitalsHudPlugin plugin;
	private final VitalsHudConfig config;
	private final SpriteManager spriteManager;

	/**
	 * Rebuilt in place each frame rather than allocated, since the render runs
	 * every frame and the list is at most four entries long.
	 */
	private final List<VitalType> segments = new ArrayList<>(VitalType.values().length);

	/**
	 * Last usable reading of how big a world unit is on screen, kept so a frame
	 * where nothing can be projected does not resize the brackets.
	 */
	private double lastPixelsPerUnit;

	/**
	 * Last usable reading of how far the camera's tilt squashes a standing
	 * character, kept for the frames where it cannot be measured.
	 */
	private double lastSquash = 1d;

	@Inject
	private VitalsHudOverlay(Client client, VitalsHudPlugin plugin, VitalsHudConfig config,
		SpriteManager spriteManager)
	{
		this.client = client;
		this.plugin = plugin;
		this.config = config;
		this.spriteManager = spriteManager;

		setPosition(OverlayPosition.DYNAMIC);

		// Drawing above the world rather than into the scene keeps the brackets on
		// top of the model instead of being clipped by it.
		setLayer(OverlayLayer.UNDER_WIDGETS);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		Player local = client.getLocalPlayer();
		if (local == null)
		{
			return null;
		}

		refreshSegments();
		if (segments.isEmpty())
		{
			return null;
		}

		boolean combat = plugin.inCombat();
		boolean prayerOn = plugin.isPrayerActive();
		boolean hidden = config.hideOutOfCombat() && plugin.pastHideDelay();

		// An active prayer can keep either the prayer bracket or the whole set on
		// screen, so the drain is still visible after the rest would have gone.
		boolean holdAll = hidden && prayerOn && config.idleHold() == IdleHold.WHOLE_HUD;
		boolean holdPrayer = hidden && prayerOn && config.idleHold() == IdleHold.PRAYER_BAR;

		if (hidden && !holdAll && !holdPrayer)
		{
			return null;
		}

		Rectangle2D model = modelBounds(local);
		if (model == null || model.getHeight() <= 0d)
		{
			return null;
		}

		// Thickness, glow and text follow how big the character is on screen, so a
		// distant character gets a proportionally lighter frame.
		float scale = (float) Math.max(MIN_SCALE,
			Math.min(MAX_SCALE, model.getHeight() / REFERENCE_HEIGHT));

		Rectangle2D frame = frame(model, config.scalePercent() / 100f);

		RenderingHints previousHints = graphics.getRenderingHints();
		applyQualityHints(graphics);

		Composite previousComposite = graphics.getComposite();
		float opacity = (combat ? config.activeOpacity() : config.restingOpacity()) / 100f;
		graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.min(1f, opacity)));

		float thickness = Math.max(1f, config.thickness() * scale);
		int glow = config.glow();
		boolean anyLow = config.alertMode() == AlertMode.HUD && anyLow();

		Map<BracketSide, Integer> placed = new EnumMap<>(BracketSide.class);
		Map<BracketSide, Double> feet = footLengths(frame);
		double clearance = thickness * 2.5d;

		for (VitalType type : segments)
		{
			if (hidden && !holdAll && type != VitalType.PRAYER)
			{
				continue;
			}

			BracketSide side = side(type);
			int stacked = placed.merge(side, 1, Integer::sum) - 1;

			Rectangle2D bounds = bracketFrame(frame, side, clearance, stacked);
			double foot = feet.get(side);

			Shape bracket = OutlineRenderer.bracket(bounds, side, foot, config.cornerRadius() * scale);

			drawBracket(graphics, bracket, thickness, glow, type, anyLow,
				fillRange(bracket, side, foot, feet, clearance));
		}

		drawExtras(graphics, local, frame);

		graphics.setComposite(previousComposite);
		graphics.setRenderingHints(previousHints);

		return null;
	}

	private void drawBracket(Graphics2D graphics, Shape bracket, float thickness, int glow,
		VitalType type, boolean hudAlert, float[] range)
	{
		VitalsHudPlugin.Reading reading = plugin.reading(type);
		if (reading == null)
		{
			return;
		}

		float fraction = plugin.meterState(type).advance(reading.fraction(), config.animate(),
			config.dropMillis(), config.recoverMillis());
		fraction = Math.max(0f, Math.min(1f, fraction));

		// The bracket is always drawn end to end; only the fill is held inside the
		// range, so the shape stays whole while the drain stops at its neighbours.
		if (config.showTrack())
		{
			OutlineRenderer.stroke(graphics, bracket, thickness, 0, config.trackColor());
		}

		// The preview sits past the current level, so it starts where the fill
		// stops rather than at the beginning of the bracket.
		if (plugin.getPreviewType() == type && plugin.getPreviewAmount() > 0)
		{
			float previewTop = Math.min(1f,
				(reading.current + plugin.getPreviewAmount()) / (float) reading.scale());

			if (previewTop > fraction)
			{
				OutlineRenderer.stroke(graphics,
					OutlineRenderer.subPath(bracket, at(range, fraction), at(range, previewTop)),
					thickness, 0, config.healPreviewColor());
			}
		}

		// Overheal takes only the stretch past your real maximum. Recolouring the
		// whole bracket instead made the hitpoints colour setting look broken
		// whenever a brew was up.
		float realMaxAt = -1f;
		if (type == VitalType.HITPOINTS && config.showOverheal() && reading.isOverhealed())
		{
			realMaxAt = reading.realMax / (float) reading.scale();
		}

		float mainTop = realMaxAt >= 0f ? Math.min(fraction, realMaxAt) : fraction;

		OutlineRenderer.stroke(graphics,
			OutlineRenderer.subPath(bracket, range[0], at(range, mainTop)),
			thickness, glow, segmentColor(type, reading, hudAlert));

		if (realMaxAt >= 0f && fraction > realMaxAt)
		{
			OutlineRenderer.stroke(graphics,
				OutlineRenderer.subPath(bracket, at(range, realMaxAt), at(range, fraction)),
				thickness, glow, config.overhealColor());
		}
	}

	/**
	 * Places a 0..1 level inside the stretch a bracket's fill may use.
	 */
	private static float at(float[] range, float level)
	{
		return range[0] + (range[1] - range[0]) * Math.max(0f, Math.min(1f, level));
	}

	/**
	 * The bracket's colour once overheal, the poison tint, a damage flash and any
	 * alert have been applied.
	 */
	private Color segmentColor(VitalType type, VitalsHudPlugin.Reading reading, boolean hudAlert)
	{
		Color color = configuredColor(type);

		if (type == VitalType.HITPOINTS)
		{
			if (config.poisonTint())
			{
				int poison = plugin.getPoisonState();
				if (poison == 2)
				{
					color = OutlineRenderer.blend(color, config.venomColor(), VENOM_BLEND);
				}
				else if (poison == 1)
				{
					color = OutlineRenderer.blend(color, config.poisonColor(), POISON_BLEND);
				}
			}

			float flash = plugin.hitFlash();
			if (flash > 0f)
			{
				color = OutlineRenderer.blend(color, Color.WHITE, flash * FLASH_BLEND);
			}
		}

		boolean alert = config.alertMode() != AlertMode.OFF
			&& (hudAlert || (config.alertMode() == AlertMode.BAR && isLow(type, reading)));

		if (alert)
		{
			if (config.alertUseWarningColor())
			{
				color = config.alertWarningColor();
			}

			color = OutlineRenderer.blend(color, Color.WHITE,
				config.alertBrighten() / 100f * (config.alertPulse() ? pulse() : 1f));
		}
		else if (type == VitalType.SPECIAL && config.specReadyPulse()
			&& reading.current >= config.specReadyAt())
		{
			color = OutlineRenderer.blend(color, Color.WHITE, 0.5f * pulse());
		}

		return color;
	}

	/**
	 * A 0..1 wave used to fade alerts in and out. Driven by the clock rather than
	 * frame count so the rate does not follow the frame rate.
	 */
	private static float pulse()
	{
		double phase = System.currentTimeMillis() % PULSE_PERIOD / PULSE_PERIOD;
		return (float) (0.5d + 0.5d * Math.sin(phase * 2d * Math.PI));
	}

	/**
	 * Which vitals get a bracket. Hitpoints and prayer are always in; the rest
	 * are opt-in.
	 */
	private void refreshSegments()
	{
		segments.clear();
		segments.add(VitalType.HITPOINTS);
		segments.add(VitalType.PRAYER);

		if (config.runEnabled())
		{
			segments.add(VitalType.RUN);
		}

		if (config.specialEnabled())
		{
			segments.add(VitalType.SPECIAL);
		}
	}

	private boolean anyLow()
	{
		for (VitalType type : segments)
		{
			VitalsHudPlugin.Reading reading = plugin.reading(type);
			if (reading != null && isLow(type, reading))
			{
				return true;
			}
		}

		return false;
	}

	private boolean isLow(VitalType type, VitalsHudPlugin.Reading reading)
	{
		return reading.fraction() * 100f < threshold(type);
	}

	// -------------------------------------------------------------- Measuring

	/**
	 * The box the character's body occupies on screen.
	 *
	 * <p>Built from two things read off the client - how many pixels a world unit
	 * covers, and how far the camera's tilt squashes a standing figure - rather
	 * than from the model's outline. The outline is the obvious source and the
	 * wrong one: it is the silhouette of everything the character carries, so a
	 * scythe is as much a part of it as an arm, and no box loose enough to keep a
	 * cape is tight enough to throw the scythe out.
	 *
	 * <p>Measuring instead of tracing makes equipment structurally incapable of
	 * changing the result, while still following zoom, distance and camera angle,
	 * because both measurements come from the client every frame.
	 */
	private Rectangle2D modelBounds(Player local)
	{
		LocalPoint location = local.getLocalLocation();
		if (location == null)
		{
			return null;
		}

		int plane = client.getTopLevelWorldView().getPlane();
		Point feet = Perspective.localToCanvas(client, location, plane, 0);
		if (feet == null)
		{
			return null;
		}

		double pixelsPerUnit = measureScale(local, location, plane);
		if (pixelsPerUnit <= 0d)
		{
			return null;
		}

		double height = PLAYER_HEIGHT * pixelsPerUnit
			* squashFactor(location, plane, feet, pixelsPerUnit);
		double width = PLAYER_HEIGHT * ASPECT * pixelsPerUnit;

		return new Rectangle2D.Double(
			feet.getX() - width / 2d,
			feet.getY() - height,
			width,
			height);
	}

	/**
	 * The return length each side would use, worked out once so that a bracket can
	 * see how far its neighbours reach into the corners.
	 */
	private Map<BracketSide, Double> footLengths(Rectangle2D frame)
	{
		Map<BracketSide, Double> feet = new EnumMap<>(BracketSide.class);

		for (BracketSide side : BracketSide.values())
		{
			double along = side.isUpright() ? frame.getHeight() : frame.getWidth();
			double across = side.isUpright() ? frame.getWidth() : frame.getHeight();

			// Capped against the other side so the two returns cannot reach far
			// enough to meet, which a tall narrow frame would otherwise do.
			feet.put(side, Math.min(along * (config.footLength() / 100d), across * MAX_FOOT));
		}

		return feet;
	}

	/**
	 * The stretch of a bracket its fill is allowed to use, as fractions of the
	 * bracket's length.
	 *
	 * <p>Where a neighbour reaches into a corner, the fill stops short of it. The
	 * bracket itself is still drawn end to end - only the coloured part is held
	 * back, so a drain empties from where the neighbouring bracket ends rather
	 * than from a corner hidden behind it.
	 *
	 * <p>Only the uprights give way. Doing the same for the flat brackets left
	 * them almost nothing to fill: an upright's return may run to nearly half the
	 * frame's width, so the two of them together claimed most of the top edge.
	 */
	private float[] fillRange(Shape bracket, BracketSide side, double foot,
		Map<BracketSide, Double> feet, double clearance)
	{
		double total = OutlineRenderer.length(bracket);
		if (!side.isUpright() || total <= 0d)
		{
			return new float[]{0f, 1f};
		}

		// A bracket runs from the start of one return to the end of the other, so
		// clearing a corner means clearing this bracket's own return as well as
		// however far the neighbour reaches back along it.
		double lo = occupies(BracketSide.BOTTOM)
			? foot + feet.get(BracketSide.BOTTOM) + clearance : 0d;
		double hi = occupies(BracketSide.TOP)
			? foot + feet.get(BracketSide.TOP) + clearance : 0d;

		float start = (float) Math.max(0d, Math.min(0.45d, lo / total));
		float end = (float) Math.max(0.55d, Math.min(1d, 1d - hi / total));

		return new float[]{start, end};
	}

	private boolean occupies(BracketSide side)
	{
		for (VitalType type : segments)
		{
			if (side(type) == side)
			{
				return true;
			}
		}

		return false;
	}

	/**
	 * The box one bracket is drawn on.
	 *
	 * <p>Every bracket sits on the full frame, so the four of them line up into one
	 * shape. The only adjustment is for brackets that would otherwise land on top
	 * of each other, which are pushed outwards instead.
	 *
	 * @param stacked how many brackets already share this side
	 */
	private static Rectangle2D bracketFrame(Rectangle2D frame, BracketSide side, double clearance,
		int stacked)
	{
		if (stacked == 0)
		{
			return frame;
		}

		double x = frame.getX();
		double y = frame.getY();
		double width = frame.getWidth();
		double height = frame.getHeight();
		double push = stacked * clearance * 2d;

		if (side.isUpright())
		{
			if (side == BracketSide.LEFT)
			{
				x -= push;
			}

			width += push;
		}
		else
		{
			if (side == BracketSide.TOP)
			{
				y -= push;
			}

			height += push;
		}

		return new Rectangle2D.Double(x, y, Math.max(1d, width), Math.max(1d, height));
	}

	/**
	 * The brackets' box: the model's box grown by the width and height settings,
	 * about its own centre so it stays on the character.
	 */
	private Rectangle2D frame(Rectangle2D model, float scale)
	{
		double width = model.getWidth() * (config.frameWidth() / 100d) * scale;
		double height = model.getHeight() * (config.frameHeight() / 100d) * scale;

		return new Rectangle2D.Double(
			model.getCenterX() - width / 2d,
			model.getCenterY() - height / 2d,
			width,
			height);
	}

	/**
	 * How far the camera's tilt squashes a standing character, as a share of their
	 * full height. One looking level at them, less as the camera swings overhead.
	 *
	 * <p>Read off the client by projecting a point level with their head, rather
	 * than worked out from the camera angle. That projection fails when zoomed
	 * right in and the point leaves the viewport, but the reading barely moves
	 * between frames, so the last good one stands in.
	 */
	private double squashFactor(LocalPoint location, int plane, Point feet, double pixelsPerUnit)
	{
		Point head = Perspective.localToCanvas(client, location, plane, PLAYER_HEIGHT);

		if (head != null && pixelsPerUnit > 0d)
		{
			double measured = (feet.getY() - head.getY()) / (PLAYER_HEIGHT * pixelsPerUnit);

			if (measured > MIN_SQUASH && measured < MAX_SQUASH)
			{
				lastSquash = measured;
			}
		}

		return lastSquash;
	}

	/**
	 * How many pixels one world unit covers at the character's position.
	 *
	 * @return pixels per world unit, or 0 if nothing could be measured
	 */
	private double measureScale(Player local, LocalPoint location, int plane)
	{
		// The player's own tile is a ready-made ruler of known size, and the client
		// hands it over already projected.
		double best = measureTile(local.getCanvasTilePoly());

		if (best <= 0d)
		{
			best = measureGround(location, plane);
		}

		// Zoomed right in the tile runs off screen and cannot be projected. Its
		// size barely moves between frames, so the last good reading stands in
		// rather than letting the frame collapse.
		if (best > 0d)
		{
			lastPixelsPerUnit = best;
			return best;
		}

		return lastPixelsPerUnit;
	}

	/**
	 * Pixels per world unit taken from a tile polygon: the longest of its sides
	 * and diagonals, each against the distance it covers on the ground.
	 */
	private static double measureTile(Polygon tile)
	{
		if (tile == null || tile.npoints < 4)
		{
			return 0d;
		}

		double best = 0d;

		for (int i = 0; i < 4; i++)
		{
			best = Math.max(best, span(tile, i, (i + 1) % 4) / TILE_SIZE);
		}

		double diagonal = TILE_SIZE * Math.sqrt(2d);
		best = Math.max(best, span(tile, 0, 2) / diagonal);
		best = Math.max(best, span(tile, 1, 3) / diagonal);

		return best;
	}

	private static double span(Polygon tile, int from, int to)
	{
		return Math.hypot(tile.xpoints[to] - tile.xpoints[from], tile.ypoints[to] - tile.ypoints[from]);
	}

	/**
	 * Fallback ruler laid on the ground either side of the character, for when the
	 * tile polygon is unavailable.
	 */
	private double measureGround(LocalPoint location, int plane)
	{
		double best = 0d;

		for (int[] direction : RULER_DIRECTIONS)
		{
			// Diagonals cover more ground than the axes, so their length is taken
			// out again afterwards rather than reading as a bigger world.
			double length = Math.sqrt(direction[0] * direction[0] + direction[1] * direction[1]);

			int dx = (int) Math.round(direction[0] * RULER / length);
			int dy = (int) Math.round(direction[1] * RULER / length);

			Point from = Perspective.localToCanvas(client,
				new LocalPoint(location.getX() - dx, location.getY() - dy,
					client.getTopLevelWorldView()), plane, 0);
			Point to = Perspective.localToCanvas(client,
				new LocalPoint(location.getX() + dx, location.getY() + dy,
					client.getTopLevelWorldView()), plane, 0);

			if (from == null || to == null)
			{
				continue;
			}

			double pixels = Math.hypot(to.getX() - from.getX(), to.getY() - from.getY());
			best = Math.max(best, pixels / (RULER * 2d));
		}

		return best;
	}

	/**
	 * Quality settings for the whole overlay.
	 *
	 * <p>Pure stroke control is the one that matters most: Java2D normalises
	 * strokes by default, which snaps a thin bracket's edges to the pixel grid.
	 */
	private static void applyQualityHints(Graphics2D graphics)
	{
		graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		graphics.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
		graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
		graphics.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION,
			RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY);
		graphics.setRenderingHint(RenderingHints.KEY_COLOR_RENDERING,
			RenderingHints.VALUE_COLOR_RENDER_QUALITY);
		graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
			RenderingHints.VALUE_INTERPOLATION_BILINEAR);

		// The value text uses the game's own pixel font, which smears when it is
		// antialiased. Left off, it stays crisp and matches the rest of the UI.
		graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
			RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
	}

	// ------------------------------------------------------------------ Extras

	/**
	 * The readouts under or over the brackets.
	 *
	 * <p>Deliberately drawn at a fixed size rather than scaled with the character:
	 * text and icons that shrink as you zoom out stop being readable, which is the
	 * opposite of what a readout is for. Only their position follows the frame.
	 *
	 * <p>They also carry their own opacity instead of the brackets', so a faded
	 * resting HUD does not drag the icons down with it.
	 */
	private void drawExtras(Graphics2D graphics, Player local, Rectangle2D frame)
	{
		boolean below = config.extrasPosition() == ExtrasPosition.BELOW;
		int centerX = (int) frame.getCenterX();
		int y = (int) (below ? frame.getMaxY() + EXTRA_GAP : frame.getMinY() - EXTRA_GAP);

		Composite previous = graphics.getComposite();
		graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
			Math.min(1f, config.extrasOpacity() / 100f)));

		int size = config.textSize();
		if (size > 0 && config.readout() != ValueReadout.NONE)
		{
			if (drawReadout(graphics, centerX, below ? y + size : y, size))
			{
				y += below ? size + EXTRA_GAP : -(size + EXTRA_GAP);
			}
		}

		if (config.showTargetBar())
		{
			if (drawTargetBar(graphics, local, centerX, below ? y : y - TARGET_BAR_HEIGHT))
			{
				y += below ? TARGET_BAR_HEIGHT + EXTRA_GAP : -(TARGET_BAR_HEIGHT + EXTRA_GAP);
			}
		}

		if (config.showPrayers())
		{
			int chip = config.prayerChipSize();
			drawPrayerRow(graphics, centerX, below ? y : y - chip, chip);
		}

		graphics.setComposite(previous);
	}

	/**
	 * One line carrying every bracket's value, in the order they are laid out.
	 *
	 * <p>Drawn a value at a time rather than as one string so each can take its
	 * own bracket's colour, which is what makes a row of four numbers readable at
	 * a glance.
	 *
	 * @return whether anything was written
	 */
	private boolean drawReadout(Graphics2D graphics, int centerX, int y, int size)
	{
		List<String> values = new ArrayList<>(segments.size());
		List<Color> colors = new ArrayList<>(segments.size());

		for (VitalType type : segments)
		{
			VitalsHudPlugin.Reading reading = plugin.reading(type);
			if (reading == null)
			{
				continue;
			}

			String value = config.readout().format(reading.current, reading.max);
			if (value == null)
			{
				continue;
			}

			values.add(value);
			colors.add(config.matchTextColors() ? configuredColor(type) : Color.WHITE);
		}

		if (values.isEmpty())
		{
			return false;
		}

		Font previousFont = graphics.getFont();
		Object previousHint = graphics.getRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING);
		applyFont(graphics, size);

		FontMetrics metrics = graphics.getFontMetrics();
		int spacing = metrics.stringWidth("  ");

		int total = -spacing;
		for (String value : values)
		{
			total += metrics.stringWidth(value) + spacing;
		}

		int x = centerX - total / 2;

		for (int i = 0; i < values.size(); i++)
		{
			String value = values.get(i);

			graphics.setColor(Color.BLACK);
			graphics.drawString(value, x + 1, y + 1);
			graphics.setColor(colors.get(i));
			graphics.drawString(value, x, y);

			x += metrics.stringWidth(value) + spacing;
		}

		graphics.setFont(previousFont);
		graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, previousHint);

		return true;
	}

	/**
	 * Sets the configured face, turning smoothing on only for the one font that
	 * wants it. The game's own faces are pixel fonts and smear when smoothed.
	 */
	private void applyFont(Graphics2D graphics, int size)
	{
		TextFont font = config.textFont();

		graphics.setFont(font.font(size));
		graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
			font.antialias() ? RenderingHints.VALUE_TEXT_ANTIALIAS_ON
				: RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
	}

	private boolean drawTargetBar(Graphics2D graphics, Player local, int centerX, int y)
	{
		Actor target = local.getInteracting();
		if (!(target instanceof NPC))
		{
			return false;
		}

		NPC npc = (NPC) target;
		int ratio = npc.getHealthRatio();
		int healthScale = npc.getHealthScale();

		// An untouched monster publishes no health, so it reads as full rather
		// than as an empty bar.
		float health = ratio < 0 || healthScale <= 0 ? 1f : Math.min(1f, ratio / (float) healthScale);

		int width = TARGET_BAR_WIDTH;
		int height = TARGET_BAR_HEIGHT;
		int x = centerX - width / 2;

		fillRounded(graphics, x, y, width, height, config.trackColor());
		fillRounded(graphics, x, y, Math.round(width * health), height, config.targetColor());

		String label = targetLabel(npc, health);
		if (label != null)
		{
			drawCentered(graphics, label, centerX, y + height - 2, Color.WHITE,
				Math.min(config.textSize(), height));
		}

		return true;
	}

	private String targetLabel(NPC npc, float health)
	{
		String percent = Math.round(health * 100f) + "%";

		switch (config.targetLabel())
		{
			case NAME:
				return npc.getName();
			case PERCENT:
				return percent;
			case BOTH:
				return npc.getName() == null ? percent : npc.getName() + "  " + percent;
			default:
				return null;
		}
	}

	/**
	 * The prayers currently on, drawn with the game's own icons where it has one
	 * and a lettered chip where it does not.
	 */
	private void drawPrayerRow(Graphics2D graphics, int centerX, int y, int size)
	{
		List<Prayer> active = plugin.getActivePrayers();
		if (active.isEmpty())
		{
			return;
		}

		int gap = Math.max(3, size / 4);
		int spacing = size + gap;
		int x = centerX - (active.size() * spacing - gap) / 2;

		Font previous = graphics.getFont();
		graphics.setFont(FontManager.getRunescapeSmallFont().deriveFont(Font.BOLD, size * 0.62f));
		FontMetrics metrics = graphics.getFontMetrics();

		for (Prayer prayer : active)
		{
			BufferedImage icon = icon(prayer);

			if (icon != null)
			{
				drawIcon(graphics, icon, x, y, size);
			}
			else
			{
				drawPrayerChip(graphics, prayer, x, y, size, metrics);
			}

			x += spacing;
		}

		graphics.setFont(previous);
	}

	/**
	 * Fits an icon inside its square without distorting it.
	 *
	 * <p>Prayer sprites are not square, so stretching one to fill the box squashed
	 * it. Scaling by the tighter of the two axes and centring what is left keeps
	 * the artwork's proportions.
	 */
	private static void drawIcon(Graphics2D graphics, BufferedImage icon, int x, int y, int size)
	{
		int width = icon.getWidth();
		int height = icon.getHeight();

		if (width <= 0 || height <= 0)
		{
			return;
		}

		double fit = Math.min(size / (double) width, size / (double) height);
		int drawWidth = Math.max(1, (int) Math.round(width * fit));
		int drawHeight = Math.max(1, (int) Math.round(height * fit));

		graphics.drawImage(icon, x + (size - drawWidth) / 2, y + (size - drawHeight) / 2,
			drawWidth, drawHeight, null);
	}

	private BufferedImage icon(Prayer prayer)
	{
		Integer spriteId = PrayerIcons.spriteId(prayer);

		// A sprite that has not been loaded yet comes back null; the chip stands in
		// until it arrives rather than leaving a gap in the row.
		return spriteId == null ? null : spriteManager.getSprite(spriteId, 0);
	}

	private void drawPrayerChip(Graphics2D graphics, Prayer prayer, int x, int y, int size,
		FontMetrics metrics)
	{
		// Near solid: the row carries its own opacity now, so the chip does not
		// need to be translucent to keep from shouting.
		graphics.setColor(OutlineRenderer.withAlpha(ActivePrayers.color(prayer), 235));
		graphics.fill(new RoundRectangle2D.Float(x, y, size, size, 4f, 4f));

		graphics.setColor(new Color(0, 0, 0, 150));
		graphics.setStroke(new BasicStroke(1f));
		graphics.draw(new RoundRectangle2D.Float(x, y, size, size, 4f, 4f));

		String label = ActivePrayers.label(prayer);
		int textX = x + (size - metrics.stringWidth(label)) / 2;
		int textY = y + (size + metrics.getAscent() - metrics.getDescent()) / 2;

		graphics.setColor(Color.BLACK);
		graphics.drawString(label, textX + 1, textY + 1);
		graphics.setColor(Color.WHITE);
		graphics.drawString(label, textX, textY);
	}

	private void fillRounded(Graphics2D graphics, int x, int y, int width, int height, Color color)
	{
		if (width <= 0)
		{
			return;
		}

		graphics.setColor(color);
		graphics.fill(new RoundRectangle2D.Float(x, y, width, height, height / 2f, height / 2f));
	}

	private void drawCentered(Graphics2D graphics, String text, int centerX, int y, Color color, int size)
	{
		Font previousFont = graphics.getFont();
		Object previousHint = graphics.getRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING);
		applyFont(graphics, size);

		FontMetrics metrics = graphics.getFontMetrics();
		int x = centerX - metrics.stringWidth(text) / 2;

		graphics.setColor(Color.BLACK);
		graphics.drawString(text, x + 1, y + 1);
		graphics.setColor(color);
		graphics.drawString(text, x, y);

		graphics.setFont(previousFont);
		graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, previousHint);
	}

	// ------------------------------------------------------- Per-vital settings

	private Color configuredColor(VitalType type)
	{
		switch (type)
		{
			case HITPOINTS:
				return config.hitpointsColor();
			case PRAYER:
				return config.prayerColor();
			case RUN:
				return config.runColor();
			default:
				return config.specialColor();
		}
	}

	private int threshold(VitalType type)
	{
		switch (type)
		{
			case HITPOINTS:
				return config.hitpointsThreshold();
			case PRAYER:
				return config.prayerThreshold();
			case RUN:
				return config.runThreshold();
			default:
				return config.specialThreshold();
		}
	}

	private BracketSide side(VitalType type)
	{
		switch (type)
		{
			case HITPOINTS:
				return config.hitpointsSide();
			case PRAYER:
				return config.prayerSide();
			case RUN:
				return config.runSide();
			default:
				return config.specialSide();
		}
	}
}
