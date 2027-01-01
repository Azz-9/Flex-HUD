package me.azz_9.flex_hud.module.hud.item;

import com.demonwav.mcdev.annotations.Translatable;

import me.azz_9.flex_hud.module.hud.AnchorPosition;
import me.azz_9.flex_lib.client.ITranslatable;
import me.azz_9.flex_lib.client.style.property.AlignItems;

/** The side on which the lines of a module are aligned. */
enum Alignment implements ITranslatable {
	LEFT("flex_hud.enum.alignment.left"),
	CENTER("flex_hud.enum.alignment.center"),
	RIGHT("flex_hud.enum.alignment.right"),
	AUTO("flex_hud.enum.alignment.auto");

	private final String translationKey;

	Alignment(@Translatable String translationKey) {
		this.translationKey = translationKey;
	}

	@Override
	public String getTranslationKey() {
		return translationKey;
	}

	/** @param anchor the side of the window {@link #AUTO} follows */
	AlignItems toAlignItems(AnchorPosition anchor) {
		return switch (this) {
			case LEFT -> AlignItems.START;
			case CENTER -> AlignItems.CENTER;
			case RIGHT -> AlignItems.END;
			case AUTO -> switch (anchor) {
				case START -> AlignItems.START;
				case CENTER -> AlignItems.CENTER;
				case END -> AlignItems.END;
			};
		};
	}
}
