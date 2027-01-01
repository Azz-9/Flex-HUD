package me.azz_9.flex_hud.client.tickables;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ARGB;

import java.awt.*;

import me.azz_9.flex_hud.CommonClass;

public class ChromaColorTickable implements Tickable {
	private static int color;
	private static final int CYCLE_DURATION = 4000;

	public static int getColor() {
		return color;
	}

	public void tick(Minecraft minecraft) {
		long elapsedTime = System.currentTimeMillis() - CommonClass.getLaunchTime();

		// from 0 to 1, for 0° to 360°
		float hue = (elapsedTime % CYCLE_DURATION) / (float) CYCLE_DURATION;
		color = ARGB.color(0xff, Color.HSBtoRGB(hue, 1.0f, 1.0f));
	}
}
