package com.vitalshud;

import java.awt.Shape;
import java.awt.geom.PathIterator;
import java.awt.geom.Rectangle2D;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class OutlineRendererTest
{
	private static final Rectangle2D FRAME = new Rectangle2D.Double(0, 0, 100, 200);
	private static final double TOLERANCE = 0.5d;

	@Test
	public void subPathTakesTheRequestedShareOfTheLength()
	{
		Shape bracket = OutlineRenderer.bracket(FRAME, BracketSide.LEFT, 20d, 0d);
		double full = length(bracket);

		assertEquals(full / 2d, length(OutlineRenderer.subPath(bracket, 0d, 0.5d)), TOLERANCE);
		assertEquals(full / 4d, length(OutlineRenderer.subPath(bracket, 0d, 0.25d)), TOLERANCE);
		assertEquals(full, length(OutlineRenderer.subPath(bracket, 0d, 1d)), TOLERANCE);
	}

	@Test
	public void subPathHandlesAMiddleStretch()
	{
		Shape bracket = OutlineRenderer.bracket(FRAME, BracketSide.RIGHT, 20d, 0d);
		double full = length(bracket);

		assertEquals(full / 2d, length(OutlineRenderer.subPath(bracket, 0.25d, 0.75d)), TOLERANCE);
	}

	@Test
	public void subPathIgnoresTheOrderOfItsBounds()
	{
		Shape bracket = OutlineRenderer.bracket(FRAME, BracketSide.BOTTOM, 20d, 0d);

		assertEquals(
			length(OutlineRenderer.subPath(bracket, 0.2d, 0.8d)),
			length(OutlineRenderer.subPath(bracket, 0.8d, 0.2d)),
			TOLERANCE);
	}

	@Test
	public void anEmptyStretchGivesNothingToDraw()
	{
		Shape bracket = OutlineRenderer.bracket(FRAME, BracketSide.TOP, 20d, 0d);

		assertNull(OutlineRenderer.subPath(bracket, 0.5d, 0.5d));
		assertNull(OutlineRenderer.subPath(bracket, 0d, 0d));
	}

	@Test
	public void bracketsAreTheSameLengthWhicheverSideTheyTake()
	{
		Rectangle2D square = new Rectangle2D.Double(0, 0, 100, 100);

		double left = length(OutlineRenderer.bracket(square, BracketSide.LEFT, 20d, 0d));
		double right = length(OutlineRenderer.bracket(square, BracketSide.RIGHT, 20d, 0d));
		double bottom = length(OutlineRenderer.bracket(square, BracketSide.BOTTOM, 20d, 0d));

		assertEquals(left, right, TOLERANCE);
		assertEquals(left, bottom, TOLERANCE);
	}

	@Test
	public void aRoundedBracketStillSpansItsSide()
	{
		Shape square = OutlineRenderer.bracket(FRAME, BracketSide.LEFT, 20d, 0d);
		Shape rounded = OutlineRenderer.bracket(FRAME, BracketSide.LEFT, 20d, 8d);

		assertNotNull(rounded);

		// Rounding cuts the corners, so the path can only get shorter - but not by
		// so much that the bracket stops reaching along its side.
		assertTrue(length(rounded) < length(square));
		assertTrue(length(rounded) > length(square) * 0.8d);
	}

	private static double length(Shape path)
	{
		double[] coords = new double[6];
		double total = 0d;
		double previousX = 0d;
		double previousY = 0d;

		for (PathIterator it = path.getPathIterator(null, 0.1d); !it.isDone(); it.next())
		{
			int type = it.currentSegment(coords);

			if (type == PathIterator.SEG_LINETO)
			{
				total += Math.hypot(coords[0] - previousX, coords[1] - previousY);
			}

			previousX = coords[0];
			previousY = coords[1];
		}

		return total;
	}
}
