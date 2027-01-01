package me.azz_9.flex_hud.screen;

import static me.azz_9.flex_hud.Constants.MOD_ID;

import com.demonwav.mcdev.annotations.Translatable;

import net.minecraft.resources.ResourceLocation;

import me.azz_9.flex_hud.client.config.Configurable;
import me.azz_9.flex_hud.client.modules.customModules.CustomModule;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.button.FlexButton;
import me.azz_9.flex_lib.client.component.image.SpriteImg;
import me.azz_9.flex_lib.client.config.gui.Clicks;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.AlignItems;
import me.azz_9.flex_lib.client.style.property.AlignSelf;
import me.azz_9.flex_lib.client.style.property.Display;
import me.azz_9.flex_lib.client.style.property.FlexDirection;

/** A module in the list: its icon, above the button that opens its options. */
final class ModuleCell extends Div {

	private static final ResourceLocation CUSTOM_MODULE_SPRITE = sprite("modules/custom_module");
	private static final ResourceLocation EDIT_SPRITE = sprite("edit");
	private static final ResourceLocation DELETE_SPRITE = sprite("delete");

	private static final int ICON_SIZE = 64;
	private static final int GAP = 5;

	private final Configurable module;
	private final Div buttons = new Div();

	ModuleCell(Configurable module, Runnable onOpen) {
		this.module = module;
		declaredStyle()
			.set(StyleProperties.DISPLAY, Display.FLEX)
			.set(StyleProperties.FLEX_DIRECTION, FlexDirection.COLUMN)
			.set(StyleProperties.ALIGN_ITEMS, AlignItems.CENTER)
			.set(StyleProperties.ROW_GAP, Length.px(GAP));

		SpriteImg icon = new SpriteImg(module instanceof CustomModule ? CUSTOM_MODULE_SPRITE : sprite("modules/" + module.getID()));
		icon.declaredStyle()
			.set(StyleProperties.WIDTH, Length.px(ICON_SIZE))
			.set(StyleProperties.HEIGHT, Length.px(ICON_SIZE));

		FlexButton name = new FlexButton();
		name.addTextLiteral(module.getName().getString());
		name.setTooltip(module.getTooltip());
		name.declaredStyle()
			.set(StyleProperties.FLEX_GROW, 1f)
			.set(StyleProperties.WIDTH, Length.zero());
		Clicks.onPress(name, onOpen);

		buttons.declaredStyle()
			.set(StyleProperties.DISPLAY, Display.FLEX)
			.set(StyleProperties.ALIGN_SELF, AlignSelf.STRETCH)
			.set(StyleProperties.COLUMN_GAP, Length.px(GAP));
		buttons.add(name);
		addAll(icon, buttons);
	}

	private static ResourceLocation sprite(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, "icon/" + path);
	}

	void addEditButton(Runnable action) {
		addButton(EDIT_SPRITE, "flex_hud.configuration_screen.edit_module", action);
	}

	void addDeleteButton(Runnable action) {
		addButton(DELETE_SPRITE, "flex_hud.configuration_screen.delete_module", action);
	}

	private void addButton(ResourceLocation sprite, @Translatable String tooltipKey, Runnable action) {
		IconButton button = new IconButton(sprite);
		button.setTooltip(tooltipKey);
		Clicks.onPress(button, action);
		buttons.add(button);
	}

	/** @param query in lower case */
	boolean matches(String query) {
		return module.getKeywords().stream().anyMatch(keyword -> keyword.contains(query));
	}
}
