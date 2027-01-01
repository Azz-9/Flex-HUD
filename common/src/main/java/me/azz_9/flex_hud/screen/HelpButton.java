package me.azz_9.flex_hud.screen;

import static me.azz_9.flex_hud.Constants.MOD_ID;

import com.demonwav.mcdev.annotations.Translatable;

import net.minecraft.resources.ResourceLocation;

import me.azz_9.flex_hud.client.gui.Colors;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexClickableDiv;
import me.azz_9.flex_lib.client.component.FlexPopup;
import me.azz_9.flex_lib.client.style.Sides;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.BackgroundImage;
import me.azz_9.flex_lib.client.style.property.Cursor;
import me.azz_9.flex_lib.client.style.property.Display;
import me.azz_9.flex_lib.client.style.property.FlexDirection;
import me.azz_9.flex_lib.client.style.property.Position;
import me.azz_9.flex_lib.client.style.property.WhiteSpace;

/** A button in the corner of a screen, that explains what can be done in it. */
public final class HelpButton extends FlexClickableDiv {

	private static final ResourceLocation SPRITE = ResourceLocation.fromNamespaceAndPath(MOD_ID, "widget/help");
	private static final int SIZE = 20;
	private static final int MARGIN = 4;
	private static final int HELP_WIDTH = 200;
	private static final int HELP_PADDING = 4;
	private static final int LINE_GAP = 3;
	private static final int POPUP_GAP = 6;
	private static final int ARROW_SIZE = 6;
	private static final long FADE_DURATION = 300;

	private final String[] lineKeys;

	/** @param lineKeys the translation key of each line */
	public HelpButton(@Translatable String... lineKeys) {
		this.lineKeys = lineKeys;
		setNarrationLabel("flex_hud.help_widget");
		declaredStyle()
			.set(StyleProperties.POSITION, Position.ABSOLUTE)
			.set(StyleProperties.LEFT, Length.px(MARGIN))
			.set(StyleProperties.BOTTOM, Length.px(MARGIN))
			.set(StyleProperties.WIDTH, Length.px(SIZE))
			.set(StyleProperties.HEIGHT, Length.px(SIZE))
			.set(StyleProperties.CURSOR, Cursor.POINTER)
			.set(StyleProperties.BACKGROUND_IMAGE, BackgroundImage.of(SPRITE));
	}

	@Override
	protected void activate() {
		super.activate();

		Div help = new Div();
		help.declaredStyle()
			.set(StyleProperties.DISPLAY, Display.FLEX)
			.set(StyleProperties.FLEX_DIRECTION, FlexDirection.COLUMN)
			.set(StyleProperties.ROW_GAP, Length.px(LINE_GAP))
			.set(StyleProperties.WIDTH, Length.px(HELP_WIDTH))
			.set(StyleProperties.PADDING, Sides.of(Length.px(HELP_PADDING)))
			.set(StyleProperties.WHITE_SPACE, WhiteSpace.WRAP)
			.set(StyleProperties.BACKGROUND_COLOR, Colors.BLACK_TRANSPARENT);
		for (String key : lineKeys) {
			Div line = new Div();
			line.addText(key);
			help.add(line);
		}
		FlexPopup.builder(this, help).gap(POPUP_GAP).arrow(ARROW_SIZE).fade(FADE_DURATION).open();
	}
}
