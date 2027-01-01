package me.azz_9.flex_hud.client.modules.customModules;

import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.START;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import me.azz_9.flex_hud.client.modules.customModules.template.CompiledCustomText;
import me.azz_9.flex_hud.client.modules.customModules.template.CompiledCustomText.RenderData;
import me.azz_9.flex_hud.client.modules.customModules.template.CompiledCustomText.Run;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.HudText;
import me.azz_9.flex_hud.module.hud.TextHudModule;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.property.Display;

/** A module that the player wrote: one line, whose parts can each have their style. */
public final class CustomModule extends TextHudModule {

	private String name;
	private String text;
	private CompiledCustomText compiledText;

	private final List<HudText> parts = new ArrayList<>();
	private @Nullable RenderData shown;

	private CustomModule(String name, String text) {
		super(CustomModuleRegistry.nameToId(name), HudPlacement.at(0, 0, START, START), true);
		this.name = name;
		this.text = text;
		this.compiledText = CompiledCustomText.compile(text);
		box().content().declaredStyle().set(StyleProperties.DISPLAY, Display.FLEX);
	}

	/** @throws IllegalStateException if there is already a module of that name */
	public static CustomModule fromText(String name, String text) {
		// before its options take the place of those of the other module
		CustomModuleRegistry.checkNotRegistered(CustomModuleRegistry.nameToId(name));
		return new CustomModule(name, text);
	}

	@Override
	public Component getName() {
		return Component.literal(name);
	}

	@Override
	protected String enabledLabel() {
		return "flex_hud.global.config.enabled";
	}

	@Override
	protected void updateContent(HudContext context) {
		RenderData data = compiledText.getRenderData();
		if (data != shown) {
			shown = data;
			show(data.runs());
		}

		int defaultColor = textColor(context);
		for (int i = 0; i < parts.size(); i++) {
			CompiledCustomText.RunColor color = data.runs().get(i).color();
			setColor(parts.get(i), color == null ? defaultColor : color.argb());
		}
	}

	private void show(List<Run> runs) {
		while (parts.size() > runs.size()) box().content().remove(parts.removeLast());
		while (parts.size() < runs.size()) {
			HudText part = new HudText();
			parts.add(part);
			box().content().add(part);
		}
		for (int i = 0; i < runs.size(); i++) parts.get(i).setText(formatted(runs.get(i)));
	}

	/** With formatting codes: a text of Flex Lib is never obfuscated, nor both underlined and crossed out. */
	private static String formatted(Run run) {
		Style style = run.style();
		StringBuilder formatted = new StringBuilder();
		if (style.isBold()) formatted.append(ChatFormatting.BOLD);
		if (style.isItalic()) formatted.append(ChatFormatting.ITALIC);
		if (style.isUnderlined()) formatted.append(ChatFormatting.UNDERLINE);
		if (style.isStrikethrough()) formatted.append(ChatFormatting.STRIKETHROUGH);
		if (style.isObfuscated()) formatted.append(ChatFormatting.OBFUSCATED);
		return formatted.append(run.text()).toString();
	}

	void update(String newName, String newText) {
		String newId = CustomModuleRegistry.nameToId(newName);
		if (!getID().equals(newId)) rename(newId);
		name = newName;
		text = newText;
		recompile();
	}

	public String getText() {
		return text;
	}

	/** To call when what the text can use changed. */
	public void recompile() {
		CompiledCustomText oldText = compiledText;
		// before the old one is closed: the variables they share stay up to date
		compiledText = CompiledCustomText.compile(text);
		oldText.close();
	}

	/** Takes its options out of the config. */
	void unload() {
		compiledText.close();
		config().remove();
	}
}
