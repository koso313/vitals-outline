package com.vitalshud;

/**
 * How far a low-vital alert spreads. One segment only lights the vital that
 * dropped; the whole outline lights everything so it is visible without having
 * to pick out a particular segment.
 */
public enum AlertMode
{
	OFF("Off"),
	BAR("The segment that dropped"),
	HUD("The whole outline");

	private final String name;

	AlertMode(String name)
	{
		this.name = name;
	}

	@Override
	public String toString()
	{
		return name;
	}
}
