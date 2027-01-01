package me.azz_9.flex_hud.mixin;


import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.network.chat.Component;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collection;
import java.util.List;

import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.module.vanilla.BossBar;

@Mixin(BossHealthOverlay.class)
public abstract class BossHealthOverlayMixin {

	@Inject(method = "render", at = @At("HEAD"), cancellable = true)
	private void cancelRender(GuiGraphics graphics, CallbackInfo ci) {
		if (Modules.getInstance().bossBar.isHidden()) {
			ci.cancel();
		}
	}

	@Inject(
		method = "render",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/util/profiling/Profiler;get()Lnet/minecraft/util/profiling/ProfilerFiller;"
		)
	)
	private void beforeRender(GuiGraphics graphics, CallbackInfo ci) {
		BossBar bossBar = Modules.getInstance().bossBar;
		if (bossBar.isActive()) {
			// the height is still that of the previous frame: the number of bars is only known at the end
			bossBar.box().pushPose(graphics);
		}
	}

	@ModifyVariable(
		method = "render",
		at = @At("STORE"),
		index = 3
	)
	private int modifyScreenWidth(int screenWidth) {
		if (Modules.getInstance().bossBar.isActive()) {
			return Modules.getInstance().bossBar.box().getWidth();
		}
		return screenWidth;
	}

	@WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)I"))
	private int updateBossBarHeight(GuiGraphics graphics, Font font, Component text, int x, int y, int color, Operation<Integer> original) {
		// the name of a bar is drawn one line above it
		Modules.getInstance().bossBar.fitLastBar(y + font.lineHeight);
		return original.call(graphics, font, text, x, y, color);
	}

	@Inject(
		method = "render",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/util/profiling/ProfilerFiller;pop()V"
		)
	)
	private void afterRender(GuiGraphics graphics, CallbackInfo ci) {
		if (Modules.getInstance().bossBar.isActive()) {
			graphics.pose().popPose();
		}
	}

	// the example of the layout editor
	@ModifyExpressionValue(
		method = "render",
		at = @At(
			value = "INVOKE",
			target = "Ljava/util/Map;isEmpty()Z"
		)
	)
	private boolean modifyIsEmpty(boolean original) {
		if (Modules.getInstance().bossBar.isExample()) {
			return false;
		}
		return original;
	}

	@ModifyExpressionValue(
		method = "render",
		at = @At(
			value = "INVOKE",
			target = "Ljava/util/Map;values()Ljava/util/Collection;"
		)
	)
	private Collection<LerpingBossEvent> modifyEvents(Collection<LerpingBossEvent> original) {
		if (Modules.getInstance().bossBar.isExample()) {
			return List.of(Modules.getInstance().bossBar.example());
		}

		return original;
	}
}
