package com.vitalshud;

/**
 * What an active prayer keeps on screen once the out-of-combat hide would
 * otherwise have taken the outline away, so prayer drain doesn't go unnoticed.
 */
public enum IdleHold
{
	NOTHING("Nothing"),
	PRAYER_BAR("The prayer segment"),
	WHOLE_HUD("The whole outline");

	private final String name;

	IdleHold(String name)
	{
		this.name = name;
	}

	@Override
	public String toString()
	{
		return name;
	}
}
