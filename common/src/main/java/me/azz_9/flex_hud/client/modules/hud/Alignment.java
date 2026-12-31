package me.azz_9.flex_hud.client.modules.hud;

import me.azz_9.flex_lib.client.ITranslatable;

public enum Alignment implements ITranslatable {
	LEFT("flex_hud.enum.alignment.left"),
	CENTER("flex_hud.enum.alignment.center"),
	RIGHT("flex_hud.enum.alignment.right"),
	AUTO("flex_hud.enum.alignment.auto");

	private final String translationKey;

	Alignment(String translationKey) {
		this.translationKey = translationKey;
	}

	@Override
	public String getTranslationKey() {
		return translationKey;
	}
}
