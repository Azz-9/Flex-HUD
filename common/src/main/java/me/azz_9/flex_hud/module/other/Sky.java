package me.azz_9.flex_hud.module.other;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;

import net.minecraft.client.Camera;

public final class Sky {

	private Sky() {
	}

	/** Shows the new time or weather at once: the game only reads them on a tick, and a config screen can pause it. */
	public static void refresh() {
		if (MINECRAFT.level == null) return;
		MINECRAFT.level.environmentAttributes().invalidateTickCache();

		Camera camera = MINECRAFT.gameRenderer.getMainCamera();
		// the first tick only moves the sun and the moon, and the color of the sky follows on the second one
		camera.attributeProbe().tick(MINECRAFT.level, camera.position());
		camera.attributeProbe().tick(MINECRAFT.level, camera.position());
	}
}
