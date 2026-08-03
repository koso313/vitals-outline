package com.vitalshud;

public enum TargetLabel
{
	NONE("Nothing"),
	NAME("Name"),
	PERCENT("Percentage"),
	BOTH("Name and percentage");

	private final String name;

	TargetLabel(String name)
	{
		this.name = name;
	}

	@Override
	public String toString()
	{
		return name;
	}
}
