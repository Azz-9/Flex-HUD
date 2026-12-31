package me.azz_9.flex_hud.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import org.jspecify.annotations.Nullable;

import java.util.List;

import me.azz_9.flex_hud.client.gui.Colors;
import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexElement;
import me.azz_9.flex_lib.client.config.gui.ConfigScreen;
import me.azz_9.flex_lib.client.style.Sides;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Dimension;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.AlignItems;
import me.azz_9.flex_lib.client.style.property.AlignSelf;
import me.azz_9.flex_lib.client.style.property.Border;
import me.azz_9.flex_lib.client.style.property.Display;
import me.azz_9.flex_lib.client.style.property.FlexDirection;
import me.azz_9.flex_lib.client.style.property.JustifyContent;
import me.azz_9.flex_lib.client.style.property.LineStyle;
import me.azz_9.flex_lib.client.style.property.TextAlign;

/**
 * The options of a module, in a panel in the middle of the screen: the game is still visible around and behind it, with
 * what the options change.
 */
public final class ModuleConfigScreen extends ConfigScreen {

	private static final int MIN_WIDTH = 230;
	private static final int SCREEN_MARGIN = 12;
	private static final int PADDING = 8;
	private static final int ROW_GAP = 4;
	private static final Border SEPARATOR = Border.of(Length.px(1), LineStyle.SOLID, Colors.GRAY);

	private final Div panel = new Div();

	public ModuleConfigScreen(Component title, @Nullable Screen parent, ModuleOptions options) {
		super(title, parent, options.session(), List.of(options.rows()), ModuleConfigTheme.THEME);

		panel.declaredStyle()
				.set(StyleProperties.DISPLAY, Display.FLEX)
				.set(StyleProperties.FLEX_DIRECTION, FlexDirection.COLUMN)
				.set(StyleProperties.MIN_WIDTH, Length.px(MIN_WIDTH))
				.set(StyleProperties.MAX_WIDTH, Length.percent(100))
				.set(StyleProperties.MIN_HEIGHT, Length.zero())
				.set(StyleProperties.BACKGROUND_COLOR, Colors.BLACK_SEMI_TRANSPARENT);
	}

	@Override
	protected void onInitContent(Div content) {
		content.declaredStyle()
				.set(StyleProperties.ALIGN_ITEMS, AlignItems.CENTER)
				.set(StyleProperties.JUSTIFY_CONTENT, JustifyContent.CENTER)
				.set(StyleProperties.PADDING, Sides.of(Length.px(SCREEN_MARGIN)));

		Div header = new Div();
		header.addTextLiteral(title.getString());
		header.declaredStyle()
				.set(StyleProperties.FLEX_SHRINK, 0f)
				.set(StyleProperties.TEXT_ALIGN, TextAlign.CENTER)
				.set(StyleProperties.MINECRAFT_COLOR, Colors.WHITE)
				.set(StyleProperties.PADDING, Sides.of(Length.px(PADDING)))
				.set(StyleProperties.BORDER_BOTTOM, SEPARATOR);

		panel.removeAll();
		panel.add(header);
		super.onInitContent(panel);
		content.add(panel);
	}

	@Override
	protected Div createList() {
		Div list = super.createList();
		list.declaredStyle()
				.set(StyleProperties.WIDTH, Dimension.auto())
				.set(StyleProperties.ALIGN_SELF, AlignSelf.STRETCH)
				.set(StyleProperties.ROW_GAP, Length.px(ROW_GAP))
				.set(StyleProperties.PADDING, Sides.of(Length.px(PADDING)));
		return list;
	}

	/** The buttons are at the bottom of the panel, not in a bar across the screen. */
	@Override
	protected Div createBottomBar(FlexElement cancel, FlexElement save) {
		for (FlexElement button : List.of(cancel, save)) {
			button.declaredStyle()
					.set(StyleProperties.FLEX_GROW, 1f)
					.set(StyleProperties.WIDTH, Length.zero());
		}

		Div footer = new Div();
		footer.declaredStyle()
				.set(StyleProperties.DISPLAY, Display.FLEX)
				.set(StyleProperties.FLEX_SHRINK, 0f)
				.set(StyleProperties.COLUMN_GAP, Length.px(PADDING))
				.set(StyleProperties.PADDING, Sides.of(Length.px(PADDING)))
				.set(StyleProperties.BORDER_TOP, SEPARATOR);
		footer.addAll(cancel, save);
		panel.add(footer);

		return new Div();
	}

	/** Neither blur nor darkening over the game. */
	@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
		if (minecraft.level == null) super.extractBackground(graphics);
	}
}
