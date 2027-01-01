package me.azz_9.flex_hud.module.hud.item;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.CENTER;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.END;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.stream.Stream;

import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudModule;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.HudText;
import me.azz_9.flex_lib.client.FlexColors;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.image.ItemImg;
import me.azz_9.flex_lib.client.config.options.IntSliderOption;
import me.azz_9.flex_lib.client.style.Sides;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.AlignItems;
import me.azz_9.flex_lib.client.style.property.Display;
import me.azz_9.flex_lib.client.style.property.FlexWrap;
import me.azz_9.flex_lib.client.style.property.JustifyContent;
import me.azz_9.flex_lib.config.ConfigEntry;

/** The inventory of the player, without the hotbar. */
public final class InventoryDisplay extends HudModule {

	private static final int ROWS = 3;
	private static final int COLUMNS = Inventory.SELECTION_SIZE;
	private static final int GAP = 2;
	private static final int WIDTH = COLUMNS * (ItemImg.SIZE + GAP) + GAP;
	private static final int HEIGHT = ROWS * (ItemImg.SIZE + GAP) + GAP;

	private static final String PREVIEW_COUNT = "64";

	private final ConfigEntry<Integer> backgroundOpacity = config().intEntry("backgroundOpacity", 255, 0, 255);

	private final List<ItemImg> items = Stream.generate(ItemImg::new).limit(ROWS * COLUMNS).toList();
	private final Slots slots = new Slots();
	/** Instead of the items outside of a world, where there are none. */
	private final Div name = new Div();
	private final HudText nameText = new HudText();
	private boolean withItems = true;

	public InventoryDisplay() {
		super("inventory_display", HudPlacement.at(0, -50, CENTER, END));

		for (ItemImg item : items) {
			item.setDecorated(true);
			slots.add(item);
		}
		name.declaredStyle()
				.set(StyleProperties.DISPLAY, Display.FLEX)
				.set(StyleProperties.WIDTH, Length.percent(100))
				.set(StyleProperties.ALIGN_ITEMS, AlignItems.CENTER)
				.set(StyleProperties.JUSTIFY_CONTENT, JustifyContent.CENTER)
				.set(StyleProperties.MINECRAFT_COLOR, FlexColors.WHITE);
		name.add(nameText);
		box().content().add(slots);
	}

	@Override
	protected boolean isShown(HudContext context) {
		return super.isShown(context) && (context.preview() || MINECRAFT.player != null);
	}

	@Override
	protected void update(HudContext context) {
		showItems(MINECRAFT.level != null);
		if (!withItems) {
			nameText.setText(getName().getString());
			return;
		}

		LocalPlayer player = context.preview() ? null : MINECRAFT.player;
		for (int i = 0; i < items.size(); i++) {
			ItemImg item = items.get(i);
			item.setStack(player == null
					? PlaceholderStacks.of(Items.DIAMOND_BLOCK)
					: player.getInventory().getItem(Inventory.SELECTION_SIZE + i));
			item.setCountText(player == null ? PREVIEW_COUNT : null);
		}
	}

	private void showItems(boolean show) {
		if (show == withItems) return;
		withItems = show;
		slots.removeAll();
		if (show) items.forEach(slots::add);
		else slots.add(name);
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		options.add(IntSliderOption.builder(backgroundOpacity).label(label("background_opacity")));
		super.addOptions(options);
	}

	/** The slots as the screen of the inventory draws them. */
	private final class Slots extends Div {
		private static final int TEXTURE_X = 6;
		private static final int TEXTURE_Y = 82;
		private static final int TEXTURE_SIZE = 256;

		private Slots() {
			declaredStyle()
					.set(StyleProperties.WIDTH, Length.px(WIDTH))
					.set(StyleProperties.HEIGHT, Length.px(HEIGHT))
					.set(StyleProperties.PADDING, Sides.of(Length.px(GAP)))
					.set(StyleProperties.DISPLAY, Display.FLEX)
					.set(StyleProperties.FLEX_WRAP, FlexWrap.WRAP)
					.set(StyleProperties.GAP, Length.px(GAP));
		}

		@Override
		public void render(GuiGraphicsExtractor graphics, float opacity) {
			super.render(graphics, opacity);
			int alpha = Math.round(backgroundOpacity.value() * opacity);
			if (alpha == 0) return;
			graphics.blit(
					GuiPipeline.TEXTURED, AbstractContainerScreen.INVENTORY_LOCATION,
					contentBox().roundedX() - GAP, contentBox().roundedY() - GAP, TEXTURE_X, TEXTURE_Y,
					WIDTH, HEIGHT, TEXTURE_SIZE, TEXTURE_SIZE, ARGB.white(alpha)
			);
		}
	}
}
