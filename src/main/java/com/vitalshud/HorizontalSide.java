package com.vitalshud;

/**
 * Which flank hitpoints or prayer takes.
 *
 * <p>Only the two uprights are offered, so neither can be put somewhere it would
 * collide with the vitals that own the top and bottom.
 */
public enum HorizontalSide
{
	LEFT("Left", BracketSide.LEFT),
	RIGHT("Right", BracketSide.RIGHT);

	private final String name;
	private final BracketSide side;

	HorizontalSide(String name, BracketSide side)
	{
		this.name = name;
		this.side = side;
	}

	public BracketSide bracketSide()
	{
		return side;
	}

	public HorizontalSide opposite()
	{
		return this == LEFT ? RIGHT : LEFT;
	}

	@Override
	public String toString()
	{
		return name;
	}
}
