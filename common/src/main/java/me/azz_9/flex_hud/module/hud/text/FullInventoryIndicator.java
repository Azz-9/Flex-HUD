package me.azz_9.flex_hud.module.hud.text;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.CENTER;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.START;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;

import me.azz_9.flex_hud.client.modules.TickableModule;
import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.LineHudModule;
import me.azz_9.flex_lib.client.FlexColors;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.config.ConfigEntry;

/** Warns the player, with a sound too, when there is no free slot left in their inventory. */
public final class FullInventoryIndicator extends LineHudModule implements TickableModule {

	private final ConfigEntry<Boolean> playSound = config().boolEntry("playSound", true);

	private boolean full;

	public FullInventoryIndicator() {
		super("full_inventory_indicator", HudPlacement.at(2, 96, START, CENTER), FlexColors.RED);
	}

	@Override
	public void tick() {
		LocalPlayer player = MINECRAFT.player;
		if (player == null) return;

		boolean wasFull = full;
		full = isFull(player.getInventory());
		if (full && !wasFull && playSound.value()) {
			MINECRAFT.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.ARMOR_EQUIP_LEATHER, 1, 2));
		}
	}

	private static boolean isFull(Inventory inventory) {
		for (int i = 0; i < Inventory.INVENTORY_SIZE; i++) {
			if (inventory.getItem(i).isEmpty()) return false;
		}
		return true;
	}

	@Override
	protected boolean isShown(HudContext context) {
		return super.isShown(context) && (context.preview() || full && MINECRAFT.player != null);
	}

	@Override
	protected String text(HudContext context) {
		return translate("flex_hud.full_inventory_indicator.label");
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		super.addOptions(options);
		options.add(BooleanOption.builder(playSound).label(label("play_sound")));
	}
}
