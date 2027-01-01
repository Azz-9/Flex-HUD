package me.azz_9.flex_hud.module.hud;

import com.demonwav.mcdev.annotations.Translatable;

import me.azz_9.flex_lib.client.ITranslatable;

/** How the {@link AnchorPosition} of a box that is moved is chosen: the closest one, or always the same. */
public enum AnchorMode implements ITranslatable {
	AUTO("flex_hud.global.config.anchor_mode.auto"),
	START("flex_hud.global.config.anchor_mode.start"),
	CENTER("flex_hud.global.config.anchor_mode.center"),
	END("flex_hud.global.config.anchor_mode.end");

	private final String translationKey;

	AnchorMode(@Translatable String translationKey) {
		this.translationKey = translationKey;
	}

	public boolean isFixed() {
		return this != AUTO;
	}

	/** Not for {@link #AUTO}. */
	public AnchorPosition toAnchorPosition() {
		return switch (this) {
			case START -> AnchorPosition.START;
			case CENTER -> AnchorPosition.CENTER;
			case END -> AnchorPosition.END;
			case AUTO -> throw new IllegalStateException();
		};
	}

	@Override
	public String getTranslationKey() {
		return translationKey;
	}
}
