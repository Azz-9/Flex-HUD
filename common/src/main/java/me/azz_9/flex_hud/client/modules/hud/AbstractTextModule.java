package me.azz_9.flex_hud.client.modules.hud;

import net.minecraft.util.ARGB;

import me.azz_9.flex_hud.client.config.ConfigRegistry;
import me.azz_9.flex_hud.client.config.option.ConfigBoolean;
import me.azz_9.flex_hud.client.config.option.ConfigInteger;
import me.azz_9.flex_hud.client.tickables.ChromaColorTickable;

public abstract class AbstractTextModule extends AbstractBackgroundModule {

	public ConfigBoolean shadow = new ConfigBoolean(true, "flex_hud.global.config.text_shadow");
	public ConfigBoolean chromaColor = new ConfigBoolean(false, "flex_hud.global.config.chroma_text_color");
	public ConfigInteger color = new ConfigInteger(0xffffff, "flex_hud.global.config.text_color");

	public AbstractTextModule(String id, double defaultOffsetX, double defaultOffsetY, AnchorPosition defaultAnchorX, AnchorPosition defaultAnchorY) {
		super(id, defaultOffsetX, defaultOffsetY, defaultAnchorX, defaultAnchorY);

		ConfigRegistry.register(getID(), "shadow", shadow);
		ConfigRegistry.register(getID(), "chroma_color", chromaColor);
		ConfigRegistry.register(getID(), "color", color);
	}

	public int getColor() {
		if (chromaColor.getValue()) {
			return ChromaColorTickable.getColor();
		}
		return ARGB.color(255, color.getValue());
	}
}
