package com.vitalshud;

/**
 * Where the value text, prayer row and target bar sit relative to the brackets.
 */
public enum ExtrasPosition
{
	BELOW("Below"),
	ABOVE("Above");

	private final String name;

	ExtrasPosition(String name)
	{
		this.name = name;
	}

	@Override
	public String toString()
	{
		return name;
	}
}
