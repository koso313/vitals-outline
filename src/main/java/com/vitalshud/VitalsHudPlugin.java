package com.vitalshud;

import com.google.inject.Provides;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.inject.Inject;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Actor;
import net.runelite.api.Client;
import net.runelite.api.EquipmentInventorySlot;
import net.runelite.api.GameState;
import net.runelite.api.Hitsplat;
import net.runelite.api.Item;
import net.runelite.api.ItemComposition;
import net.runelite.api.ItemContainer;
import net.runelite.api.MenuEntry;
import net.runelite.api.NPC;
import net.runelite.api.NPCComposition;
import net.runelite.api.Player;
import net.runelite.api.Prayer;
import net.runelite.api.Skill;
import net.runelite.api.SoundEffectID;
import net.runelite.api.events.ClientTick;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

@Slf4j
@PluginDescriptor(
	name = "Vitals Outline",
	description = "Brackets around your character that drain with hitpoints, prayer and run energy",
	tags = {"hitpoints", "prayer", "run", "energy", "outline", "highlight", "vitals"}
)
public class VitalsHudPlugin extends Plugin
{
	/**
	 * The poison varp counts upwards for poison and jumps past this once the
	 * damage becomes venom.
	 */
	private static final int VENOM_THRESHOLD = 1000000;

	/**
	 * Special attack energy is stored in tenths of a percent.
	 */
	private static final int SPECIAL_SCALE = 10;

	/**
	 * How long the damage flash lasts.
	 */
	private static final long FLASH_MILLIS = 350L;

	/**
	 * Items that make prayer potions restore more. Matched on name so that the
	 * imbued and upgraded variants are all covered by one entry.
	 */
	private static final String[] HOLY_WRENCH_ITEMS = {"holy wrench", "ring of the gods (i)",
		"prayer cape", "max cape"};

	/**
	 * Settings from earlier versions of this plugin that no longer exist. They
	 * are cleared once on start-up so an old profile does not carry dead keys
	 * around forever.
	 */
	private static final String[] RETIRED_KEYS = {
		"hitpointsEnabled", "prayerEnabled",
		"hitpointsShape", "hitpointsFill", "hitpointsPattern",
		"prayerShape", "prayerFill", "prayerPattern",
		"specialShape", "specialFill", "specialPattern",
		"runShape", "runFill", "runPattern",
		"offsetX", "offsetY", "gap", "barLength", "barThickness", "barSpacing", "altDrag",
		"shape", "fill", "pattern", "pipCount", "barEnds", "outline", "outlineColor", "shadow",
		"hitpointsDetached", "hitpointsDetachedX", "hitpointsDetachedY",
		"prayerDetached", "prayerDetachedX", "prayerDetachedY",
		"specialDetached", "specialDetachedX", "specialDetachedY",
		"runDetached", "runDetachedX", "runDetachedY",
		"bodyFit", "bodyWidth", "bodyHeight", "roundness", "outlineShape",
		"startAngle", "segmentGap", "expand", "mirrorWithCamera",
		"scaleWithZoom", "scaleWithCharacter", "useModelOutline", "modelTrim",
		"swingTimer", "swingTimerColor",
		"barValueDirection", "prayerDirection",
		"showTargetBar", "targetLabel", "targetColor",
		"showBuffTimers", "showBuffs", "buffIconSize", "buffWrap", "buffLabel",
		"buffTimerSize", "buffDistance", "buffNudgeX", "buffNudgeY",
		"boostedColor", "drainedColor", "levelColor",
		"barValueDistance", "hitpointsValueX", "hitpointsValueY",
		"prayerValueX", "prayerValueY", "runValueX", "runValueY",
		"specialValueX", "specialValueY",
		"showValueRow", "hitpointsRowValue", "prayerRowValue", "runRowValue", "specialRowValue",
		"readout", "textSize", "extrasPosition", "prayerLayout"
	};

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private VitalsHudConfig config;

	@Inject
	private ConfigManager configManager;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private ItemManager itemManager;

	@Inject
	private VitalsHudOverlay overlay;

