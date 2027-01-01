package me.azz_9.flex_hud.module.hud.text;

import static me.azz_9.flex_hud.module.hud.AnchorPosition.START;

import com.demonwav.mcdev.annotations.Translatable;

import me.azz_9.flex_hud.client.tickables.CpuUsageTickable;
import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.LineHudModule;
import me.azz_9.flex_lib.client.ITranslatable;
import me.azz_9.flex_lib.client.config.options.EnumOption;
import me.azz_9.flex_lib.config.ConfigEntry;

/** How busy the processor is. */
public final class CpuUsage extends LineHudModule {

	private final ConfigEntry<CpuSource> source = config().enumEntry("source", CpuSource.SYSTEM);

	public CpuUsage() {
		super("cpu_usage", HudPlacement.at(75, 12, START, START));
	}

	/** Whose usage is shown. */
	public CpuSource source() {
		return source.value();
	}

	@Override
	protected String text(HudContext context) {
		double usage = switch (source.value()) {
			case SYSTEM -> CpuUsageTickable.getSystemCpuUsagePercentage();
			case MINECRAFT -> CpuUsageTickable.getProcessCpuUsagePercentage();
		};
		return "CPU: " + Math.round(usage) + "%";
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		super.addOptions(options);
		options.add(EnumOption.builder(source).label(label("source")).tooltip(CpuSource::getTooltipTranslationKey));
	}

	public enum CpuSource implements ITranslatable {
		SYSTEM("flex_hud.enum.cpu_usage.source.system"),
		MINECRAFT("flex_hud.enum.cpu_usage.source.minecraft");

		private final String translationKey;

		CpuSource(@Translatable String translationKey) {
			this.translationKey = translationKey;
		}

		@Override
		public String getTranslationKey() {
			return translationKey;
		}

		private String getTooltipTranslationKey() {
			return translationKey + ".tooltip";
		}
	}
}
