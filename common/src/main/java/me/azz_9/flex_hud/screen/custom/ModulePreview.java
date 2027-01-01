package me.azz_9.flex_hud.screen.custom;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import org.jspecify.annotations.Nullable;

import me.azz_9.flex_hud.client.modules.customModules.template.CompiledCustomText;
import me.azz_9.flex_lib.client.FlexColors;
import me.azz_9.flex_lib.client.component.FlexElement;
import me.azz_9.flex_lib.client.graphics.FlexGraphics;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Length;

/** What the module will show, with the values of the moment. */
final class ModulePreview extends FlexElement {

	private static final int HEIGHT = 9;

	private String text;
	/** Null out of the screen: its variables are kept up to date as long as it is not closed. */
	private @Nullable CompiledCustomText compiled;

	ModulePreview(String text) {
		this.text = text;
		declaredStyle().set(StyleProperties.HEIGHT, Length.px(HEIGHT));
	}

	void show(String newText) {
		text = newText;
		if (compiled != null) compile();
	}

	/** To call when the variables are not the same anymore. */
	void reload() {
		show(text);
	}

	private void compile() {
		CompiledCustomText old = compiled;
		// before the old one is closed: the variables that they share stay up to date
		compiled = CompiledCustomText.compile(text);
		if (old != null) old.close();
	}

	@Override
	protected void onInserted() {
		super.onInserted();
		compile();
	}

	@Override
	protected void onRemoved() {
		super.onRemoved();
		close();
	}

	/** To call when the screen closes, which leaves its elements in place. */
	void close() {
		if (compiled != null) compiled.close();
		compiled = null;
	}

	@Override
	public void render(GuiGraphics graphics, float opacity) {
		super.render(graphics, opacity);
		if (compiled == null) return;
		FlexGraphics.text(
			graphics, Minecraft.getInstance().font, compiled.getRenderData().text().getVisualOrderText(),
			contentBox().roundedX(), contentBox().roundedY(),
			FlexColors.whiteWithAlpha(opacity), true
		);
	}
}
