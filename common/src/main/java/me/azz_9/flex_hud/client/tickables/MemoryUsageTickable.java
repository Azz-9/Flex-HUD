package me.azz_9.flex_hud.client.tickables;

import net.minecraft.client.Minecraft;

import me.azz_9.flex_hud.CommonClass;

public class MemoryUsageTickable implements Tickable {
	// the value shown while the layout is edited, constant so that the width of the text does not change
	private static final double EDIT_LAYOUT_PERCENTAGE = 50;

	private static double usedMemoryPercentage = 0;
	private static long usedMemory = 0;
	private static long maxMemory = 0;

	static {
		TickRegistry.register(new MemoryUsageTickable());
	}

	@Override
	public void tick(Minecraft minecraft) {
		Runtime runtime = Runtime.getRuntime();
		long maxMem = runtime.maxMemory();
		long totalMem = runtime.totalMemory();
		long freeMem = runtime.freeMemory();

		usedMemory = totalMem - freeMem;
		maxMemory = maxMem;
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
