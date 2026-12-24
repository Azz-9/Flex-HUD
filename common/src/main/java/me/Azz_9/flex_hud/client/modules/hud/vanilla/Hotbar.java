package me.Azz_9.flex_hud.client.modules.hud.vanilla;

import static me.Azz_9.flex_hud.CommonClass.MINECRAFT;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;

import org.jetbrains.annotations.NotNull;

import me.Azz_9.flex_hud.client.config.ConfigRegistry;
import me.Azz_9.flex_hud.client.config.option.ConfigBoolean;
import me.Azz_9.flex_hud.client.config.option.ConfigInteger;
import me.Azz_9.flex_hud.client.gui.components.config.entries.ColorButtonEntry;
import me.Azz_9.flex_hud.client.gui.components.config.entries.CyclingButtonEntry;
import me.Azz_9.flex_hud.client.gui.components.config.entries.ToggleButtonEntry;
import me.Azz_9.flex_hud.client.gui.render.CachedLabel;
import me.Azz_9.flex_hud.client.gui.screens.AbstractConfigurationScreen;
import me.Azz_9.flex_hud.client.modules.hud.AbstractMovableModule;
import me.Azz_9.flex_hud.client.tickables.ChromaColorTickable;

public class Hotbar extends AbstractMovableModule {

	public static final int HOTBAR_WIDTH = 182;
	public static final int HOTBAR_HEIGHT = 22;
	private static final int SLOT_COUNT = 9;
	private static final int SLOT_SIZE = 20;
	private static final int ITEM_SIZE = 16;
	private static final int ITEM_OFFSET = 3;

	private static final float KEYBIND_MAX_SCALE = 0.6f;

	public final @NotNull ConfigBoolean showHotbar = new ConfigBoolean(true, "flex_hud.hotbar.config.show_hotbar");
	public final @NotNull ConfigBoolean showKeybinds = new ConfigBoolean(false, "flex_hud.hotbar.config.show_keybinds");
	public final @NotNull ConfigBoolean shadow = new ConfigBoolean(true, "flex_hud.global.config.text_shadow");
	public final @NotNull ConfigBoolean chromaColor = new ConfigBoolean(false, "flex_hud.global.config.chroma_text_color");
	public final @NotNull ConfigInteger color = new ConfigInteger(0xffffff, "flex_hud.global.config.text_color");

	private final Component[] keybindNames = new Component[SLOT_COUNT];
	private final CachedLabel[] keybindLabels = new CachedLabel[SLOT_COUNT];

	public Hotbar(double defaultOffsetX, double defaultOffsetY, @NotNull AnchorPosition defaultAnchorX, @NotNull AnchorPosition defaultAnchorY) {
		super("hotbar", defaultOffsetX, defaultOffsetY, defaultAnchorX, defaultAnchorY);
		this.enabled.setConfigTextTranslationKey("flex_hud.hotbar.config.enable");

		// show hotbar in f3, same behavior as minecraft hotbar
		this.hideInF3.setValue(false);
		this.hideInF3.setDefaultValue(false);

		ConfigRegistry.register(getID(), "showHotbar", showHotbar);
		ConfigRegistry.register(getID(), "showKeybinds", showKeybinds);
		ConfigRegistry.register(getID(), "shadow", shadow);
		ConfigRegistry.register(getID(), "chromaColor", chromaColor);
		ConfigRegistry.register(getID(), "color", color);

		setWidth(HOTBAR_WIDTH);
		setHeight(HOTBAR_HEIGHT);
	}

	@Override
	public Component getName() {
		return Component.translatable("flex_hud.hotbar");
	}

	@Override
	public void render(GuiGraphics graphics, DeltaTracker tickCounter) {
		// render is handled in GuiMixin
		if (MINECRAFT.level == null) {
			renderPlaceholder(graphics);
		}
	}

	// the vanilla method needs a player, so outside a world only an empty hotbar is drawn
	private void renderPlaceholder(GuiGraphics graphics) {
		PoseStack matrices = graphics.pose();
		matrices.pushPose();
		matrices.translate(getRoundedX(), getRoundedY(), 0);
		matrices.scale(getScale(), getScale(), 1);

		graphics.blitSprite(RenderType::guiTextured, Gui.HOTBAR_SPRITE, 0, 0, HOTBAR_WIDTH, HOTBAR_HEIGHT);
		graphics.blitSprite(RenderType::guiTextured, Gui.HOTBAR_SELECTION_SPRITE, -1, -1, 24, 23);
		renderKeybinds(graphics);

		matrices.popPose();
	}

