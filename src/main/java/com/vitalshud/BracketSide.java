package com.vitalshud;

/**
 * Which side of the character a vital's bracket takes.
 */
public enum BracketSide
{
	LEFT("Left"),
	RIGHT("Right"),
	BOTTOM("Bottom"),
	TOP("Top");

	private final String name;

	BracketSide(String name)
	{
		this.name = name;
	}

	/**
	 * Whether the bracket's long side runs vertically.
	 */
	public boolean isUpright()
	{
		return this == LEFT || this == RIGHT;
	}

	@Override
	public String toString()
	{
		return name;
	}
}
