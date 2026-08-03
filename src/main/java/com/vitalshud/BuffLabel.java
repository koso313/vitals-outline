package com.vitalshud;

/**
 * What is written over a buff icon.
 */
public enum BuffLabel
{
	TIMER("Time left"),
	LEVEL("Boosted level"),
	NONE("Nothing");

	private final String name;

	BuffLabel(String name)
	{
		this.name = name;
	}

	@Override
	public String toString()
	{
		return name;
	}
}
