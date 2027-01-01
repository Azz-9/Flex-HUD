package me.azz_9.flex_hud.module.hud.item;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import org.jspecify.annotations.Nullable;

import java.util.Objects;

final class ItemUtils {

	private ItemUtils() {
	}

	/** How many items like those of {@code stack} there are in the inventory. Two potions with other effects are not alike. */
	static int getStackCount(ItemStack stack, Inventory inventory) {
		DataComponentType<?> kind = kind(stack);
		int count = 0;
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			ItemStack other = inventory.getItem(i);
			if (other.is(stack.getItem()) && (kind == null || Objects.equals(other.get(kind), stack.get(kind)))) {
				count += other.getCount();
			}
		}
		return count;
	}

	/** What makes two stacks of the same item different for the player, or null when nothing does. */
	private static @Nullable DataComponentType<?> kind(ItemStack stack) {
		if (stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION) || stack.is(Items.TIPPED_ARROW)) {
			return DataComponents.POTION_CONTENTS;
		}
		if (stack.is(Items.OMINOUS_BOTTLE)) return DataComponents.OMINOUS_BOTTLE_AMPLIFIER;
		if (stack.is(Items.FIREWORK_ROCKET)) return DataComponents.FIREWORKS;
		if (stack.is(Items.ENCHANTED_BOOK)) return DataComponents.STORED_ENCHANTMENTS;
		if (stack.is(Items.LIGHT)) return DataComponents.BLOCK_STATE;
		return null;
	}

	static int getItemCount(Item item, Inventory inventory) {
		int count = 0;
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			ItemStack stack = inventory.getItem(i);
			if (stack.is(item)) count += stack.getCount();
		}
		return count;
	}

	/** What is left of the durability, {@code 72%} for instance. */
	static String getDurabilityPercentage(ItemStack stack) {
		return Math.round(getDurabilityValue(stack) * 100.0 / stack.getMaxDamage()) + "%";
	}

	static int getDurabilityValue(ItemStack stack) {
		return stack.getMaxDamage() - stack.getDamageValue();
	}
}