	/**
	 * Draws the key of each slot in its top left corner, relative to the top left corner of the hotbar.
	 */
	public void renderKeybinds(GuiGraphics graphics) {
		if (!showKeybinds.getValue()) {
			return;
		}

		int textColor = chromaColor.getValue() ? ChromaColorTickable.getColor() : ARGB.color(255, color.getValue());
		PoseStack matrices = graphics.pose();
		for (int slot = 0; slot < SLOT_COUNT; slot++) {
			KeyMapping keyMapping = MINECRAFT.options.keyHotbarSlots[slot];
			if (keyMapping.isUnbound()) {
				continue;
			}

			CachedLabel label = getKeybindLabel(slot, keyMapping);
			// shrink the long names (e.g. mouse buttons) to keep them inside their slot
			float scale = Math.min(KEYBIND_MAX_SCALE, (float) ITEM_SIZE / Math.max(label.width(), 1));

			matrices.pushPose();
			// above the items, at the same depth as their count
			matrices.translate(ITEM_OFFSET + slot * SLOT_SIZE, ITEM_OFFSET, 200);
			matrices.scale(scale, scale, 1);
			label.draw(graphics, textColor, shadow.getValue());
			matrices.popPose();
		}
	}

	private CachedLabel getKeybindLabel(int slot, KeyMapping keyMapping) {
		Component name = keyMapping.getTranslatedKeyMessage();
		if (!name.equals(keybindNames[slot])) {
			keybindNames[slot] = name;
			keybindLabels[slot] = new CachedLabel(name);
		}
		return keybindLabels[slot];
	}

	@Override
	public boolean shouldRunSpeedTest() {
		return MINECRAFT.level == null;
	}

	@Override
	public boolean isEnabled() {
		return super.isEnabled() && showHotbar.getValue();
	}

	@Override
	public AbstractConfigurationScreen getConfigScreen(Screen parent) {
		return new AbstractConfigurationScreen(getName(), parent) {
			@Override
			protected void initContent() {
				if (MINECRAFT.getLanguageManager().getSelected().equals("fr_fr")) {
					buttonWidth = 220;
				}

				super.initContent();

				this.addAllEntries(
						new ToggleButtonEntry.Builder()
								.setToggleButtonWidth(buttonWidth)
								.setVariable(enabled)
								.build()
				);
				this.addAllEntries(
						new ToggleButtonEntry.Builder()
								.setToggleButtonWidth(buttonWidth)
								.setVariable(showHotbar)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.build(),
						new ToggleButtonEntry.Builder()
								.setToggleButtonWidth(buttonWidth)
								.setVariable(hideInF3)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.build(),
						new CyclingButtonEntry.Builder<AnchorMode>()
								.setCyclingButtonWidth(80)
								.setVariable(anchorModeX)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.addObserver((getter) -> setAnchorModeX(anchorModeX.getValue()))
								.build(),
						new CyclingButtonEntry.Builder<AnchorMode>()
								.setCyclingButtonWidth(80)
								.setVariable(anchorModeY)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.addObserver((getter) -> setAnchorModeY(anchorModeY.getValue()))
								.build(),
						new ToggleButtonEntry.Builder()
								.setToggleButtonWidth(buttonWidth)
								.setVariable(showKeybinds)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.build()
				);
				this.addAllEntries(
						new ToggleButtonEntry.Builder()
								.setToggleButtonWidth(buttonWidth)
								.setVariable(shadow)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.addDependency(this.getConfigList().getLastEntry(), false)
								.build(),
						new ToggleButtonEntry.Builder()
								.setToggleButtonWidth(buttonWidth)
								.setVariable(chromaColor)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.addDependency(this.getConfigList().getLastEntry(), false)
								.build()
				);
				this.addAllEntries(
						new ColorButtonEntry.Builder()
								.setColorButtonWidth(buttonWidth)
								.setVariable(color)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								// show keybinds
								.addDependency(this.getConfigList().getEntry(this.getConfigList().getItemCount() - 3), false)
								.addDependency(this.getConfigList().getLastEntry(), true)
								.build()
				);
			}
		};
	}
}
