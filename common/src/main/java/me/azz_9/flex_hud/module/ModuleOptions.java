package me.azz_9.flex_hud.module;

import com.demonwav.mcdev.annotations.Translatable;

import me.azz_9.flex_hud.client.config.FlexHudConfig;
import me.azz_9.flex_lib.client.config.ConfigOption;
import me.azz_9.flex_lib.client.config.ConfigSession;
import me.azz_9.flex_lib.client.config.TrackableChanges;
import me.azz_9.flex_lib.client.config.gui.ConfigTab;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.config.ConfigEntry;

/**
 * The options of a module in its config screen, in the order they are shown. They act at once, so that the player sees
 * what they do on the game behind the screen, and leaving without saving undoes them.
 */
public final class ModuleOptions {

	private final ConfigSession session = new ConfigSession(FlexHudConfig.FILE);
	private final ConfigTab.Builder rows = ConfigTab.builder("");
	private final BooleanOption enabled;
	private Runnable onChange = () -> {
	};

	ModuleOptions(ConfigEntry<Boolean> enabled, @Translatable String label) {
		this.enabled = show(BooleanOption.builder(enabled).label(label));
	}

	/** Shows an option, that can only be changed while the module is on. */
	public <T, O extends ConfigOption<T>> O add(ConfigOption.Builder<T, O, ?> option) {
		option.dependsOn(enabled);
		return show(option);
	}

	private <T, O extends ConfigOption<T>> O show(ConfigOption.Builder<T, O, ?> builder) {
		O option = builder.buildLive();
		option.addWorkingValueListener(value -> onChange.run());
		session.add(option);
		rows.option(option);
		return option;
	}

	/** What to do each time an option has another value, the one that turns the module on included, and when they are undone. */
	public void onChange(Runnable action) {
		onChange = action;
	}

	/** What an option changes besides its own value, to undo with it. */
	public void track(TrackableChanges changes) {
		session.track(changes);
	}

	public ConfigSession session() {
		return session;
	}

	public ConfigTab rows() {
		return rows.build();
	}
}
