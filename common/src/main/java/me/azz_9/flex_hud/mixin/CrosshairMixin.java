package me.azz_9.flex_hud.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.ResourceLocation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import me.azz_9.flex_hud.Constants;
import me.azz_9.flex_hud.client.debug.PerfTester;
import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.module.vanilla.Crosshair;

// applied after the default priority (1000) to wrap the other mods replacing the crosshair without calling the original:
// the MixinExtras version of NeoForge doesn't have the order parameter of WrapOperation yet
@Mixin(value = Gui.class, priority = 1100)
public abstract class CrosshairMixin {

	@WrapOperation(
		method = "renderCrosshair",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/ResourceLocation;IIII)V",
			ordinal = 0
		)
	)
	private void replaceCrosshair(
		GuiGraphics graphics,
		RenderPipeline renderPipeline,
		ResourceLocation location,
		int x,
		int y,
		int width,
		int height,
		Operation<Void> original
	) {
		Crosshair crosshair = Modules.getInstance().crosshair;

		if (crosshair.isActive()) {
			if (Constants.DEBUG) {
				PerfTester.testFrame(crosshair.getID(), () -> crosshair.render(graphics));
			} else {
				crosshair.render(graphics);
			}
		} else {
			original.call(graphics, renderPipeline, location, x, y, width, height);
		}
	}

	@ModifyArg(
		method = "renderCrosshair",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/ResourceLocation;IIII)V",
			ordinal = 1
		),
		index = 0
	)
	private RenderPipeline modifyFullAttackIndicatorPipeline(RenderPipeline original) {
		return flex_hud$getAttackIndicatorPipeline(original);
	}

	@ModifyArg(
		method = "renderCrosshair",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/ResourceLocation;IIII)V",
			ordinal = 2
		),
		index = 0
	)
	private RenderPipeline modifyAttackIndicatorBackgroundPipeline(RenderPipeline original) {
		return flex_hud$getAttackIndicatorPipeline(original);
	}

	@ModifyArg(
		method = "renderCrosshair",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/ResourceLocation;IIIIIIII)V"
		),
		index = 0
	)
	private RenderPipeline modifyAttackIndicatorProgressPipeline(RenderPipeline original) {
		return flex_hud$getAttackIndicatorPipeline(original);
	}

	@Unique
	private static RenderPipeline flex_hud$getAttackIndicatorPipeline(RenderPipeline original) {
		Crosshair crosshair = Modules.getInstance().crosshair;
		if (crosshair.isActive() && crosshair.isBlendingDisabled()) {
			return RenderPipelines.GUI_TEXTURED;
		}

		return original;
	}
}
