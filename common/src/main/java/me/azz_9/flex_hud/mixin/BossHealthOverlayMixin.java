package me.azz_9.flex_hud.mixin;


import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.LerpingBossEvent;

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

	@Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
	private void cancelRender(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		if (Modules.getInstance().bossBar.isHidden()) {
			ci.cancel();
		}
	}

	@Inject(
			method = "extractRenderState",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;nextStratum()V"
			)
	)
	private void beforeRender(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		BossBar bossBar = Modules.getInstance().bossBar;
		if (bossBar.isActive()) {
			// the height is still that of the previous frame: the number of bars is only known at the end
			bossBar.box().pushPose(graphics);
		}
	}

	@ModifyVariable(
			method = "extractRenderState",
			at = @At("STORE"),
			name = "screenWidth"
	)
	private int modifyScreenWidth(int screenWidth) {
		if (Modules.getInstance().bossBar.isActive()) {
			return Modules.getInstance().bossBar.box().getWidth();
		}
		return screenWidth;
	}

	@Inject(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)V"))
	private void updateBossBarHeight(GuiGraphicsExtractor graphics, CallbackInfo ci, @Local(name = "yOffset") int yOffset) {
		Modules.getInstance().bossBar.fitLastBar(yOffset);
	}

	@Inject(
			method = "extractRenderState",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/util/profiling/ProfilerFiller;pop()V"
			)
	)
	private void afterRender(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		if (Modules.getInstance().bossBar.isActive()) {
			graphics.pose().popMatrix();
		}
	}

	// the example of the layout editor
	@ModifyExpressionValue(
			method = "extractRenderState",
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
			method = "extractRenderState",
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
