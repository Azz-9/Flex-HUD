package me.azz_9.flex_hud.module.hud.item;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

import me.azz_9.flex_hud.module.hud.HudText;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexElement;
import me.azz_9.flex_lib.client.component.image.ItemImg;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.AlignItems;
import me.azz_9.flex_lib.client.style.property.Display;
import me.azz_9.flex_lib.client.style.property.FlexDirection;

/** An item and a text beside it. Each one takes room only when there is something to show. */
final class ItemLine extends Div {

	private final WornItem item = new WornItem();
	private final HudText text = new HudText();

	ItemLine(int gap) {
		declaredStyle()
				.set(StyleProperties.ALIGN_ITEMS, AlignItems.CENTER)
				.set(StyleProperties.FLEX_SHRINK, 0f)
				.set(StyleProperties.HEIGHT, Length.px(ItemImg.SIZE))
				.set(StyleProperties.COLUMN_GAP, Length.px(gap));
		addAll(item, text);
		hide();
	}

	void show(ItemStack stack, String newText) {
		item.setStack(stack);
		text.setText(newText);
		setShown(item, !stack.isEmpty());
		setShown(text, !newText.isEmpty());
		declaredStyle().set(StyleProperties.DISPLAY, Display.FLEX);
	}

	/** Takes no room at all, until something is shown. */
	void hide() {
		setShown(this, false);
	}

	private static void setShown(FlexElement element, boolean shown) {
		element.declaredStyle().set(StyleProperties.DISPLAY, shown ? Display.BLOCK : Display.NONE);
	}

	HudText text() {
		return text;
	}

	void setItemAfterText(boolean after) {
		declaredStyle().set(StyleProperties.FLEX_DIRECTION, after ? FlexDirection.ROW_REVERSE : FlexDirection.ROW);
	}

	/** Shows how used the item is, as the hotbar does, and how long the player must wait to use it again. */
	void setUsageShown(boolean durabilityBar) {
		item.usageShown = true;
		item.durabilityBar = durabilityBar;
	}

	private static final class WornItem extends ItemImg {
		private boolean usageShown;
		private boolean durabilityBar;

		@Override
		public void render(GuiGraphicsExtractor graphics, float opacity) {
			super.render(graphics, opacity);
			if (!usageShown || stack().isEmpty()) return;
			int x = contentBox().roundedX();
			int y = contentBox().roundedY();
			if (durabilityBar) graphics.itemBar(stack(), x, y);
			graphics.itemCooldown(stack(), x, y);
		}
	}
}
