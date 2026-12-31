package me.azz_9.flex_hud.client.gui.components.config;

public interface ResetAware {
	boolean isCurrentValueDefault();

	void setToDefaultState();
}
