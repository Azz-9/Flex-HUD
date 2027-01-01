package me.azz_9.flex_hud.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.Function;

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
			target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Ljava/util/function/Function;Lnet/minecraft/resources/ResourceLocation;IIII)V",
			ordinal = 0
		)
	)
	private void replaceCrosshair(
		GuiGraphics graphics,
		Function<ResourceLocation, RenderType> renderType,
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
			original.call(graphics, renderType, location, x, y, width, height);
		}
	}

	@ModifyArg(
		method = "renderCrosshair",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Ljava/util/function/Function;Lnet/minecraft/resources/ResourceLocation;IIII)V",
			ordinal = 1
		),
		index = 0
	)
	private Function<ResourceLocation, RenderType> modifyFullAttackIndicatorRenderType(Function<ResourceLocation, RenderType> original) {
		return flex_hud$getAttackIndicatorRenderType(original);
	}

	@ModifyArg(
		method = "renderCrosshair",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Ljava/util/function/Function;Lnet/minecraft/resources/ResourceLocation;IIII)V",
			ordinal = 2
		),
		index = 0
	)
	private Function<ResourceLocation, RenderType> modifyAttackIndicatorBackgroundRenderType(Function<ResourceLocation, RenderType> original) {
		return flex_hud$getAttackIndicatorRenderType(original);
	}

	@ModifyArg(
		method = "renderCrosshair",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Ljava/util/function/Function;Lnet/minecraft/resources/ResourceLocation;IIIIIIII)V"
		),
		index = 0
	)
	private Function<ResourceLocation, RenderType> modifyAttackIndicatorProgressRenderType(Function<ResourceLocation, RenderType> original) {
		return flex_hud$getAttackIndicatorRenderType(original);
	}

	@Unique
	private static Function<ResourceLocation, RenderType> flex_hud$getAttackIndicatorRenderType(Function<ResourceLocation, RenderType> original) {
		Crosshair crosshair = Modules.getInstance().crosshair;
		if (crosshair.isActive() && crosshair.isBlendingDisabled()) {
			return RenderType::guiTextured;
		}

		return original;
	}
}
