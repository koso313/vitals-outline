package com.vitalshud;

public enum ValueReadout
{
	NONE("Nothing"),
	CURRENT("Current"),
	CURRENT_MAX("Current / max"),
	PERCENT("Percentage"),
	BOTH("Current / max and percentage");

	private final String name;

	ValueReadout(String name)
	{
		this.name = name;
	}

	public String format(int current, int max)
	{
		switch (this)
		{
			case CURRENT:
				return String.valueOf(current);
			case CURRENT_MAX:
				return current + "/" + max;
			case PERCENT:
				return percent(current, max) + "%";
			case BOTH:
				return current + "/" + max + "  " + percent(current, max) + "%";
			default:
				return null;
		}
	}

	private static int percent(int current, int max)
	{
		return max <= 0 ? 0 : Math.round(100f * current / max);
	}

	@Override
	public String toString()
	{
		return name;
	}
}
