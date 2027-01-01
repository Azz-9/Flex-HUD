package me.azz_9.flex_hud.mixin;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.entity.player.Player;

import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Mixin;

import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.module.vanilla.Hotbar;

@Mixin(Hud.class)
public abstract class HotbarMixin {

	// extractHotbarAndDecorations doesn't exist on NeoForge, which splits it into layers
	@WrapMethod(method = "extractItemHotbar")
	private void wrapItemHotbar(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, Operation<Void> original) {
		Hotbar hotbar = Modules.getInstance().hotbar;
		if (!hotbar.isActive()) {
			original.call(graphics, deltaTracker);
			return;
		}

		if (hotbar.isHidden()) {
			return;
		}

		Matrix3x2fStack matrices = graphics.pose();
		hotbar.box().pushPose(graphics);

		// move the top left corner of the vanilla hotbar to the origin
		matrices.pushMatrix();
		matrices.translate(
			Hotbar.WIDTH / 2 - graphics.guiWidth() / 2,
			Hotbar.HEIGHT - graphics.guiHeight()
		);
		original.call(graphics, deltaTracker);
		matrices.popMatrix();

		// like the vanilla hotbar, nothing is drawn when the camera isn't a player
		if (MINECRAFT.getCameraEntity() instanceof Player) {
			hotbar.renderKeybinds(graphics);
		}

		matrices.popMatrix();
	}
}
