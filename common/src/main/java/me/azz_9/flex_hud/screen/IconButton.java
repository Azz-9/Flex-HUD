package me.azz_9.flex_hud.screen;

import net.minecraft.resources.Identifier;

import me.azz_9.flex_lib.client.component.button.FlexButton;
import me.azz_9.flex_lib.client.component.image.SpriteImg;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Length;

/** A square button with an icon, that can change. */
final class IconButton extends FlexButton {

	static final int SIZE = 20;
	private static final int ICON_SIZE = 14;

	private final SpriteImg icon;

	IconButton(Identifier sprite) {
		icon = new SpriteImg(sprite);
		icon.declaredStyle()
				.set(StyleProperties.WIDTH, Length.px(ICON_SIZE))
				.set(StyleProperties.HEIGHT, Length.px(ICON_SIZE))
				.set(StyleProperties.FLEX_SHRINK, 0f)
				.set(StyleProperties.POINTER_EVENTS, false);
		add(icon);
		declaredStyle()
				.set(StyleProperties.WIDTH, Length.px(SIZE))
				.set(StyleProperties.FLEX_SHRINK, 0f);
	}

	void setSprite(Identifier sprite) {
		icon.setSprite(sprite);
	}
}
