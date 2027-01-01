package me.azz_9.flex_hud.client.modules;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import me.azz_9.flex_hud.client.config.Configurable;
import me.azz_9.flex_hud.client.config.FlexHudConfig;
import me.azz_9.flex_hud.client.modules.customModules.CustomModule;
import me.azz_9.flex_hud.client.modules.hud.HudElement;
import me.azz_9.flex_hud.client.modules.hud.MovableHud;
import me.azz_9.flex_hud.module.hud.item.ArmorStatus;
import me.azz_9.flex_hud.module.hud.item.HeldItem;
import me.azz_9.flex_hud.module.hud.item.InventoryDisplay;
import me.azz_9.flex_hud.module.hud.item.PotionEffect;
import me.azz_9.flex_hud.module.hud.item.ResourcePack;
import me.azz_9.flex_hud.module.hud.item.WeatherDisplay;
import me.azz_9.flex_hud.module.hud.strip.Compass;
import me.azz_9.flex_hud.module.hud.strip.PitchDisplay;
import me.azz_9.flex_hud.module.hud.text.BiomeDisplay;
import me.azz_9.flex_hud.module.hud.text.Clock;
import me.azz_9.flex_hud.module.hud.text.Coordinates;
import me.azz_9.flex_hud.module.hud.text.Cps;
import me.azz_9.flex_hud.module.hud.text.CpuUsage;
import me.azz_9.flex_hud.module.hud.text.DayCounter;
import me.azz_9.flex_hud.module.hud.text.Distance;
import me.azz_9.flex_hud.module.hud.text.EntityCount;
import me.azz_9.flex_hud.module.hud.text.Fps;
import me.azz_9.flex_hud.module.hud.text.FullInventoryIndicator;
import me.azz_9.flex_hud.module.hud.text.GpuUsage;
import me.azz_9.flex_hud.module.hud.text.InGameTime;
import me.azz_9.flex_hud.module.hud.text.KeyStrokes;
import me.azz_9.flex_hud.module.hud.text.LightLevel;
import me.azz_9.flex_hud.module.hud.text.MemoryUsage;
import me.azz_9.flex_hud.module.hud.text.NetherCoordinates;
import me.azz_9.flex_hud.module.hud.text.Ping;
import me.azz_9.flex_hud.module.hud.text.Playtime;
import me.azz_9.flex_hud.module.hud.text.Reach;
import me.azz_9.flex_hud.module.hud.text.ServerAddress;
import me.azz_9.flex_hud.module.hud.text.SignReader;
import me.azz_9.flex_hud.module.hud.text.Speedometer;
import me.azz_9.flex_hud.module.hud.text.ToggleSneak;
import me.azz_9.flex_hud.module.hud.text.ToggleSprint;
import me.azz_9.flex_hud.module.hud.text.Tps;
import me.azz_9.flex_hud.module.other.DurabilityPing;
import me.azz_9.flex_hud.module.other.TimeChanger;
import me.azz_9.flex_hud.module.other.TntCountdown;
import me.azz_9.flex_hud.module.other.WeatherChanger;
import me.azz_9.flex_hud.module.vanilla.BossBar;
import me.azz_9.flex_hud.module.vanilla.Crosshair;
import me.azz_9.flex_hud.module.vanilla.Hotbar;
import me.azz_9.flex_hud.module.vanilla.Scoreboard;
import me.azz_9.flex_hud.module.vanilla.Titles;
import me.azz_9.flex_lib.config.ConfigEntry;
import me.azz_9.flex_lib.config.ConfigGroup;

public class Modules {
	private static final ConfigGroup GLOBAL = FlexHudConfig.FILE.group("global");

	/** Whether the whole mod is on. */
	public final ConfigEntry<Boolean> isEnabled = GLOBAL.boolEntry("enabled", true);
	/** In the list of the modules. */
	public final ConfigEntry<Integer> numberOfColumns = GLOBAL.intEntry("numberOfColumns", 2);

