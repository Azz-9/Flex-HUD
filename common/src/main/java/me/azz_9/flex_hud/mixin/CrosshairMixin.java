package me.azz_9.flex_hud.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;

import me.azz_9.flex_hud.Constants;
import me.azz_9.flex_hud.client.debug.PerfTester;
import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.client.modules.hud.vanilla.Crosshair;

@Mixin(Hud.class)
public abstract class CrosshairMixin {

	// applied after the default order (1000) to wrap the other mods replacing this call without calling the original
	@WrapOperation(
			method = "extractCrosshair",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V",
					ordinal = 0
			),
			order = 1100
	)
	private void replaceCrosshair(
			GuiGraphicsExtractor graphics,
			GuiPipeline guiPipeline,
			Identifier location,
			int x,
			int y,
			int width,
			int height,
			Operation<Void> original
	) {
		Crosshair crosshair = Modules.getInstance().crosshair;

		if (crosshair.shouldReplaceVanillaCrosshair()) {
			if (Constants.DEBUG) {
				PerfTester.testFrame(crosshair.getID(), () -> crosshair.render(graphics));
			} else {
				crosshair.render(graphics);
			}
		} else {
			original.call(graphics, guiPipeline, location, x, y, width, height);
		}
	}

	@ModifyArg(
			method = "extractCrosshair",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V",
					ordinal = 1
			),
			index = 0
	)
	private GuiPipeline modifyFullAttackIndicatorPipeline(GuiPipeline original) {
		return flex_hud$getAttackIndicatorPipeline(original);
	}

	@ModifyArg(
			method = "extractCrosshair",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V",
					ordinal = 2
			),
			index = 0
	)
	private GuiPipeline modifyAttackIndicatorBackgroundPipeline(GuiPipeline original) {
		return flex_hud$getAttackIndicatorPipeline(original);
	}

	@ModifyArg(
			method = "extractCrosshair",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIIIIIII)V"
			),
			index = 0
	)
	private GuiPipeline modifyAttackIndicatorProgressPipeline(GuiPipeline original) {
		return flex_hud$getAttackIndicatorPipeline(original);
	}

	@Unique
	private static GuiPipeline flex_hud$getAttackIndicatorPipeline(GuiPipeline original) {
		Crosshair crosshair = Modules.getInstance().crosshair;
		if (crosshair.shouldReplaceVanillaCrosshair() && crosshair.disableBlending.getValue()) {
			return GuiPipeline.TEXTURED;
		}

		return original;
	}
}
