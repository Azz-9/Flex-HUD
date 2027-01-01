package me.azz_9.flex_hud.module.hud.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.IdentityHashMap;
import java.util.Map;

/** Items to show as examples. They can only be created once a world was opened. */
final class PlaceholderStacks {
	private static final Map<Item, ItemStack> CACHE = new IdentityHashMap<>();

	private PlaceholderStacks() {
	}

	static ItemStack of(Item item) {
		return CACHE.computeIfAbsent(item, ItemStack::new);
	}
}
