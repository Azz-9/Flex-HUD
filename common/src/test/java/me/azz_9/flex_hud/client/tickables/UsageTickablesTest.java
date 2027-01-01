package me.azz_9.flex_hud.client.tickables;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import me.azz_9.flex_hud.CommonClass;

public class UsageTickablesTest {

	@BeforeEach
	void startEditingLayout() {
		CommonClass.isEditingLayout = true;
	}

	@AfterEach
	void stopEditingLayout() {
		CommonClass.isEditingLayout = false;
	}

	@Test
	void usagesAreConstantWhileEditingTheLayout() {
		assertEquals(50, CpuUsageTickable.getSystemCpuUsagePercentage());
		assertEquals(50, CpuUsageTickable.getProcessCpuUsagePercentage());
		assertEquals(50, GpuUsageTickable.getGpuUsagePercentage());
		assertEquals(50, MemoryUsageTickable.getUsedMemoryPercentage());
		assertEquals(MemoryUsageTickable.getMaxMemory() / 2, MemoryUsageTickable.getUsedMemory());
	}
}
