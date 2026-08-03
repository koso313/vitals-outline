package com.vitalshud;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Path2D;
import java.awt.geom.PathIterator;
import java.awt.geom.Rectangle2D;

/**
 * Builds and paints the brackets that frame the player.
 *
 * <p>Each vital gets its own bracket rather than a share of one closed shape.
 * That keeps every bracket the same size and shape as its neighbours, which a
 * split silhouette never manages - a model is lopsided by nature, since it
 * carries a weapon on one side and a cape behind.
 *
 * <p>A bracket drains by tracing part of its own path, so the fill follows the
 * corners rather than being clipped by them.
 */
final class OutlineRenderer
{
	/**
	 * How finely curves are broken into lines when measuring and trimming a
	 * bracket. Half a pixel is well under what the stroke can show.
	 */
	private static final double FLATNESS = 0.5d;

	/**
	 * One bracket: a long side with a short return turned inwards at each end.
	 *
	 * <p>The path is built starting from the end the bracket should fill from, so
	 * trimming it to a fraction drains it in the right direction - upwards on the
	 * uprights, left to right on the flat ones.
	 */
	static Shape bracket(Rectangle2D frame, BracketSide side, double foot, double radius)
	{
		double left = frame.getMinX();
		double right = frame.getMaxX();
		double top = frame.getMinY();
		double bottom = frame.getMaxY();

		// A corner cannot be rounder than the return it turns into, nor than half
		// the side it turns off.
		double along = side.isUpright() ? frame.getHeight() : frame.getWidth();
		double r = Math.max(0d, Math.min(radius, Math.min(foot, along / 2d)));

		Path2D.Double path = new Path2D.Double();

		switch (side)
		{
			case LEFT:
				path.moveTo(left + foot, bottom);
				path.lineTo(left + r, bottom);
				path.quadTo(left, bottom, left, bottom - r);
				path.lineTo(left, top + r);
				path.quadTo(left, top, left + r, top);
				path.lineTo(left + foot, top);
				break;

			case RIGHT:
				path.moveTo(right - foot, bottom);
				path.lineTo(right - r, bottom);
				path.quadTo(right, bottom, right, bottom - r);
				path.lineTo(right, top + r);
				path.quadTo(right, top, right - r, top);
				path.lineTo(right - foot, top);
				break;

			case BOTTOM:
				path.moveTo(left, bottom - foot);
				path.lineTo(left, bottom - r);
				path.quadTo(left, bottom, left + r, bottom);
				path.lineTo(right - r, bottom);
				path.quadTo(right, bottom, right, bottom - r);
				path.lineTo(right, bottom - foot);
				break;

			default:
				path.moveTo(left, top + foot);
				path.lineTo(left, top + r);
				path.quadTo(left, top, left + r, top);
				path.lineTo(right - r, top);
				path.quadTo(right, top, right, top + r);
				path.lineTo(right, top + foot);
				break;
		}

		return path;
	}

	/**
	 * The stretch of a path between two fractions of its length, or null when
	 * that stretch is empty.
	 */
	static Shape subPath(Shape path, double from, double to)
	{
		double total = length(path);
		if (total <= 0d)
		{
			return null;
		}

		double start = total * clamp(Math.min(from, to));
		double end = total * clamp(Math.max(from, to));

		if (end - start < 0.01d)
		{
			return null;
		}

		Path2D.Double trimmed = new Path2D.Double();
		double[] coords = new double[6];
		double travelled = 0d;
		double previousX = 0d;
		double previousY = 0d;
		boolean begun = false;

		for (PathIterator it = path.getPathIterator(null, FLATNESS); !it.isDone(); it.next())
		{
			int type = it.currentSegment(coords);

			if (type == PathIterator.SEG_MOVETO)
			{
				previousX = coords[0];
				previousY = coords[1];
				continue;
			}

			if (type != PathIterator.SEG_LINETO)
			{
				continue;
			}

			double dx = coords[0] - previousX;
			double dy = coords[1] - previousY;
			double segment = Math.sqrt(dx * dx + dy * dy);

			if (segment > 0d)
			{
				// Where this segment overlaps the stretch being kept.
				double overlapFrom = Math.max(start, travelled);
				double overlapTo = Math.min(end, travelled + segment);

				if (overlapTo > overlapFrom)
				{
					double t0 = (overlapFrom - travelled) / segment;
					double t1 = (overlapTo - travelled) / segment;

					if (!begun)
					{
						trimmed.moveTo(previousX + dx * t0, previousY + dy * t0);
						begun = true;
					}

					trimmed.lineTo(previousX + dx * t1, previousY + dy * t1);
				}
			}

			travelled += segment;
			previousX = coords[0];
			previousY = coords[1];
		}

		return begun ? trimmed : null;
	}

	static double length(Shape path)
	{
		double[] coords = new double[6];
		double total = 0d;
		double previousX = 0d;
		double previousY = 0d;

		for (PathIterator it = path.getPathIterator(null, FLATNESS); !it.isDone(); it.next())
		{
			int type = it.currentSegment(coords);

			if (type == PathIterator.SEG_LINETO)
			{
				double dx = coords[0] - previousX;
				double dy = coords[1] - previousY;
				total += Math.sqrt(dx * dx + dy * dy);
			}

			if (type == PathIterator.SEG_MOVETO || type == PathIterator.SEG_LINETO)
			{
				previousX = coords[0];
				previousY = coords[1];
			}
		}

		return total;
	}

	/**
	 * Lays a bracket down in passes: a soft glow, a dark rim for contrast, the
	 * colour itself, then a bright core. The rim is what keeps it legible over
	 * pale ground, which a single stroke never manages.
	 */
	static void stroke(Graphics2D g, Shape path, float thickness, int glow, Color color)
	{
		if (path == null)
		{
			return;
		}

		for (int pass = glow; pass > 0; pass--)
		{
			g.setStroke(stroke(thickness + pass * 2.2f));
			g.setColor(withAlpha(color, 34 - pass * 4));
			g.draw(path);
		}

		g.setStroke(stroke(thickness + 2.2f));
		g.setColor(new Color(0, 0, 0, 130));
		g.draw(path);

		g.setStroke(stroke(thickness));
		g.setColor(color);
		g.draw(path);

		// A thinner, brighter pass down the middle gives the stroke a lit edge
		// instead of reading as a flat band of colour.
		g.setStroke(stroke(Math.max(1f, thickness * 0.42f)));
		g.setColor(withAlpha(blend(color, Color.WHITE, 0.55f), 190));
		g.draw(path);
	}

	private static BasicStroke stroke(float width)
	{
		return new BasicStroke(Math.max(0.5f, width), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
	}

	private static double clamp(double value)
	{
		return Math.max(0d, Math.min(1d, value));
	}

	static Color blend(Color from, Color to, float amount)
	{
		float t = Math.max(0f, Math.min(1f, amount));

		return new Color(
			Math.round(from.getRed() + (to.getRed() - from.getRed()) * t),
			Math.round(from.getGreen() + (to.getGreen() - from.getGreen()) * t),
			Math.round(from.getBlue() + (to.getBlue() - from.getBlue()) * t),
			from.getAlpha());
	}

	static Color withAlpha(Color color, int alpha)
	{
		int scaled = Math.max(0, Math.min(255, alpha * color.getAlpha() / 255));
		return new Color(color.getRed(), color.getGreen(), color.getBlue(), scaled);
	}

	private OutlineRenderer()
	{
	}
}
