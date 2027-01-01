package me.azz_9.flex_hud.module.hud;

import net.minecraft.locale.Language;

import java.util.List;

import me.azz_9.flex_hud.client.config.FlexHudConfig;
import me.azz_9.flex_hud.client.tickables.ChromaColorTickable;
import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.client.config.options.ColorOption;
import me.azz_9.flex_lib.config.ConfigEntry;

/** A module made of texts: the player chooses their color, their shadow and what is behind them. */
public abstract class TextHudModule extends BackgroundHudModule {

	private static final int DEFAULT_COLOR = 0xffffffff;

	private final ConfigEntry<Boolean> shadow = config().boolEntry("shadow", true);
	private final ConfigEntry<Boolean> chroma = config().boolEntry("chroma_color", false);
	private final ConfigEntry<Integer> color;

	protected TextHudModule(String id, HudPlacement defaultPlacement) {
		this(id, defaultPlacement, false);
	}

	protected TextHudModule(String id, HudPlacement defaultPlacement, boolean enabledByDefault) {
		this(id, List.of(defaultPlacement), enabledByDefault, DEFAULT_COLOR, false);
	}

	protected TextHudModule(String id, HudPlacement defaultPlacement, int defaultColor, boolean backgroundByDefault) {
		this(id, List.of(defaultPlacement), false, defaultColor, backgroundByDefault);
	}

	/** A module with one box for each placement. */
	protected TextHudModule(String id, List<HudPlacement> defaultPlacements) {
		this(id, defaultPlacements, false, DEFAULT_COLOR, false);
	}

	private TextHudModule(String id, List<HudPlacement> defaultPlacements, boolean enabledByDefault, int defaultColor, boolean backgroundByDefault) {
		super(id, defaultPlacements, enabledByDefault, backgroundByDefault);
		color = FlexHudConfig.colorEntry(config(), "color", defaultColor);
	}

	/**
	 * The text of {@code key} in the language of the player, without arguments. To call at each frame: unlike a component,
	 * that is parsed each time, it is only looked for.
	 */
	protected static String translate(String key) {
		return Language.getInstance().getOrDefault(key);
	}

	/** The color of this frame: the one the player chose, unless the module has another one to show. */
	protected int textColor(HudContext context) {
		return chroma.value() ? ChromaColorTickable.getColor() : color.value();
	}

	protected final boolean hasShadow() {
		return shadow.value();
	}

	/** The opacity of this frame, background included. */
	protected float opacity(HudContext context) {
		return 1;
	}

	/** Gives a text another color than that of the module. */
	protected final void setColor(HudText text, int argb) {
		text.setColor(argb, shadow.value());
	}

	/** The texts take the color and the shadow of the box. */
	@Override
	protected void applyLook(HudBox box, HudContext context) {
		super.applyLook(box, context);
		HudText.applyColor(box.content().declaredStyle(), textColor(context), shadow.value());
		box.setOpacity(opacity(context));
	}

	protected void addTextOptions(ModuleOptions options) {
		options.add(BooleanOption.builder(shadow).label("flex_hud.global.config.text_shadow"));
		BooleanOption chromaOption = options.add(BooleanOption.builder(chroma).label("flex_hud.global.config.chroma_text_color"));
		options.add(ColorOption.builder(color).label("flex_hud.global.config.text_color").dependsOn(chromaOption, false));
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		addTextOptions(options);
		super.addOptions(options);
	}
}