	private final Map<VitalType, MeterState> meters = new EnumMap<>(VitalType.class);
	private final Map<VitalType, Reading> readings = new EnumMap<>(VitalType.class);

	/**
	 * Vitals already below their threshold, so the alert sound fires on the way
	 * down and then stays quiet until the vital has recovered.
	 */
	private final Set<VitalType> lowVitals = EnumSet.noneOf(VitalType.class);

	/**
	 * Prayers currently on. Rebuilt once a tick rather than per frame, since the
	 * overlay would otherwise walk the whole prayer list every time it draws.
	 */
	private List<Prayer> activePrayers = Collections.emptyList();

	/**
	 * The combat levels worth showing, rebuilt once a tick.
	 */
	private List<StatBoost> boosts = Collections.emptyList();

	/**
	 * Kills left on the current slayer task, or 0 when there is no task.
	 */
	@Getter
	private int slayerCount;

	@Getter
	private int poisonState;

	/**
	 * Whether any prayer is on, kept separately from the row above so the hide
	 * rules work even when the row itself is switched off.
	 */
	@Getter
	private boolean prayerActive;

	/**
	 * Vital the hovered item would restore, and by how much. Null when nothing
	 * useful is under the cursor.
	 */
	@Getter
	private VitalType previewType;

	@Getter
	private int previewAmount;

	private boolean holyWrench;

	/**
	 * What the equipped weapon's special attack costs, or 0 when it has none the
	 * table knows about.
	 */
	@Getter
	private int specialCost;

	/**
	 * Zero rather than {@link Long#MIN_VALUE}: subtracting the latter from the
	 * clock overflows, and the negative result read as "no time has passed", so
	 * anyone who had not fought yet counted as permanently in combat and the
	 * out-of-combat hide never fired.
	 */
	private long lastCombatMillis;
	private long lastDamageMillis;

	@Override
	protected void startUp()
	{
		for (VitalType type : VitalType.values())
		{
			meters.put(type, new MeterState());
		}

		clearRetiredSettings();
		overlayManager.add(overlay);

		clientThread.invoke(() ->
		{
			updateEquipment();
			refresh();
		});
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);

