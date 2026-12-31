package me.azz_9.flex_hud.client.tickables;

import com.sun.management.OperatingSystemMXBean;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Util;

import java.lang.management.ManagementFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import me.azz_9.flex_hud.CommonClass;
import me.azz_9.flex_hud.FlexHudLogger;
import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.client.modules.customModules.Variables;
import me.azz_9.flex_hud.client.modules.hud.custom.CpuUsage;

public class CpuUsageTickable implements Tickable {
	public static final String SYSTEM_VARIABLE_KEY = "pc.cpu_usage";
	public static final String PROCESS_VARIABLE_KEY = "pc.process_cpu_usage";

	private static final int SAMPLE_PERIOD_TICKS = 20;
	private static final long MAX_PROCESS_SAMPLE_NANOS = TimeUnit.SECONDS.toNanos(5);
	// the value shown while the layout is edited, constant so that the width of the text does not change
	private static final double EDIT_LAYOUT_PERCENTAGE = 50;

	private static final AtomicBoolean sampling = new AtomicBoolean(false);
	private static volatile double systemCpuUsagePercentage = 0;
	private static volatile double processCpuUsagePercentage = 0;
	private static volatile boolean unavailable = false;

	// only accessed while sampling
	private static long lastProcessCpuTime = -1;
	private static long lastProcessSampleNanos;

	private int ticksUntilNextSample = 0;

	static {
		TickRegistry.register(new CpuUsageTickable());
	}

	@Override
	public boolean shouldTick() {
		return !unavailable && (isSystemUsageNeeded() || isProcessUsageNeeded());
	}

	private static boolean isSystemUsageNeeded() {
		return isDisplayedByModule(CpuUsage.CpuSource.SYSTEM) || Variables.isUsed(SYSTEM_VARIABLE_KEY);
	}

	private static boolean isProcessUsageNeeded() {
		return isDisplayedByModule(CpuUsage.CpuSource.MINECRAFT) || Variables.isUsed(PROCESS_VARIABLE_KEY);
	}

	private static boolean isDisplayedByModule(CpuUsage.CpuSource source) {
		CpuUsage module = Modules.getInstance().cpuUsage;
		return module.isEnabled() && module.source.getValue() == source;
	}

	@Override
	public void tick(Minecraft minecraft) {
		if (ticksUntilNextSample-- > 0) {
			return;
		}
		ticksUntilNextSample = SAMPLE_PERIOD_TICKS - 1;

		// the first read can take several hundred milliseconds, so it must never run on the client thread
		if (sampling.compareAndSet(false, true)) {
			boolean sampleSystem = isSystemUsageNeeded();
			boolean sampleProcess = isProcessUsageNeeded();
			Util.nonCriticalIoPool().execute(() -> sample(sampleSystem, sampleProcess));
		}
	}

	private static void sample(boolean sampleSystem, boolean sampleProcess) {
		try {
			OperatingSystemMXBean operatingSystem = ManagementFactory.getPlatformMXBean(OperatingSystemMXBean.class);
			if (sampleSystem) {
				sampleSystemUsage(operatingSystem);
			}
			if (sampleProcess) {
				sampleProcessUsage(operatingSystem);
			}
		} catch (RuntimeException | LinkageError e) {
			// some JVMs do not provide the com.sun.management extensions
			unavailable = true;
			FlexHudLogger.warn("CPU usage is not available: {}", e.toString());
		} finally {
			sampling.set(false);
		}
	}

	private static void sampleSystemUsage(OperatingSystemMXBean operatingSystem) {
		double load = operatingSystem.getCpuLoad();
		// negative when the load is not available yet
		if (load >= 0) {
			systemCpuUsagePercentage = Math.min(load, 1) * 100;
		}
	}

	// getProcessCpuLoad gives the same result but takes around 30ms on Windows
	private static void sampleProcessUsage(OperatingSystemMXBean operatingSystem) {
		long processCpuTime = operatingSystem.getProcessCpuTime();
		long now = System.nanoTime();
		long elapsed = now - lastProcessSampleNanos;

		// after a pause in the measures, the previous one is too old and only a new reference is taken
		if (processCpuTime >= 0 && lastProcessCpuTime >= 0 && elapsed > 0 && elapsed <= MAX_PROCESS_SAMPLE_NANOS) {
			double load = (double) (processCpuTime - lastProcessCpuTime) / elapsed / operatingSystem.getAvailableProcessors();
			processCpuUsagePercentage = Math.clamp(load, 0, 1) * 100;
		}

		lastProcessCpuTime = processCpuTime;
		lastProcessSampleNanos = now;
	}

	/**
	 * @return the CPU usage of the whole system, between 0 and 100
	 */
	public static double getSystemCpuUsagePercentage() {
		return CommonClass.isEditingLayout ? EDIT_LAYOUT_PERCENTAGE : systemCpuUsagePercentage;
	}

	/**
	 * @return the CPU usage of the game only, between 0 and 100, 100 being all the cores fully used
	 */
	public static double getProcessCpuUsagePercentage() {
		return CommonClass.isEditingLayout ? EDIT_LAYOUT_PERCENTAGE : processCpuUsagePercentage;
	}
}
