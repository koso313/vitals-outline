package com.vitalshud;

/**
 * Which end special attack or run energy takes.
 *
 * <p>Only the two flat sides are offered, leaving the uprights to hitpoints and
 * prayer.
 */
public enum VerticalSide
{
	TOP("Top", BracketSide.TOP),
	BOTTOM("Bottom", BracketSide.BOTTOM);

	private final String name;
	private final BracketSide side;

	VerticalSide(String name, BracketSide side)
	{
		this.name = name;
		this.side = side;
	}

	public BracketSide bracketSide()
	{
		return side;
	}

	public VerticalSide opposite()
	{
		return this == TOP ? BOTTOM : TOP;
	}

	@Override
	public String toString()
	{
		return name;
	}
}
