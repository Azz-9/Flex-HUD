package me.azz_9.flex_hud.mixin;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.entity.player.Player;

import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.client.modules.hud.vanilla.Hotbar;

@Mixin(Hud.class)
public abstract class HotbarMixin {

	// extractHotbarAndDecorations doesn't exist on NeoForge, which splits it into layers
	@WrapMethod(method = "extractItemHotbar")
	private void wrapItemHotbar(GuiGraphicsExtractor graphics, Operation<Void> original) {
		Hotbar hotbar = Modules.getInstance().hotbar;
		if (!Modules.getInstance().isEnabled.getValue() || !hotbar.enabled.getValue()) {
			original.call(graphics);
			return;
		}

		if (!hotbar.showHotbar.getValue() || hotbar.shouldNotRender()) {
			return;
		}

		Matrix3x2fStack matrices = graphics.pose();
		matrices.pushMatrix();
		matrices.translate(hotbar.getRoundedX(), hotbar.getRoundedY());
		matrices.scale(hotbar.getScale());

		// move the top left corner of the vanilla hotbar to the origin
		matrices.pushMatrix();
		matrices.translate(
				Hotbar.HOTBAR_WIDTH / 2 - graphics.guiWidth() / 2,
				Hotbar.HOTBAR_HEIGHT - graphics.guiHeight()
		);
		original.call(graphics);
		matrices.popMatrix();

		// like the vanilla hotbar, nothing is drawn when the camera isn't a player
		if (MINECRAFT.getCameraEntity() instanceof Player) {
			hotbar.renderKeybinds(graphics);
		}

		matrices.popMatrix();
	}
}
