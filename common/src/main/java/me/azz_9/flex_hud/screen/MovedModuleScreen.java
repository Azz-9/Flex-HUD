package me.azz_9.flex_hud.screen;


import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;

import org.jspecify.annotations.Nullable;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import me.azz_9.flex_hud.client.gui.Colors;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexElement;
import me.azz_9.flex_lib.client.component.button.FlexButton;
import me.azz_9.flex_lib.client.config.gui.Clicks;
import me.azz_9.flex_lib.client.screen.FlexScreen;
import me.azz_9.flex_lib.client.style.Sides;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.TextAlign;
import me.azz_9.flex_lib.client.style.property.WhiteSpace;

/** Takes the place of the options of a module that is now another mod, with links to it. */
public final class MovedModuleScreen extends FlexScreen {

	/** @param name the site, as the player sees it */
	public record Link(String name, URI uri) {
	}

	private final Component message;
	private final List<Link> links;

	public MovedModuleScreen(Component title, @Nullable Screen parent, Component message, List<Link> links) {
		super(title, parent);
		this.message = message;
		this.links = links;
	}

	@Override
	protected void onInit() {
		ModulePanel panel = new ModulePanel();
		panel.addHeader(title);
		panel.addAll(createMessage(), createLinks());

		FlexButton done = new FlexButton();
		done.addText("gui.done");
		Clicks.onPress(done, this::onClose);
		panel.addFooter(done);
		panel.addTo(root());
	}

	private FlexElement createMessage() {
		Div text = new Div();
		text.addTextLiteral(message.getString());
		text.declaredStyle()
			.set(StyleProperties.MAX_WIDTH, Length.px(ModulePanel.MIN_WIDTH))
			.set(StyleProperties.WHITE_SPACE, WhiteSpace.WRAP)
			.set(StyleProperties.TEXT_ALIGN, TextAlign.CENTER)
			.set(StyleProperties.MINECRAFT_COLOR, Colors.WHITE)
			.set(StyleProperties.PADDING, Sides.of(Length.px(ModulePanel.SPACING)));
		return text;
	}

	private FlexElement createLinks() {
		List<FlexElement> buttons = new ArrayList<>();
		for (Link link : links) {
			FlexButton button = new FlexButton();
			button.addTextLiteral(link.name());
			Clicks.onPress(button, () -> Util.getPlatform().openUri(link.uri()));
			buttons.add(button);
		}
		Div row = ModulePanel.createButtonRow(buttons);
		row.declaredStyle()
			.set(StyleProperties.PADDING_LEFT, Length.px(ModulePanel.SPACING))
			.set(StyleProperties.PADDING_RIGHT, Length.px(ModulePanel.SPACING))
			.set(StyleProperties.PADDING_BOTTOM, Length.px(ModulePanel.SPACING));
		return row;
	}

	/** Neither blur nor darkening over the game. */
	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		if (minecraft.level == null) super.extractBackground(graphics, mouseX, mouseY, delta);
	}
}
