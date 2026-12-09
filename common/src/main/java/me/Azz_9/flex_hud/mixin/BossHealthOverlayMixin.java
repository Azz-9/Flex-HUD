package me.Azz_9.flex_hud.mixin;

import static me.Azz_9.flex_hud.CommonClass.MINECRAFT;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.network.chat.Component;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collection;
import java.util.List;

import me.Azz_9.flex_hud.CommonClass;
import me.Azz_9.flex_hud.client.modules.Modules;
import me.Azz_9.flex_hud.client.modules.hud.vanilla.BossBar;

@Mixin(BossHealthOverlay.class)
public abstract class BossHealthOverlayMixin {

	@Unique
	private int flex_hud$previousHeight;

	@Inject(method = "render", at = @At("HEAD"), cancellable = true)
	private void cancelRender(GuiGraphics graphics, CallbackInfo ci) {
		BossBar bossBar = Modules.getInstance().bossBar;
		// keep the previous frame's height: the position depends on it for center/end anchors
		flex_hud$previousHeight = bossBar.getHeight();
		bossBar.setHeight(0);
		if (Modules.getInstance().isEnabled.getValue()
				&& bossBar.enabled.getValue()
				&& (!bossBar.showBossBar.getValue()
				|| bossBar.hideInF3.getValue() && MINECRAFT.getDebugOverlay().showDebugScreen())) {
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
		if (Modules.getInstance().isEnabled.getValue() && bossBar.enabled.getValue()) {
			PoseStack matrices = graphics.pose();
			matrices.pushPose();
			int currentHeight = bossBar.getHeight();
			bossBar.setHeight(flex_hud$previousHeight);
			matrices.translate(bossBar.getRoundedX(), bossBar.getRoundedY(), 0);
			bossBar.setHeight(currentHeight);
			matrices.scale(bossBar.getScale(), bossBar.getScale(), 1);
		}
	}

	@ModifyVariable(
			method = "render",
			at = @At("STORE"),
			index = 3
	)
	private int modifyScreenWidth(int screenWidth) {
		if (Modules.getInstance().isEnabled.getValue() && Modules.getInstance().bossBar.enabled.getValue()) {
			return Modules.getInstance().bossBar.getWidth();
		}
		return screenWidth;
	}

	@WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)I"))
	private int updateBossBarHeight(GuiGraphics graphics, Font font, Component text, int x, int y, int color, Operation<Integer> original) {
		int yOffset = y + 9;
		Modules.getInstance().bossBar.setHeight(yOffset + BossBar.BOSS_BAR_GAP);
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
		if (Modules.getInstance().isEnabled.getValue() && Modules.getInstance().bossBar.enabled.getValue()) {
			graphics.pose().popPose();
		}
	}

	// placeholder
	@ModifyExpressionValue(
			method = "render",
			at = @At(
					value = "INVOKE",
					target = "Ljava/util/Map;isEmpty()Z"
			)
	)
	private boolean modifyIsEmpty(boolean original) {
		if (Modules.getInstance().bossBar.shouldShowInEditLayoutScreen() && CommonClass.isEditingLayout) {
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
		if (Modules.getInstance().bossBar.shouldShowInEditLayoutScreen() && CommonClass.isEditingLayout) {
			return List.of(BossBar.placeholderEvent);
		}

		return original;
	}
}
