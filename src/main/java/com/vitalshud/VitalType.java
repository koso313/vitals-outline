package com.vitalshud;

/**
 * The vitals the outline can represent. Declaration order is the order segments
 * are laid out around the player, so hitpoints and prayer take the first two
 * slots and the optional ones follow.
 */
public enum VitalType
{
	HITPOINTS("Hitpoints"),
	PRAYER("Prayer"),
	RUN("Run energy"),
	SPECIAL("Special attack");

	private final String name;

	VitalType(String name)
	{
		this.name = name;
	}

	@Override
	public String toString()
	{
		return name;
	}
}