	//hud
	public ArmorStatus armorStatus = new ArmorStatus();
	public Cps cps = new Cps();
	public Clock clock = new Clock();
	public Fps fps = new Fps();
	public Coordinates coordinates = new Coordinates();
	public BiomeDisplay biomeDisplay = new BiomeDisplay();
	public NetherCoordinates netherCoordinates = new NetherCoordinates();
	public Compass compass = new Compass();
	public PitchDisplay pitchDisplay = new PitchDisplay();
	public DayCounter dayCounter = new DayCounter();
	public Ping ping = new Ping();
	public ServerAddress serverAddress = new ServerAddress();
	public MemoryUsage memoryUsage = new MemoryUsage();
	public CpuUsage cpuUsage = new CpuUsage();
	public GpuUsage gpuUsage = new GpuUsage();
	public Speedometer speedometer = new Speedometer();
	public Reach reach = new Reach();
	public Playtime playtime = new Playtime();
	public ResourcePack resourcePack = new ResourcePack();
	public PotionEffect potionEffect = new PotionEffect();
	public Crosshair crosshair = new Crosshair();
	public BossBar bossBar = new BossBar();
	public WeatherDisplay weatherDisplay = new WeatherDisplay();
	public KeyStrokes keyStrokes = new KeyStrokes();
	public SignReader signReader = new SignReader();
	public FullInventoryIndicator fullInventoryIndicator = new FullInventoryIndicator();
	public LightLevel lightLevel = new LightLevel();
	public InGameTime inGameTime = new InGameTime();
	public Distance distance = new Distance();
	public HeldItem heldItem = new HeldItem();
	public EntityCount entityCount = new EntityCount();
	public ToggleSprint toggleSprint = new ToggleSprint();
	public ToggleSneak toggleSneak = new ToggleSneak();
	public Scoreboard scoreboard = new Scoreboard();
	public InventoryDisplay inventoryDisplay = new InventoryDisplay();
	public Titles titles = new Titles();
	public Tps tps = new Tps();
	public Hotbar hotbar = new Hotbar();
	//others
	public WeatherChanger weatherChanger = new WeatherChanger();
	public TimeChanger timeChanger = new TimeChanger();
	public DurabilityPing durabilityPing = new DurabilityPing();
	public TntCountdown tntCountdown = new TntCountdown();

	static @Nullable Modules INSTANCE;

	private List<HudElement> hudElements;
	private List<MovableHud> movableModules;
	private List<Configurable> configurables;
	private List<TickableModule> tickableModules;
	private List<CustomModule> customModules;

	@SuppressWarnings("NullAway.Init") // the lists are filled by init()
	public Modules() {
	}

	private void init() {
		hudElements = new ArrayList<>();
		movableModules = new ArrayList<>();
		tickableModules = new ArrayList<>();
		customModules = new ArrayList<>();

		configurables = new ArrayList<>(List.of(
			getInstance().armorStatus,
			getInstance().cps,
			getInstance().clock,
			getInstance().fps,
			getInstance().coordinates,
			getInstance().biomeDisplay,
			getInstance().netherCoordinates,
			getInstance().compass,
			getInstance().pitchDisplay,
			getInstance().dayCounter,
			getInstance().ping,
			getInstance().serverAddress,
			getInstance().memoryUsage,
			getInstance().cpuUsage,
			getInstance().gpuUsage,
			getInstance().speedometer,
			getInstance().reach,
			getInstance().playtime,
			getInstance().resourcePack,
			getInstance().potionEffect,
			getInstance().weatherDisplay,
			getInstance().keyStrokes,
			getInstance().bossBar,
			getInstance().signReader,
			getInstance().fullInventoryIndicator,
			getInstance().lightLevel,
			getInstance().inGameTime,
			getInstance().distance,
			getInstance().heldItem,
			getInstance().entityCount,
			getInstance().toggleSprint,
			getInstance().toggleSneak,
			getInstance().scoreboard,
			getInstance().inventoryDisplay,
			getInstance().titles,
			getInstance().tps,
			getInstance().hotbar,
			getInstance().weatherChanger,
			getInstance().timeChanger,
			getInstance().crosshair,
			getInstance().durabilityPing,
			getInstance().tntCountdown
		));

		for (Configurable module : configurables) {
			if (module instanceof HudElement hudElement) hudElements.add(hudElement);
			if (module instanceof MovableHud movableModule) movableModules.add(movableModule);
			if (module instanceof TickableModule tickableModule) tickableModules.add(tickableModule);
		}
	}

	public static void addCustomModule(CustomModule module) {
		getInstance().customModules.add(module);
		getInstance().hudElements.add(module);
		getInstance().movableModules.add(module);
		getInstance().configurables.add(module);
	}

	public static void removeCustomModule(CustomModule module) {
		getInstance().customModules.remove(module);
		getInstance().hudElements.remove(module);
		getInstance().movableModules.remove(module);
		getInstance().configurables.remove(module);
	}

	public static void recompileCustomModules() {
		if (INSTANCE == null || INSTANCE.customModules == null) {
			return;
		}

		for (CustomModule module : INSTANCE.customModules) {
			module.recompile();
		}
	}

	public static Modules getInstance() {
		return getInstance(true);
	}

	public static Modules getInstance(boolean loadConfig) {
		Modules instance = INSTANCE;
		if (instance == null) {
			instance = new Modules();
			// before the config, that asks for it
			INSTANCE = instance;
			if (loadConfig) {
				FlexHudConfig.load();
			}
			instance.init();
		}
		return instance;
	}

	public static List<HudElement> getHudElements() {
		return getInstance().hudElements;
	}

	public static List<MovableHud> getMovableModules() {
		return getInstance().movableModules;
	}

	public static List<Configurable> getConfigurableModules() {
		return getInstance().configurables;
	}

	public static List<TickableModule> getTickables() {
		return getInstance().tickableModules;
	}

	public static List<CustomModule> getCustomModules() {
		return getInstance().customModules;
	}
}
