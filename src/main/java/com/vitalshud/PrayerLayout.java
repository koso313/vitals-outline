package com.vitalshud;

/**
 * How the active prayer row is arranged.
 */
public enum PrayerLayout
{
	/**
	 * Attached to the prayer bracket, taking its side and running along it - a
	 * column beside an upright, a row above or below a flat one.
	 */
	ATTACHED("Beside the prayer bracket"),

	READOUTS("With the other readouts");

	private final String name;

	PrayerLayout(String name)
	{
		this.name = name;
	}

	@Override
	public String toString()
	{
		return name;
	}
}
