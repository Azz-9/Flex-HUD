package me.azz_9.flex_hud.client.tickables;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

/** How far the player moved during the last tick: the game only knows it since 1.21.11. */
public class SpeedTickable implements Tickable {
	private static @Nullable Vec3 previousPosition;
	private static Vec3 speed = Vec3.ZERO;

	@Override
	public void tick(Minecraft minecraft) {
		LocalPlayer player = minecraft.player;
		if (player == null) {
			previousPosition = null;
			speed = Vec3.ZERO;
			return;
		}

		Vec3 position = player.position();
		if (previousPosition != null) speed = position.subtract(previousPosition);
		previousPosition = position;
	}

	public static Vec3 getSpeed() {
		return speed;
	}
}
