package me.azz_9.flex_hud.client.tickables;

import net.minecraft.client.Minecraft;

import me.azz_9.flex_hud.CommonClass;
import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.client.modules.customModules.Variables;

public class GpuUsageTickable implements Tickable {
	public static final String VARIABLE_KEY = "pc.gpu_usage";

	private static final int SAMPLES_PER_UPDATE = 10;
	// the value shown while the layout is edited, constant so that the width of the text does not change
	private static final double EDIT_LAYOUT_PERCENTAGE = 50;

	private static boolean measuring = false;
	private static double gpuUsagePercentage = 0;

	private double samplesSum = 0;
	private int samplesCount = 0;

	static {
		TickRegistry.register(new GpuUsageTickable());
	}

	@Override
	public void tick(Minecraft minecraft) {
		boolean wasMeasuring = measuring;
		measuring = Modules.getInstance().gpuUsage.isEnabled() || Variables.isUsed(VARIABLE_KEY);
		if (!measuring || !wasMeasuring) {
			samplesSum = 0;
			samplesCount = 0;
			return;
		}

		// not a finite number until vanilla has measured a first frame
		double gpuUtilization = minecraft.getGpuUtilization();
		if (!Double.isFinite(gpuUtilization)) {
			return;
		}

		// the value changes every frame, average it to keep it readable
		samplesSum += Math.clamp(gpuUtilization, 0, 100);
		if (++samplesCount >= SAMPLES_PER_UPDATE) {
			gpuUsagePercentage = samplesSum / samplesCount;
			samplesSum = 0;
			samplesCount = 0;
		}
	}

	/**
	 * Vanilla only measures the GPU utilization when its debug entry is displayed, see MinecraftMixin
	 */
	public static boolean isMeasuring() {
		return measuring && Modules.getInstance().isEnabled.getValue();
	}

	/**
	 * @return the share of the frame time during which the GPU was busy rendering the game, between 0 and 100
	 */
	public static double getGpuUsagePercentage() {
		return CommonClass.isEditingLayout ? EDIT_LAYOUT_PERCENTAGE : gpuUsagePercentage;
	}
}
