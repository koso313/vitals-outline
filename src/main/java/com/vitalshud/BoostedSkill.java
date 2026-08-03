package com.vitalshud;

import net.runelite.api.Skill;
import net.runelite.api.gameval.SpriteID;

/**
 * A combat skill whose current level is worth watching, and the game's own icon
 * for it.
 *
 * <p>Reading the level directly rather than tracking what raised it means every
 * source is covered at once - potions, an imbued heart, a Dwarven rock cake
 * draining you - without a table of effects to keep up to date.
 */
enum BoostedSkill
{
	ATTACK(Skill.ATTACK, SpriteID.Staticons.ATTACK),
	STRENGTH(Skill.STRENGTH, SpriteID.Staticons.STRENGTH),
	DEFENCE(Skill.DEFENCE, SpriteID.Staticons.DEFENCE),
	RANGED(Skill.RANGED, SpriteID.Staticons.RANGED),
	MAGIC(Skill.MAGIC, SpriteID.Staticons.MAGIC);

	private final Skill skill;
	private final int sprite;

	BoostedSkill(Skill skill, int sprite)
	{
		this.skill = skill;
		this.sprite = sprite;
	}

	Skill skill()
	{
		return skill;
	}

	int sprite()
	{
		return sprite;
	}
}
