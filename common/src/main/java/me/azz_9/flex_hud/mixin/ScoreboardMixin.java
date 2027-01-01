package me.azz_9.flex_hud.mixin;


import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.world.scores.Objective;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import me.azz_9.flex_hud.client.modules.Modules;

/** The rest is in the mixins of each loader: the local variables and the lambda are not the same. */
@Mixin(Gui.class)
public abstract class ScoreboardMixin {

	@Inject(method = "renderScoreboardSidebar", at = @At("HEAD"), cancellable = true)
	private void renderScoreboardSidebar(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		if (Modules.getInstance().scoreboard.isHidden()) {
			ci.cancel();
		}
	}

	@ModifyVariable(
		method = "renderScoreboardSidebar",
		at = @At("STORE"),
		index = 6
	)
	private Objective modifyDisplayedObjective(Objective displayObjective) {
		if (Modules.getInstance().scoreboard.isExample()) {
			return Modules.getInstance().scoreboard.example();
		}
		return displayObjective;
	}

	@WrapWithCondition(
		method = "displayScoreboardSidebar",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V"
		)
	)
	private boolean conditionBackground(GuiGraphics instance, int x0, int y0, int x1, int y1, int col) {
		return !Modules.getInstance().scoreboard.isActive() || ARGB.alpha(col) != 0;
	}

	@WrapOperation(
		method = "displayScoreboardSidebar",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)I"
		)
	)
	private int textShadow(GuiGraphics instance, Font font, Component str, int x, int y, int color, boolean dropShadow, Operation<Integer> original) {
		if (Modules.getInstance().scoreboard.isActive()) {
			return original.call(instance, font, str, x, y, color, Modules.getInstance().scoreboard.hasShadow());
		} else {
			return original.call(instance, font, str, x, y, color, dropShadow);
		}
	}

	@Inject(method = "displayScoreboardSidebar", at = @At("RETURN"))
	private void popMatrix(GuiGraphics graphics, Objective objective, CallbackInfo ci) {
		if (Modules.getInstance().scoreboard.isActive()) {
			graphics.pose().popPose();
		}
	}
}
