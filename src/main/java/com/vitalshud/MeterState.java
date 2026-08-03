package com.vitalshud;

/**
 * The level a segment is currently drawn at, which trails the real value so the
 * outline drains rather than snapping. One of these is kept per vital.
 */
final class MeterState
{
	/**
	 * A drop and a recovery are eased over their configured time. Three time
	 * constants lands within a couple of percent of the target, so treating the
	 * configured duration as three tau makes the setting mean what it says.
	 */
	private static final float TAU_DIVISOR = 3f;

	private float displayed = -1f;
	private long lastFrame;

	/**
	 * Moves the drawn level towards the real one and returns where it now sits.
	 *
	 * @param target  real level, 0..1
	 * @param animate false to snap straight to the target
	 * @param dropMs  time a fall should take
	 * @param riseMs  time a rise should take
	 */
	float advance(float target, boolean animate, int dropMs, int riseMs)
	{
		long now = System.currentTimeMillis();

		// First frame, or the plugin was off for a while - start where the value
		// actually is rather than sweeping up from empty.
		if (displayed < 0f || !animate)
		{
			displayed = target;
			lastFrame = now;
			return displayed;
		}

		long elapsed = now - lastFrame;
		lastFrame = now;

		// A long gap means the client was paused or the outline was hidden;
		// sweeping across it would look like a phantom hit.
		if (elapsed <= 0 || elapsed > 1000)
		{
			displayed = target;
			return displayed;
		}

		float duration = Math.max(1f, (target < displayed ? dropMs : riseMs) / TAU_DIVISOR);
		float step = 1f - (float) Math.exp(-elapsed / duration);

		displayed += (target - displayed) * step;

		// Settle exactly rather than creeping, so a full segment reads as full.
		if (Math.abs(target - displayed) < 0.001f)
		{
			displayed = target;
		}

		return displayed;
	}

	void reset()
	{
		displayed = -1f;
	}
}
