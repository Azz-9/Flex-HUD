package me.azz_9.flex_hud.module;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import me.azz_9.flex_hud.client.config.Configurable;
import me.azz_9.flex_hud.client.config.FlexHudConfig;
import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.screen.ModuleConfigScreen;
import me.azz_9.flex_lib.config.ConfigEntry;
import me.azz_9.flex_lib.config.ConfigGroup;

/**
 * Something the player can turn on, with its options: a group of the config file, that has the name of its id, and a
 * config screen.
 */
public abstract class Module implements Configurable {

	private String id;
	private final ConfigGroup config;
	private final ConfigEntry<Boolean> enabled;

	protected Module(String id, boolean enabledByDefault) {
		this.id = id;
		this.config = FlexHudConfig.FILE.group(id);
		this.enabled = config.boolEntry("enabled", enabledByDefault);
	}

	@Override
	public final String getID() {
		return id;
	}

	/** Gives the module another id, for those the player names. Its options keep their values. */
	protected final void rename(String newId) {
		config.rename(newId);
		id = newId;
	}

	@Override
	public Component getName() {
		return Component.translatable("flex_hud." + id);
	}

	/** Where the module declares its options. */
	protected final ConfigGroup config() {
		return config;
	}

	/** The translation key of an option of this module. */
	protected final String label(String option) {
		return "flex_hud." + id + ".config." + option;
	}

	/** The label of the option that turns the module on. */
	protected String enabledLabel() {
		return label("enable");
	}

	@Override
	public boolean isEnabled() {
		return enabled.value();
	}

	/** Whether the player turned on both the mod and this module, even if the module has nothing to show. */
	public final boolean isActive() {
		return Modules.getInstance().isEnabled.getValue() && enabled.value();
	}

	/** Adds the options of the config screen, after the one that turns the module on. */
	protected abstract void addOptions(ModuleOptions options);

	@Override
	public final Screen getConfigScreen(Screen parent) {
		ModuleOptions options = new ModuleOptions(enabled, enabledLabel());
		addOptions(options);
		return new ModuleConfigScreen(getName(), parent, options);
	}
}
