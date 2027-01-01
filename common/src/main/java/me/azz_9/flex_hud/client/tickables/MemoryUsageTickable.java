package me.azz_9.flex_hud.client.tickables;

import net.minecraft.client.Minecraft;

import me.azz_9.flex_hud.CommonClass;
import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.client.modules.customModules.Variables;

public class MemoryUsageTickable implements Tickable {
	public static final String USED_VARIABLE_KEY = "pc.memory_usage";
	public static final String PERCENTAGE_VARIABLE_KEY = "pc.memory_usage_percentage";

	// the value shown while the layout is edited, constant so that the width of the text does not change
	private static final double EDIT_LAYOUT_PERCENTAGE = 50;

	private static double usedMemoryPercentage = 0;
	private static long usedMemory = 0;
	private static final long maxMemory = Runtime.getRuntime().maxMemory();

	@Override
	public boolean shouldTick() {
		return Modules.getInstance().memoryUsage.isEnabled() || Variables.isUsed(USED_VARIABLE_KEY) || Variables.isUsed(PERCENTAGE_VARIABLE_KEY);
	}

	@Override
	public void tick(Minecraft minecraft) {
		Runtime runtime = Runtime.getRuntime();
		long totalMem = runtime.totalMemory();
		long freeMem = runtime.freeMemory();

		usedMemory = totalMem - freeMem;
		usedMemoryPercentage = (double) usedMemory / maxMemory * 100;
	}

	public static double getUsedMemoryPercentage() {
		return CommonClass.isEditingLayout ? EDIT_LAYOUT_PERCENTAGE : usedMemoryPercentage;
	}

	public static long getUsedMemory() {
		return CommonClass.isEditingLayout ? (long) (maxMemory * EDIT_LAYOUT_PERCENTAGE / 100) : usedMemory;
	}

	public static long getMaxMemory() {
		return maxMemory;
	}
}
