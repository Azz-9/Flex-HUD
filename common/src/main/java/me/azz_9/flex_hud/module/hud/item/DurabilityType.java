package me.azz_9.flex_hud.module.hud.item;

import com.demonwav.mcdev.annotations.Translatable;

import me.azz_9.flex_lib.client.ITranslatable;

/** How the durability of an item is written. */
enum DurabilityType implements ITranslatable {
	NO("flex_hud.enum.durability_type.no"),
	PERCENTAGE("flex_hud.enum.durability_type.percentage"),
	VALUE("flex_hud.enum.durability_type.value");

	private final String translationKey;

	DurabilityType(@Translatable String translationKey) {
		this.translationKey = translationKey;
	}

	@Override
	public String getTranslationKey() {
		return translationKey;
	}
}
