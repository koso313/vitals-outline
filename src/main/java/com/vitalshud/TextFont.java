package com.vitalshud;

import java.awt.Font;
import net.runelite.client.ui.FontManager;

/**
 * Typeface for the value text and labels.
 */
public enum TextFont
{
	RUNESCAPE_SMALL("RuneScape small"),
	RUNESCAPE("RuneScape"),
	RUNESCAPE_BOLD("RuneScape bold"),
	SANS_SERIF("Sans serif");

	private final String name;

	TextFont(String name)
	{
		this.name = name;
	}

	public Font font(int size)
	{
		switch (this)
		{
			case RUNESCAPE:
				return FontManager.getRunescapeFont().deriveFont((float) size);
			case RUNESCAPE_BOLD:
				return FontManager.getRunescapeBoldFont().deriveFont((float) size);
			case SANS_SERIF:
				return new Font(Font.SANS_SERIF, Font.BOLD, size);
			default:
				return FontManager.getRunescapeSmallFont().deriveFont(Font.BOLD, (float) size);
		}
	}

	/**
	 * Whether this font wants antialiasing. The game's own faces are pixel fonts
	 * and smear when smoothed; an ordinary outline font needs it to look right.
	 */
	public boolean antialias()
	{
		return this == SANS_SERIF;
	}

	@Override
	public String toString()
	{
		return name;
	}
}
