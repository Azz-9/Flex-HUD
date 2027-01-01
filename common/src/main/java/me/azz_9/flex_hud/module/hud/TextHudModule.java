package me.azz_9.flex_hud.module.hud;

import com.demonwav.mcdev.annotations.Translatable;

import net.minecraft.locale.Language;

import java.util.List;

import me.azz_9.flex_hud.module.ModuleOptions;

/** A module made of texts: the player chooses their color, their shadow and what is behind them. */
public abstract class TextHudModule extends BackgroundHudModule {

	private final TextLook look;

	protected TextHudModule(String id, HudPlacement defaultPlacement) {
		this(id, defaultPlacement, false);
	}

	protected TextHudModule(String id, HudPlacement defaultPlacement, boolean enabledByDefault) {
		this(id, List.of(defaultPlacement), enabledByDefault, TextLook.DEFAULT_COLOR, false);
	}

	protected TextHudModule(String id, HudPlacement defaultPlacement, int defaultColor, boolean backgroundByDefault) {
		this(id, List.of(defaultPlacement), false, defaultColor, backgroundByDefault);
	}

	/** A module with one box for each placement. */
	protected TextHudModule(String id, List<HudPlacement> defaultPlacements) {
		this(id, defaultPlacements, false, TextLook.DEFAULT_COLOR, false);
	}

	private TextHudModule(String id, List<HudPlacement> defaultPlacements, boolean enabledByDefault, int defaultColor, boolean backgroundByDefault) {
		super(id, defaultPlacements, enabledByDefault, backgroundByDefault);
		look = new TextLook(config(), "chroma_color", defaultColor);
	}

	/**
	 * The text of {@code key} in the language of the player, without arguments. To call at each frame: unlike a component,
	 * that is parsed each time, it is only looked for.
	 */
	protected static String translate(@Translatable String key) {
		return Language.getInstance().getOrDefault(key);
	}

	/** The color of this frame: the one the player chose, unless the module has another one to show. */
	protected int textColor(HudContext context) {
		return look.color();
	}

	protected final boolean hasShadow() {
		return look.hasShadow();
	}

	/** The opacity of this frame, background included. */
	protected float opacity(HudContext context) {
		return 1;
	}

	/** Gives a text another color than that of the module. */
	protected final void setColor(HudText text, int argb) {
		text.setColor(argb, look.hasShadow());
	}

	/** The texts take the color and the shadow of the box. */
	@Override
	protected void applyLook(HudBox box, HudContext context) {
		super.applyLook(box, context);
		box.setTextColor(textColor(context), look.hasShadow());
		box.setOpacity(opacity(context));
	}

	protected void addTextOptions(ModuleOptions options) {
		look.addOptions(options);
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		addTextOptions(options);
		super.addOptions(options);
	}
}
