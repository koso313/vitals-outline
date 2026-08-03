package com.vitalshud;

import com.google.inject.Provides;
import java.awt.image.BufferedImage;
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
	 * Seconds in one game tick.
	 */
	private static final float TICK_SECONDS = 0.6f;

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
		"showBuffTimers"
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
	 * What each buff's countdown unit has been measured to be worth.
	 */
	private final Map<Buff, BuffTiming> buffTimings = new EnumMap<>(Buff.class);

	/**
	 * Poison immunity is not one of the {@link Buff} entries, having no varbit of
	 * its own, so its countdown is timed separately.
	 */
	private final BuffTiming immunityTiming = new BuffTiming(1);

	/**
	 * Prayers currently on. Rebuilt once a tick rather than per frame, since the
	 * overlay would otherwise walk the whole prayer list every time it draws.
	 */
	private List<Prayer> activePrayers = Collections.emptyList();

	/**
	 * Icons for the potion effects currently running, in the order they should be
	 * shown. Built once a tick alongside the prayers.
	 */
	private List<ActiveBuff> activeBuffs = Collections.emptyList();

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
		activeBuffs = Collections.emptyList();
		buffTimings.clear();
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

		updateCombat();
		updatePoison();
		updatePrayers();
		updateBuffs();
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
	private void updateBuffs()
	{
		if (!config.showBuffs())
		{
			activeBuffs = Collections.emptyList();
			return;
		}

		Set<Buff> up = EnumSet.noneOf(Buff.class);

		for (Buff buff : Buff.values())
		{
			if (client.getVarbitValue(buff.activeVarbit()) > 0)
			{
				up.add(buff);
			}
		}

		// Some combined potions set their components' timers without setting one of
		// their own, so a full set of components is taken as the combination.
		for (Buff buff : Buff.values())
		{
			Set<Buff> parts = buff.components();
			if (!parts.isEmpty() && up.containsAll(parts))
			{
				up.add(buff);
			}
		}

		// Once the combination is known, its parts would only say the same thing.
		Set<Buff> hidden = EnumSet.noneOf(Buff.class);
		for (Buff buff : up)
		{
			hidden.addAll(buff.supersedes());
		}

		up.removeAll(hidden);

		List<ActiveBuff> active = new ArrayList<>(up.size() + 1);

		for (Buff buff : Buff.values())
		{
			if (up.contains(buff))
			{
				int level = buff.skill() == null ? -1 : client.getBoostedSkillLevel(buff.skill());
				active.add(new ActiveBuff(itemManager.getImage(buff.icon()),
					remainingSeconds(buff), level));
			}
		}

		// Immunity is a negative poison value rather than a countdown of its own,
		// so its remaining time is timed the same way a buff's is.
		int poison = client.getVarpValue(VarPlayerID.POISON);
		if (poison < 0)
		{
			active.add(new ActiveBuff(itemManager.getImage(Buff.immunityIcon()),
				timeRemaining(immunityTiming, -poison), -1));
		}

		activeBuffs = active;
	}

	/**
	 * How long a buff has left, in seconds, or -1 when it cannot be worked out.
	 *
	 * <p>The countdown varbits do not share a unit - some fall once a tick, others
	 * once every ten or thirty - and nothing publishes which. Rather than keep a
	 * table of guesses, each one is timed: when the number drops, the ticks it
	 * took to drop tell us what a unit is worth, and every later reading uses
	 * that. A seeded guess covers the moments before the first drop.
	 */
	private int remainingSeconds(Buff buff)
	{
		BuffTiming timing = buffTimings.computeIfAbsent(buff,
			key -> new BuffTiming(key.seedTicksPerUnit()));

		return timeRemaining(timing, client.getVarbitValue(buff.durationVarbit()));
	}

	private int timeRemaining(BuffTiming timing, int value)
	{
		if (value <= 0)
		{
			return -1;
		}

		int tick = client.getTickCount();

		if (timing.lastValue > value && timing.lastChangeTick != Integer.MIN_VALUE)
		{
			int elapsed = tick - timing.lastChangeTick;
			int dropped = timing.lastValue - value;

			if (elapsed > 0 && dropped > 0)
			{
				timing.ticksPerUnit = Math.max(1, Math.min(120, elapsed / dropped));
			}
		}

		if (timing.lastValue != value)
		{
			timing.lastValue = value;
			timing.lastChangeTick = tick;
		}

		return Math.round(value * timing.ticksPerUnit * TICK_SECONDS);
	}

	/**
	 * What one unit of a buff's countdown has been observed to be worth.
	 */
	private static final class BuffTiming
	{
		private int ticksPerUnit;
		private int lastValue = -1;
		private int lastChangeTick = Integer.MIN_VALUE;

		BuffTiming(int seed)
		{
			this.ticksPerUnit = seed;
		}
	}

	/**
	 * A buff to draw: its icon, and how long it has left.
	 */
	static final class ActiveBuff
	{
		final BufferedImage icon;
		final int seconds;

		/**
		 * Boosted level of the skill this effect raises, or -1 when it raises none.
		 */
		final int level;

		ActiveBuff(BufferedImage icon, int seconds, int level)
		{
			this.icon = icon;
			this.seconds = seconds;
			this.level = level;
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

	List<ActiveBuff> getActiveBuffs()
	{
		return activeBuffs;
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
		if (!config.hitFlash())
		{
			return 0f;
		}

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
