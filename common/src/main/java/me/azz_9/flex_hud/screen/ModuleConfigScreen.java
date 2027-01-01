package me.azz_9.flex_hud.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import org.jspecify.annotations.Nullable;

import java.util.List;

import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexElement;
import me.azz_9.flex_lib.client.config.gui.ConfigScreen;
import me.azz_9.flex_lib.client.style.Sides;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Dimension;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.AlignSelf;

/**
 * The options of a module, in a panel in the middle of the screen: the game is still visible around and behind it, with
 * what the options change.
 */
public final class ModuleConfigScreen extends ConfigScreen {

	private static final int ROW_GAP = 4;

	private final ModulePanel panel = new ModulePanel();

	public ModuleConfigScreen(Component title, @Nullable Screen parent, ModuleOptions options) {
		super(title, parent, options.session(), List.of(options.rows()), ModuleConfigTheme.THEME);
	}

	@Override
	protected void onInitContent(Div content) {
		panel.removeAll();
		panel.addHeader(title);
		super.onInitContent(panel);
		panel.addTo(content);
	}

	@Override
	protected Div createList() {
		Div list = super.createList();
		list.declaredStyle()
			.set(StyleProperties.WIDTH, Dimension.auto())
			.set(StyleProperties.ALIGN_SELF, AlignSelf.STRETCH)
			.set(StyleProperties.ROW_GAP, Length.px(ROW_GAP))
			.set(StyleProperties.PADDING, Sides.of(Length.px(ModulePanel.SPACING)));
		return list;
	}

	/** The buttons are at the bottom of the panel, not in a bar across the screen. */
	@Override
	protected Div createBottomBar(FlexElement cancel, FlexElement save) {
		panel.addFooter(cancel, save);
		return new Div();
	}

	/** Neither blur nor darkening over the game. */
	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		if (minecraft.level == null) super.extractBackground(graphics, mouseX, mouseY, delta);
	}
}
