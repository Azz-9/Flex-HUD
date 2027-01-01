package me.azz_9.flex_hud.module.vanilla;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.azz_9.flex_hud.module.hud.AnchorPosition.CENTER;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;

import java.util.ArrayList;
import java.util.List;

import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_hud.module.hud.BackgroundLook;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.TextLook;
import me.azz_9.flex_hud.module.hud.VanillaBox;
import me.azz_9.flex_hud.module.hud.VanillaHudModule;
import me.azz_9.flex_lib.client.FlexColors;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.client.graphics.FlexGraphics;
import me.azz_9.flex_lib.config.ConfigEntry;

/** The title and the subtitle in the middle of the screen, each in its box. Drawn by TitleMixin. */
public final class Titles extends VanillaHudModule {

	public static final Component EXAMPLE_TITLE = Component.translatable("flex_hud.titles.placeholder.title");
	public static final Component EXAMPLE_SUBTITLE = Component.translatable("flex_hud.titles.placeholder.subtitle");

	private static final double TITLE_Y = -22.5;
	private static final int SUBTITLE_DISTANCE = 41;

	private final ConfigEntry<Boolean> showTitle = config().boolEntry("showTitle", true);
	private final ConfigEntry<Boolean> showSubtitle = config().boolEntry("showSubtitle", true);
	private final TextLook look = new TextLook(config());
	private final BackgroundLook background = new BackgroundLook(config(), false);

	public Titles() {
		super("titles",
			HudPlacement.at(0, TITLE_Y, CENTER, CENTER),
			HudPlacement.at(0, TITLE_Y + SUBTITLE_DISTANCE, CENTER, CENTER));
	}

	public VanillaBox titleBox() {
		return boxes().get(0);
	}

	public VanillaBox subtitleBox() {
		return boxes().get(1);
	}

	public boolean showsTitle() {
		return showTitle.value();
	}

	public boolean showsSubtitle() {
		return showSubtitle.value();
	}

	@Override
	protected List<VanillaBox> usedBoxes() {
		List<VanillaBox> used = new ArrayList<>();
		if (showsTitle()) used.add(titleBox());
		if (showsSubtitle()) used.add(subtitleBox());
		return used;
	}

	@Override
	protected boolean isShown(HudContext context) {
		return super.isShown(context) && (showsTitle() || showsSubtitle());
	}

	/** Draws a title or a subtitle and its background, from the corner of the text. */
	public void renderText(GuiGraphics graphics, Font font, Component text, int width, int alpha) {
		int backgroundColor = FlexColors.multiplyAlpha(alpha / 255f, background.color());
		if (ARGB.alpha(backgroundColor) != 0 && width != 0) {
			graphics.fill(
				-BackgroundLook.PADDING, -BackgroundLook.PADDING,
				width + BackgroundLook.PADDING, font.lineHeight + BackgroundLook.PADDING,
				backgroundColor
			);
		}
		FlexGraphics.text(graphics, font, text.getVisualOrderText(), 0, 0, ARGB.color(alpha, look.color()), look.hasShadow());
	}

	@Override
	protected void renderOutsideWorld(GuiGraphics graphics) {
		MINECRAFT.gui.renderTitle(graphics, MINECRAFT.getDeltaTracker());
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		options.add(BooleanOption.builder(showTitle).label(label("show_title")));
		options.add(BooleanOption.builder(showSubtitle).label(label("show_subtitle")));
		look.addOptions(options);
		background.addOptions(options);
		super.addOptions(options);
	}

	@Override
	public List<String> getKeywords() {
		List<String> keywords = super.getKeywords();
		keywords.add("subtitles");
		return keywords;
	}
}