		meters.clear();
		readings.clear();
		lowVitals.clear();
		activePrayers = Collections.emptyList();
		boosts = Collections.emptyList();
		previewType = null;
		previewAmount = 0;
		holyWrench = false;
	}

	private void clearRetiredSettings()
	{
		for (String key : RETIRED_KEYS)
		{
			if (configManager.getConfiguration(VitalsHudConfig.GROUP, key) != null)
			{
				configManager.unsetConfiguration(VitalsHudConfig.GROUP, key);
				log.debug("Cleared retired setting {}", key);
			}
		}
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		refresh();
	}

	/**
	 * Keeps the pairs that share an axis on opposite sides.
	 *
	 * <p>Hitpoints and prayer hold the two flanks between them, special attack and
	 * run energy the two ends. Moving one onto its partner's side pushes that
	 * partner across rather than letting both pile onto one side, so the four can
	 * be rearranged without ever having to clear a side first.
	 */
	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (!VitalsHudConfig.GROUP.equals(event.getGroup()))
		{
			return;
		}

		switch (event.getKey())
		{
			case "hitpointsSide":
				if (config.hitpointsSide() == config.prayerSide())
				{
					set("prayerSide", config.hitpointsSide().opposite());
				}
				break;

			case "prayerSide":
				if (config.prayerSide() == config.hitpointsSide())
				{
					set("hitpointsSide", config.prayerSide().opposite());
				}
				break;

			case "specialSide":
				if (config.specialSide() == config.runSide())
				{
					set("runSide", config.specialSide().opposite());
				}
				break;

			case "runSide":
				if (config.runSide() == config.specialSide())
				{
					set("specialSide", config.runSide().opposite());
				}
				break;

			default:
				break;
		}
	}

	/**
	 * Writing the partner's side raises another change event, but by then the two
	 * differ, so the swap settles rather than bouncing back and forth.
	 */
	private void set(String key, Object value)
	{
		configManager.setConfiguration(VitalsHudConfig.GROUP, key, value);
		log.debug("Moved {} to {} to keep the pair apart", key, value);
	}

	/**
	 * The hovered item is read every client tick rather than every game tick.
	 * The menu is rebuilt as the cursor moves, so reading it on the game tick
	 * left the preview trailing the cursor by up to six hundred milliseconds.
	 */
	@Subscribe
	public void onClientTick(ClientTick event)
	{
		updatePreview();
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		GameState state = event.getGameState();

		if (state == GameState.LOGGED_IN || state == GameState.HOPPING || state == GameState.LOADING)
		{
			// Draining from wherever the segments were before a world change looks
			// like a phantom hit, so start them at the real value instead.
			for (MeterState meter : meters.values())
			{
				meter.reset();
			}

			lowVitals.clear();
		}
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		if (event.getContainerId() == InventoryID.WORN)
		{
			updateEquipment();
		}
	}

	@Subscribe
	public void onHitsplatApplied(HitsplatApplied event)
	{
		Player local = client.getLocalPlayer();
		if (local == null)
		{
			return;
		}

		Hitsplat hitsplat = event.getHitsplat();
		boolean onMe = event.getActor() == local;

		// Damage dealt counts as combat too - attacking something that has not hit
		// back yet should still keep the brackets bright.
		if (onMe || hitsplat.isMine())
		{
			lastCombatMillis = System.currentTimeMillis();
		}

		if (onMe && hitsplat.getAmount() > 0)
		{
			lastDamageMillis = System.currentTimeMillis();
		}
	}

	private void refresh()
	{
		readings.put(VitalType.HITPOINTS, skillReading(Skill.HITPOINTS));
		readings.put(VitalType.PRAYER, skillReading(Skill.PRAYER));
		readings.put(VitalType.RUN, new Reading(runEnergy(), 100, 100));
		readings.put(VitalType.SPECIAL, new Reading(
			client.getVarpValue(VarPlayerID.SA_ENERGY) / SPECIAL_SCALE, 100, 100));

		slayerCount = client.getVarpValue(VarPlayerID.SLAYER_COUNT);

		updateCombat();
		updatePoison();
		updatePrayers();
		updateBoosts();
		updateAlerts();
	}

	private Reading skillReading(Skill skill)
	{
		return new Reading(client.getBoostedSkillLevel(skill), client.getRealSkillLevel(skill),
			client.getRealSkillLevel(skill));
	}

	/**
	 * Run energy is published in hundredths of a percent, but has not always
	 * been; scaling only when the value is out of range works either way.
	 */
	private int runEnergy()
	{
		int energy = client.getEnergy();
		return energy > 100 ? energy / 100 : energy;
	}

	/**
	 * Engaging something counts as combat in its own right. Waiting for a hitsplat
	 * left the brackets dim through the opening moments of a fight, which is
	 * exactly when they are worth looking at.
	 */
	private void updateCombat()
	{
		Player local = client.getLocalPlayer();
		if (local == null)
		{
			return;
		}

		if (isFighting(local.getInteracting()) || isFighting(findAttacker(local)))
		{
			lastCombatMillis = System.currentTimeMillis();
		}
	}

	private Actor findAttacker(Player local)
	{
		Actor interacting = local.getInteracting();
		return interacting != null && interacting.getInteracting() == local ? interacting : null;
	}

	private static boolean isFighting(Actor actor)
	{
		if (!(actor instanceof NPC))
		{
			return false;
		}

		NPCComposition composition = ((NPC) actor).getTransformedComposition();
		if (composition == null)
		{
			return false;
		}

		if (composition.getCombatLevel() > 0)
		{
			return true;
		}

		String[] actions = composition.getActions();
		if (actions == null)
		{
			return false;
		}

		for (String action : actions)
		{
			if ("Attack".equals(action))
			{
				return true;
			}
		}

		return false;
	}

	private void updatePoison()
	{
		int poison = client.getVarpValue(VarPlayerID.POISON);

		if (poison >= VENOM_THRESHOLD)
		{
			poisonState = 2;
		}
		else if (poison > 0)
		{
			poisonState = 1;
		}
		else
		{
			poisonState = 0;
		}
	}

	/**
	 * Whether anything is active is tracked even when the row is switched off,
	 * because the out-of-combat hide uses it to decide what to keep on screen.
	 */
	private void updatePrayers()
	{
		boolean showRow = config.showPrayers();
		List<Prayer> active = showRow ? new ArrayList<>() : null;

		prayerActive = false;

		for (Prayer prayer : Prayer.values())
		{
			// Read through the varbit rather than isPrayerActive, which is deprecated.
			if (client.getVarbitValue(prayer.getVarbit()) != 1)
			{
				continue;
			}

			prayerActive = true;

			if (active == null)
			{
				break;
			}

			active.add(prayer);
		}

		activePrayers = active == null ? Collections.emptyList() : active;
	}

	/**
	 * Collects the potion effects that are running.
	 *
	 * <p>Each is a varbit the game counts down, so any non-zero value means the
	 * effect is up - there is no need to know what the number means. Poison
	 * immunity is the odd one out: it shows as a negative poison value rather
	 * than a timer of its own.
	 */
	/**
	 * Collects the combat levels worth showing.
	 *
	 * <p>Reads the levels themselves rather than tracking what changed them, so a
	 * potion, an imbued heart and a rock cake all register the same way and
	 * nothing has to know which is which.
	 */
	private void updateBoosts()
	{
		if (!config.showBoosts())
		{
			boosts = Collections.emptyList();
			return;
		}

		List<StatBoost> current = new ArrayList<>(BoostedSkill.values().length);

		for (BoostedSkill skill : BoostedSkill.values())
		{
			int boosted = client.getBoostedSkillLevel(skill.skill());
			int real = client.getRealSkillLevel(skill.skill());

			if (boosted != real || config.showUnboosted())
			{
				current.add(new StatBoost(skill, boosted, real));
			}
		}

		boosts = current;
	}

	/**
	 * A combat skill's current level against what it should be.
	 */
	static final class StatBoost
	{
		final BoostedSkill skill;
		final int boosted;
		final int real;

		StatBoost(BoostedSkill skill, int boosted, int real)
		{
			this.skill = skill;
			this.boosted = boosted;
			this.real = real;
		}
	}


	/**
	 * Sounds once as a vital crosses its threshold downwards. Crossing back up
	 * rearms it, so a stat hovering on the line does not chatter.
	 */
	private void updateAlerts()
	{
		for (VitalType type : VitalType.values())
		{
			Reading reading = readings.get(type);
			if (reading == null)
			{
				continue;
			}

			boolean low = reading.fraction() * 100f < threshold(type);

			if (low && lowVitals.add(type) && config.alertSound() && isShown(type))
			{
				client.playSoundEffect(SoundEffectID.UI_BOOP);
			}
			else if (!low)
			{
				lowVitals.remove(type);
			}
		}
	}

	private boolean isShown(VitalType type)
	{
		switch (type)
		{
			case RUN:
				return config.runEnabled();
			case SPECIAL:
				return config.specialEnabled();
			default:
				return true;
		}
	}

	private int threshold(VitalType type)
	{
		switch (type)
		{
			case HITPOINTS:
				return config.hitpointsThreshold();
			case PRAYER:
				return config.prayerThreshold();
			case RUN:
				return config.runThreshold();
			default:
				return config.specialThreshold();
		}
	}

	/**
	 * Reads the two things worn equipment tells us: whether a holy wrench is on,
	 * and what the weapon's special attack costs.
	 */
	private void updateEquipment()
	{
		holyWrench = false;
		specialCost = 0;

		ItemContainer equipment = client.getItemContainer(InventoryID.WORN);
		if (equipment == null)
		{
			return;
		}

		Item weapon = equipment.getItem(EquipmentInventorySlot.WEAPON.getSlotIdx());
		if (weapon != null && weapon.getId() > 0)
		{
			specialCost = SpecialAttacks.cost(
				itemManager.getItemComposition(weapon.getId()).getName());
		}

		for (Item item : equipment.getItems())
		{
			if (item.getId() <= 0)
			{
				continue;
			}

			String name = itemManager.getItemComposition(item.getId()).getName().toLowerCase();

			for (String candidate : HOLY_WRENCH_ITEMS)
			{
				if (name.contains(candidate))
				{
					holyWrench = true;
					return;
				}
			}
		}
	}

	/**
	 * Reads what is under the cursor from the menu the client has already built,
	 * so nothing has to be scanned or guessed about the inventory.
	 */
	private void updatePreview()
	{
		previewType = null;
		previewAmount = 0;

		if (!config.healPreview())
		{
			return;
		}

		MenuEntry[] entries = client.getMenu().getMenuEntries();
		if (entries.length == 0)
		{
			return;
		}

		// The last entry is the one a left click would take.
		MenuEntry top = entries[entries.length - 1];
		int itemId = top.getItemId();
		if (itemId <= 0 || !isConsumeOption(top.getOption()))
		{
			return;
		}

		ItemComposition composition = itemManager.getItemComposition(itemId);
		RestoreValues.Restore restore = RestoreValues.forItem(composition.getName());
		if (restore == null)
		{
			return;
		}

		Reading reading = readings.get(restore.type);
		if (reading == null)
		{
			return;
		}

		previewType = restore.type;
		previewAmount = restore.amount(reading.max, holyWrench);

		// Anything that cannot overheal is capped, so the preview never promises
		// more than the segment can actually gain.
		if (!restore.overheals)
		{
			previewAmount = Math.min(previewAmount, Math.max(0, reading.max - reading.current));
		}
	}

	private static boolean isConsumeOption(String option)
	{
		if (option == null)
		{
			return false;
		}

		String lower = option.toLowerCase();
		return lower.equals("eat") || lower.equals("drink") || lower.equals("guzzle");
	}

	// ------------------------------------------------------------ Overlay reads

	Reading reading(VitalType type)
	{
		return readings.get(type);
	}

	MeterState meterState(VitalType type)
	{
		return meters.get(type);
	}

	List<StatBoost> getBoosts()
	{
		return boosts;
	}

	List<Prayer> getActivePrayers()
	{
		return activePrayers;
	}

	/**
	 * Whether you count as in combat, which drives the opacity. Kept separate
	 * from the hide delay so that changing when the brackets disappear does not
	 * also change when they brighten.
	 */
	boolean inCombat()
	{
		return System.currentTimeMillis() - lastCombatMillis <= config.combatTimeout() * 1000L;
	}

	boolean pastHideDelay()
	{
		return System.currentTimeMillis() - lastCombatMillis > config.hideDelay() * 1000L;
	}

	/**
	 * Strength of the damage flash, 1 the moment a hit lands and fading to 0.
	 */
	float hitFlash()
	{
		return config.hitFlash() ? damageFade() : 0f;
	}

	/**
	 * How recently a hit landed, 1 the moment it does and fading to 0.
	 *
	 * <p>Kept separate from the flash so that anything else keying off a hit is
	 * not switched off by the bracket's own flash setting.
	 */
	float damageFade()
	{
		long age = System.currentTimeMillis() - lastDamageMillis;
		if (age < 0 || age > FLASH_MILLIS)
		{
			return 0f;
		}

		return 1f - age / (float) FLASH_MILLIS;
	}

	/**
	 * A vital's current value alongside both its maximum and its real maximum.
	 * The two differ only while overhealed.
	 */
	static final class Reading
	{
		final int current;
		final int max;
		final int realMax;

		Reading(int current, int max, int realMax)
		{
			this.current = current;
			this.max = max;
			this.realMax = realMax;
		}

		/**
		 * The value the segment is scaled against, which grows to fit an overheal.
		 */
		int scale()
		{
			return Math.max(1, Math.max(current, realMax));
		}

		float fraction()
		{
			return current / (float) scale();
		}

		boolean isOverhealed()
		{
			return current > realMax;
		}
	}

	@Provides
	VitalsHudConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(VitalsHudConfig.class);
	}
}
