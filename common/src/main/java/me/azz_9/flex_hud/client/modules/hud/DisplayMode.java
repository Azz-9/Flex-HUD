package me.azz_9.flex_hud.client.modules.hud;

import me.azz_9.flex_lib.client.ITranslatable;

public enum DisplayMode implements ITranslatable {
	HORIZONTAL("flex_hud.enum.display_mode.horizontal"),
	VERTICAL("flex_hud.enum.display_mode.vertical");

	private final String translationKey;

	DisplayMode(String translationKey) {
		this.translationKey = translationKey;
	}

	public String getTranslationKey() {
		return translationKey;
	}
}
