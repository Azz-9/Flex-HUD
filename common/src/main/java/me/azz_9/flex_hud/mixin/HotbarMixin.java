package me.azz_9.flex_hud.mixin;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;

import org.spongepowered.asm.mixin.Mixin;

import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.module.vanilla.Hotbar;

@Mixin(Gui.class)
public abstract class HotbarMixin {

	// renderHotbarAndDecorations doesn't exist on NeoForge, which splits it into layers
	@WrapMethod(method = "renderItemHotbar")
	private void wrapItemHotbar(GuiGraphics graphics, DeltaTracker deltaTracker, Operation<Void> original) {
		Hotbar hotbar = Modules.getInstance().hotbar;
		if (!hotbar.isActive()) {
			original.call(graphics, deltaTracker);
			return;
		}

		if (hotbar.isHidden()) {
			return;
		}

		PoseStack matrices = graphics.pose();
		hotbar.box().pushPose(graphics);

		// move the top left corner of the vanilla hotbar to the origin
		matrices.pushPose();
		matrices.translate(
			Hotbar.WIDTH / 2 - graphics.guiWidth() / 2,
			Hotbar.HEIGHT - graphics.guiHeight(), 0
		);
		original.call(graphics, deltaTracker);
		matrices.popPose();

		// like the vanilla hotbar, nothing is drawn when the camera isn't a player
		if (MINECRAFT.getCameraEntity() instanceof Player) {
			hotbar.renderKeybinds(graphics);
		}

		matrices.popPose();
	}
}
