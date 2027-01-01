package me.azz_9.flex_hud.module.hud;

import me.azz_9.flex_hud.client.config.FlexHudConfig;
import me.azz_9.flex_hud.client.tickables.ChromaColorTickable;
import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.client.config.options.ColorOption;
import me.azz_9.flex_lib.config.ConfigEntry;
import me.azz_9.flex_lib.config.ConfigGroup;

/** The color and the shadow that the player chose for the texts of a module. */
public final class TextLook {

	static final int DEFAULT_COLOR = 0xffffffff;

	private final ConfigEntry<Boolean> shadow;
	private final ConfigEntry<Boolean> chroma;
	private final ConfigEntry<Integer> color;

	public TextLook(ConfigGroup config) {
		this(config, "chroma_color", DEFAULT_COLOR);
	}

	/** @param chromaKey where the config says whether the color changes with time: it is not the same in all the modules */
	public TextLook(ConfigGroup config, String chromaKey, int defaultColor) {
		shadow = config.boolEntry("shadow", true);
		chroma = config.boolEntry(chromaKey, false);
		color = FlexHudConfig.colorEntry(config, "color", defaultColor);
	}

	public boolean hasShadow() {
		return shadow.value();
	}

	/** The one of this frame. */
	public int color() {
		return chroma.value() ? ChromaColorTickable.getColor() : color.value();
	}

	/** @param requirements what must be on for the texts to be shown, besides the module */
	public void addOptions(ModuleOptions options, BooleanOption... requirements) {
		addShadowOption(options, requirements);

		BooleanOption.Builder chromaBuilder = BooleanOption.builder(chroma).label("flex_hud.global.config.chroma_text_color");
		for (BooleanOption requirement : requirements) chromaBuilder.dependsOn(requirement);
		BooleanOption chromaOption = options.add(chromaBuilder);

		ColorOption.Builder colorBuilder = ColorOption.builder(color).label("flex_hud.global.config.text_color").dependsOn(chromaOption, false);
		for (BooleanOption requirement : requirements) colorBuilder.dependsOn(requirement);
		options.add(colorBuilder);
	}

	public void addShadowOption(ModuleOptions options, BooleanOption... requirements) {
		BooleanOption.Builder builder = BooleanOption.builder(shadow).label("flex_hud.global.config.text_shadow");
		for (BooleanOption requirement : requirements) builder.dependsOn(requirement);
		options.add(builder);
	}
}
