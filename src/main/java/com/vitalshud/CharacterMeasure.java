package com.vitalshud;

import java.awt.Polygon;
import java.awt.geom.Rectangle2D;
import net.runelite.api.Client;
import net.runelite.api.Perspective;
import net.runelite.api.Player;
import net.runelite.api.Point;
import net.runelite.api.coords.LocalPoint;

/**
 * Works out the box a character's body occupies on screen.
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
 *
 * <p>Kept apart from the drawing because it is the one part of this plugin with
 * arithmetic worth checking without a client attached.
 */
class CharacterMeasure
{
	/**
	 * World height a character is measured as. A fixed value rather than the
	 * model's logical height, so a halberd, a tall hat or an animation cannot
	 * change how big the brackets come out.
	 */
	static final int PLAYER_HEIGHT = 200;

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
	 * Frame width as a share of the character's height.
	 */
	private static final double ASPECT = 0.45d;

	/**
	 * Bounds on the measured camera squash, guarding against a reading taken from
	 * a projection that came back nonsense.
	 */
	private static final double MIN_SQUASH = 0.15d;
	private static final double MAX_SQUASH = 1.2d;

	private final Client client;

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

	CharacterMeasure(Client client)
	{
		this.client = client;
	}

	/**
	 * The box the character's body occupies on screen, or null if this frame
	 * cannot be measured at all.
	 */
	Rectangle2D bounds(Player local)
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

		double pixelsPerUnit = pixelsPerUnit(local, location, plane);
		if (pixelsPerUnit <= 0d)
		{
			return null;
		}

		double squash = squash(location, plane, feet, pixelsPerUnit);

		return box(feet.getX(), feet.getY(), pixelsPerUnit, squash);
	}

	/**
	 * The box a character of the measured size stands in, given where their feet
	 * are. Split out from the reading so the arithmetic can be checked on its
	 * own.
	 */
	static Rectangle2D box(double feetX, double feetY, double pixelsPerUnit, double squash)
	{
		double height = PLAYER_HEIGHT * pixelsPerUnit * squash;
		double width = PLAYER_HEIGHT * ASPECT * pixelsPerUnit;

		return new Rectangle2D.Double(feetX - width / 2d, feetY - height, width, height);
	}

	/**
	 * How many pixels one world unit covers at the character's position.
	 *
	 * @return pixels per world unit, or 0 if nothing has ever been measured
	 */
	private double pixelsPerUnit(Player local, LocalPoint location, int plane)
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
	 * How far the camera's tilt squashes a standing character, as a share of
	 * their full height. One looking level at them, less as the camera swings
	 * overhead.
	 *
	 * <p>Read off the client by projecting a point level with their head, rather
	 * than worked out from the camera angle. That projection fails when zoomed
	 * right in and the point leaves the viewport, but the reading barely moves
	 * between frames, so the last good one stands in.
	 */
	private double squash(LocalPoint location, int plane, Point feet, double pixelsPerUnit)
	{
		Point head = Perspective.localToCanvas(client, location, plane, PLAYER_HEIGHT);

		if (head != null && pixelsPerUnit > 0d)
		{
			double measured = (feet.getY() - head.getY()) / (PLAYER_HEIGHT * pixelsPerUnit);

			if (usableSquash(measured))
			{
				lastSquash = measured;
			}
		}

		return lastSquash;
	}

	/**
	 * Whether a squash reading is close enough to sane to keep.
	 */
	static boolean usableSquash(double measured)
	{
		return measured > MIN_SQUASH && measured < MAX_SQUASH;
	}

	/**
	 * Pixels per world unit taken from a tile polygon: the longest of its sides
	 * and diagonals, each against the distance it covers on the ground.
	 */
	static double measureTile(Polygon tile)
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
	 * Fallback ruler laid on the ground either side of the character, for when
	 * the tile polygon is unavailable.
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
}
