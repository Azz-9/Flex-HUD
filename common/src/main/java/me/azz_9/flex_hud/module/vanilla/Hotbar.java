package me.azz_9.flex_hud.module.vanilla;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.azz_9.flex_hud.module.hud.AnchorPosition.CENTER;
import static me.azz_9.flex_hud.module.hud.AnchorPosition.END;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;

import org.jspecify.annotations.Nullable;

import me.azz_9.flex_hud.client.gui.render.CachedLabel;
import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.TextLook;
import me.azz_9.flex_hud.module.hud.VanillaHudModule;
import me.azz_9.flex_lib.client.FlexColors;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.config.ConfigEntry;

/** Drawn by HotbarMixin. */
public final class Hotbar extends VanillaHudModule {

	public static final int WIDTH = 182;
	public static final int HEIGHT = 22;

	private static final int SLOT_COUNT = 9;
	private static final int SLOT_SIZE = 20;
	private static final int ITEM_SIZE = 16;
	private static final int ITEM_OFFSET = 3;
	private static final int ITEM_COUNT_DEPTH = 200;
	private static final float KEYBIND_MAX_SCALE = 0.6f;

	private final ConfigEntry<Boolean> showHotbar = config().boolEntry("showHotbar", true);
	private final ConfigEntry<Boolean> showKeybinds = config().boolEntry("showKeybinds", false);
	private final TextLook keybindLook = new TextLook(config(), "chromaColor", FlexColors.WHITE);

	private final @Nullable Component[] keybindNames = new Component[SLOT_COUNT];
	private final CachedLabel[] keybindLabels = new CachedLabel[SLOT_COUNT];

	public Hotbar() {
		// -0.5 to be rounded to the same pixel as the hotbar of the game when the width of the window is odd
		super("hotbar", HudPlacement.at(-0.5, 0, CENTER, END));
		box().setSize(WIDTH, HEIGHT);
	}

	@Override
	protected boolean isShown(HudContext context) {
		return super.isShown(context) && showHotbar.value();
	}

	/** The game needs a player for its own one: only an empty hotbar is drawn. */
	@Override
	protected void renderOutsideWorld(GuiGraphics graphics) {
		box().pushPose(graphics);
		graphics.blitSprite(RenderType::guiTextured, Gui.HOTBAR_SPRITE, 0, 0, WIDTH, HEIGHT);
		graphics.blitSprite(RenderType::guiTextured, Gui.HOTBAR_SELECTION_SPRITE, -1, -1, 24, 23);
		renderKeybinds(graphics);
		graphics.pose().popPose();
	}

	/** Draws the key of each slot in its corner, from the corner of the hotbar, if the player wants them. */
	public void renderKeybinds(GuiGraphics graphics) {
		if (!showKeybinds.value()) return;

		PoseStack pose = graphics.pose();
		pose.pushPose();
		// above the items, at the same depth as their count
		pose.translate(0, 0, ITEM_COUNT_DEPTH);
		int color = keybindLook.color();
		for (int slot = 0; slot < SLOT_COUNT; slot++) {
			KeyMapping keyMapping = MINECRAFT.options.keyHotbarSlots[slot];
			if (keyMapping.isUnbound()) continue;

			CachedLabel label = keybindLabel(slot, keyMapping);
			// the long names, as those of the mouse buttons, stay inside their slot
			float scale = Math.min(KEYBIND_MAX_SCALE, (float) ITEM_SIZE / Math.max(label.width(), 1));
			label.draw(graphics, ITEM_OFFSET + slot * SLOT_SIZE, ITEM_OFFSET, scale, color, keybindLook.hasShadow());
		}
		pose.popPose();
	}

	private CachedLabel keybindLabel(int slot, KeyMapping keyMapping) {
		Component name = keyMapping.getTranslatedKeyMessage();
		if (!name.equals(keybindNames[slot])) {
			keybindNames[slot] = name;
			keybindLabels[slot] = new CachedLabel(name);
		}
		return keybindLabels[slot];
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		options.add(BooleanOption.builder(showHotbar).label(label("show_hotbar")));
		super.addOptions(options);
		BooleanOption keybindsOption = options.add(BooleanOption.builder(showKeybinds).label(label("show_keybinds")));
		keybindLook.addOptions(options, keybindsOption);
	}
}
