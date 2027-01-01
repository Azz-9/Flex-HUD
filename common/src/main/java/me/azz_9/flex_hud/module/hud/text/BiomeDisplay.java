package me.azz_9.flex_hud.module.hud.text;

import static java.util.Map.entry;
import static me.azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.START;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;

import org.jspecify.annotations.Nullable;

import java.util.Map;

import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.HudText;
import me.azz_9.flex_hud.module.hud.TextHudModule;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.property.Display;
import me.azz_9.flex_lib.config.ConfigEntry;

/** The biome where the player is, in its own color. */
public final class BiomeDisplay extends TextHudModule {

	/** For the biomes of the mods and of the data packs. */
	private static final int DEFAULT_BIOME_COLOR = 0xffffffff;
	private static final Map<ResourceKey<Biome>, Integer> BIOME_COLORS = getBiomeColors();

	private final ConfigEntry<Boolean> biomeSpecificColor = config().boolEntry("biomeSpecificColor", true);

	private final HudText prefix = new HudText();
	private final HudText name = new HudText();

	public BiomeDisplay() {
		super("biome_display", HudPlacement.at(2, 45, START, START));
		box().content().declaredStyle().set(StyleProperties.DISPLAY, Display.FLEX);
		box().content().addAll(prefix, name);
	}

	private static @Nullable ResourceKey<Biome> biome(HudContext context) {
		if (context.preview()) return Biomes.PLAINS;
		if (MINECRAFT.level == null || MINECRAFT.player == null) return null;
		return MINECRAFT.level.getBiome(MINECRAFT.player.getOnPos()).unwrapKey().orElse(null);
	}

	@Override
	protected void updateContent(HudContext context) {
		ResourceKey<Biome> biome = biome(context);
		prefix.setText(biome == null ? "" : "Biome: ");
		name.setText(biome == null ? "" : biome.identifier().getPath());
		setColor(name, biome != null && biomeSpecificColor.value()
				? BIOME_COLORS.getOrDefault(biome, DEFAULT_BIOME_COLOR)
				: textColor(context));
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		super.addOptions(options);
		options.add(BooleanOption.builder(biomeSpecificColor).label(label("biome_specific_color")));
	}

	private static Map<ResourceKey<Biome>, Integer> getBiomeColors() {
		return Map.<ResourceKey<Biome>, Integer>ofEntries(
				entry(Biomes.THE_VOID, 0xffffffff),
				entry(Biomes.PLAINS, 0xff5e9d34),
				entry(Biomes.SUNFLOWER_PLAINS, 0xfffcd500),
				entry(Biomes.SNOWY_PLAINS, 0xff9dbcf0),
				entry(Biomes.ICE_SPIKES, 0xff9dbcf0),
				entry(Biomes.DESERT, 0xffe5d9af),
				entry(Biomes.SWAMP, 0xff436024),
				entry(Biomes.MANGROVE_SWAMP, 0xff436024),
				entry(Biomes.FOREST, 0xff4d8a25),
				entry(Biomes.FLOWER_FOREST, 0xfffc7dea),
				entry(Biomes.BIRCH_FOREST, 0xffcccccc),
				entry(Biomes.DARK_FOREST, 0xff366821),
				entry(Biomes.OLD_GROWTH_BIRCH_FOREST, 0xffcccccc),
				entry(Biomes.OLD_GROWTH_PINE_TAIGA, 0xff4d6a4c),
				entry(Biomes.OLD_GROWTH_SPRUCE_TAIGA, 0xff4d6a4c),
				entry(Biomes.TAIGA, 0xff4d6a4c),
				entry(Biomes.SNOWY_TAIGA, 0xff9dbcf0),
				entry(Biomes.SAVANNA, 0xff807b39),
				entry(Biomes.SAVANNA_PLATEAU, 0xff807b39),
				entry(Biomes.WINDSWEPT_HILLS, 0xff4d8a25),
				entry(Biomes.WINDSWEPT_GRAVELLY_HILLS, 0xffff4d8a),
				entry(Biomes.WINDSWEPT_FOREST, 0xff4d8a25),
				entry(Biomes.WINDSWEPT_SAVANNA, 0xff807b39),
				entry(Biomes.JUNGLE, 0xff1c6e06),
				entry(Biomes.SPARSE_JUNGLE, 0xff1c6e06),
				entry(Biomes.BAMBOO_JUNGLE, 0xff678c39),
				entry(Biomes.BADLANDS, 0xffb15b25),
				entry(Biomes.ERODED_BADLANDS, 0xffb15b25),
				entry(Biomes.WOODED_BADLANDS, 0xffb15b25),
				entry(Biomes.MEADOW, 0xff8d8d8d),
				entry(Biomes.CHERRY_GROVE, 0xffbf789b),
				entry(Biomes.GROVE, 0xff4d8a25),
				entry(Biomes.SNOWY_SLOPES, 0xff9dbcf0),
				entry(Biomes.FROZEN_PEAKS, 0xff8d8d8d),
				entry(Biomes.JAGGED_PEAKS, 0xff8d8d8d),
				entry(Biomes.STONY_PEAKS, 0xff8d8d8d),
				entry(Biomes.RIVER, 0xff005eec),
				entry(Biomes.FROZEN_RIVER, 0xff9dbcf0),
				entry(Biomes.BEACH, 0xffe5d9af),
				entry(Biomes.SNOWY_BEACH, 0xff9dbcf0),
				entry(Biomes.STONY_SHORE, 0xff8d8d8d),
				entry(Biomes.WARM_OCEAN, 0xff00fccf),
				entry(Biomes.LUKEWARM_OCEAN, 0xff00fccf),
				entry(Biomes.DEEP_LUKEWARM_OCEAN, 0xff00fccf),
				entry(Biomes.OCEAN, 0xff005eec),
				entry(Biomes.DEEP_OCEAN, 0xff005eec),
				entry(Biomes.COLD_OCEAN, 0xff9dbcf0),
				entry(Biomes.DEEP_COLD_OCEAN, 0xff9dbcf0),
				entry(Biomes.FROZEN_OCEAN, 0xff9dbcf0),
				entry(Biomes.DEEP_FROZEN_OCEAN, 0xff9dbcf0),
				entry(Biomes.MUSHROOM_FIELDS, 0xff746f82),
				entry(Biomes.DRIPSTONE_CAVES, 0xff816759),
				entry(Biomes.LUSH_CAVES, 0xff576b2c),
				entry(Biomes.DEEP_DARK, 0xff0d1f25),
				entry(Biomes.NETHER_WASTES, 0xff880f0f),
				entry(Biomes.WARPED_FOREST, 0xff0f8976),
				entry(Biomes.CRIMSON_FOREST, 0xff880f0f),
				entry(Biomes.SOUL_SAND_VALLEY, 0xff62493b),
				entry(Biomes.BASALT_DELTAS, 0xff55576a),
				entry(Biomes.THE_END, 0xff6d00a3),
				entry(Biomes.END_HIGHLANDS, 0xff6d00a3),
				entry(Biomes.END_MIDLANDS, 0xff6d00a3),
				entry(Biomes.SMALL_END_ISLANDS, 0xff6d00a3),
				entry(Biomes.END_BARRENS, 0xff6d00a3),
				entry(Biomes.PALE_GARDEN, 0xff979f96),
				entry(Biomes.SULFUR_CAVES, 0xffbdaf66),
				entry(Biomes.DAPPLED_FOREST, 0xffe68e30),
				entry(Biomes.ICE_CAVES, 0xff9dbcf0)
		);
	}
}
