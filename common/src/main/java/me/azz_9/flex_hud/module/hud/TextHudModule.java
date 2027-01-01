package me.azz_9.flex_hud.module.hud;

import net.minecraft.locale.Language;
import net.minecraft.util.ARGB;

import me.azz_9.flex_hud.client.config.FlexHudConfig;
import me.azz_9.flex_hud.client.tickables.ChromaColorTickable;
import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_lib.client.FlexColors;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.client.config.options.ColorOption;
import me.azz_9.flex_lib.config.ConfigEntry;

/** A module made of texts: the player chooses their color, their shadow and what is behind them. */
public abstract class TextHudModule extends HudModule {

	private static final float BACKGROUND_ALPHA = 0.5f;

	private final ConfigEntry<Boolean> shadow = config().boolEntry("shadow", true);
	private final ConfigEntry<Boolean> chroma = config().boolEntry("chroma_color", false);
	private final ConfigEntry<Integer> color = FlexHudConfig.colorEntry(config(), "color", 0xffffffff);
	private final ConfigEntry<Boolean> drawBackground = config().boolEntry("drawBackground", false);
	private final ConfigEntry<Integer> backgroundColor = FlexHudConfig.colorEntry(config(), "backgroundColor", 0xff313131);

	protected TextHudModule(String id, HudPlacement defaultPlacement) {
		this(id, defaultPlacement, false);
	}

	protected TextHudModule(String id, HudPlacement defaultPlacement, boolean enabledByDefault) {
		super(id, defaultPlacement, enabledByDefault);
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

	/** The opacity of this frame, background included. */
	protected float opacity(HudContext context) {
		return 1;
	}

	/** Gives a text another color than that of the module. */
	protected final void setColor(HudText text, int argb) {
		text.setColor(argb, shadow.value());
	}

	/** Puts the current values in the box. The texts take the color and the shadow of the box. */
	protected abstract void updateContent(HudContext context);

	@Override
	protected final void update(HudContext context) {
		HudText.applyColor(box().content().declaredStyle(), textColor(context), shadow.value());
		box().setBackground(drawBackground.value() ? ARGB.color(BACKGROUND_ALPHA, backgroundColor.value()) : FlexColors.TRANSPARENT);
		box().setOpacity(opacity(context));

		updateContent(context);
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		options.add(BooleanOption.builder(shadow).label("flex_hud.global.config.text_shadow"));
		BooleanOption chromaOption = options.add(BooleanOption.builder(chroma).label("flex_hud.global.config.chroma_text_color"));
		options.add(ColorOption.builder(color).label("flex_hud.global.config.text_color").dependsOn(chromaOption, false));
		BooleanOption backgroundOption = options.add(BooleanOption.builder(drawBackground).label("flex_hud.global.config.show_background"));
		options.add(ColorOption.builder(backgroundColor).label("flex_hud.global.config.background_color").dependsOn(backgroundOption));
		super.addOptions(options);
	}
}
