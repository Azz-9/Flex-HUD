package me.azz_9.flex_hud.client.tickables;

import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;

import me.azz_9.flex_hud.Constants;
import me.azz_9.flex_hud.client.debug.PerfTester;

public class TickRegistry {
	private static final List<Tickable> tickables = new ArrayList<>();

	public static void register(Tickable tickable) {
		tickables.add(tickable);
	}

	public static void tickAll(Minecraft minecraft) {
		for (Tickable tickable : tickables) {
			if (tickable.shouldTick())
				if (Constants.DEBUG) {
					PerfTester.testTick(
							tickable.getClass().getSimpleName(),
							() -> tickable.tick(minecraft)
					);
				} else {
					tickable.tick(minecraft);
				}
		}
	}
}
