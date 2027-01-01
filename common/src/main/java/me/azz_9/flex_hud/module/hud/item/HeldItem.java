package me.azz_9.flex_hud.module.hud.item;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.CENTER;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.END;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.TextHudModule;
import me.azz_9.flex_lib.client.config.options.EnumOption;
import me.azz_9.flex_lib.config.ConfigEntry;

/** The item in the main hand, with its durability or how many of them the player has. */
public final class HeldItem extends TextHudModule {

	private static final int GAP = 2;

	private final ConfigEntry<DurabilityType> durabilityType = config().enumEntry("durabilityType", DurabilityType.PERCENTAGE);

	private final ItemLine line = new ItemLine(GAP);

	public HeldItem() {
		super("held_item", HudPlacement.at(0, -80, CENTER, END));
		box().content().add(line);
	}

	@Override
	protected boolean isShown(HudContext context) {
		if (!super.isShown(context)) return false;
		LocalPlayer player = MINECRAFT.player;
		return context.preview() || player != null && !player.getMainHandItem().isEmpty();
	}

	@Override
	protected void update(HudContext context) {
		line.setItemAfterText(box().getAnchorX() == END);

		LocalPlayer player = MINECRAFT.player;
		if (context.preview() || player == null) {
			setColor(line.text(), textColor(context));
			// there are no items outside of a world
			if (MINECRAFT.level == null) line.show(ItemStack.EMPTY, translate("flex_hud.held_item"));
			else line.show(PlaceholderStacks.of(Items.DIAMOND_BLOCK), "64/256");
			return;
		}

		ItemStack stack = player.getMainHandItem();
		if (stack.isDamageableItem()) {
			setColor(line.text(), ARGB.opaque(stack.getBarColor()));
			line.show(stack, switch (durabilityType.value()) {
				case NO -> "";
				case PERCENTAGE -> ItemUtils.getDurabilityPercentage(stack);
				case VALUE -> ItemUtils.getDurabilityValue(stack) + "/" + stack.getMaxDamage();
			});
		} else {
			setColor(line.text(), textColor(context));
			line.show(stack, stack.getCount() + "/" + ItemUtils.getStackCount(stack, player.getInventory()));
		}
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		super.addOptions(options);
		options.add(EnumOption.builder(durabilityType).label(label("show_durability")));
	}
}
