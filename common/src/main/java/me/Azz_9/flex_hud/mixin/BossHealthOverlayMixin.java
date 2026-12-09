package me.Azz_9.flex_hud.mixin;

import static me.Azz_9.flex_hud.CommonClass.MINECRAFT;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.LerpingBossEvent;

import org.joml.Matrix3x2fStack;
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

	@Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
	private void cancelRender(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		BossBar bossBar = Modules.getInstance().bossBar;
		// keep the previous frame's height: the position depends on it for center/end anchors
		flex_hud$previousHeight = bossBar.getHeight();
		bossBar.setHeight(0);
		if (Modules.getInstance().isEnabled.getValue()
				&& bossBar.enabled.getValue()
				&& (!bossBar.showBossBar.getValue()
				|| bossBar.hideInF3.getValue() && MINECRAFT.debugEntries.isOverlayVisible())) {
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
		if (Modules.getInstance().isEnabled.getValue() && bossBar.enabled.getValue()) {
			Matrix3x2fStack matrices = graphics.pose();
			matrices.pushMatrix();
			int currentHeight = bossBar.getHeight();
			bossBar.setHeight(flex_hud$previousHeight);
			matrices.translate(bossBar.getRoundedX(), bossBar.getRoundedY());
			bossBar.setHeight(currentHeight);
			matrices.scale(bossBar.getScale());
		}
	}

	@ModifyVariable(
			method = "extractRenderState",
			at = @At("STORE"),
			name = "screenWidth"
	)
	private int modifyScreenWidth(int screenWidth) {
		if (Modules.getInstance().isEnabled.getValue() && Modules.getInstance().bossBar.enabled.getValue()) {
			return Modules.getInstance().bossBar.getWidth();
		}
		return screenWidth;
	}

	@Inject(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)V"))
	private void updateBossBarHeight(GuiGraphicsExtractor graphics, CallbackInfo ci, @Local(name = "yOffset") int yOffset) {
		Modules.getInstance().bossBar.setHeight(yOffset + BossBar.BOSS_BAR_GAP);
	}

	@Inject(
			method = "extractRenderState",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/util/profiling/ProfilerFiller;pop()V"
			)
	)
	private void afterRender(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		if (Modules.getInstance().isEnabled.getValue() && Modules.getInstance().bossBar.enabled.getValue()) {
			graphics.pose().popMatrix();
		}
	}

	// placeholder
	@ModifyExpressionValue(
			method = "extractRenderState",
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
			method = "extractRenderState",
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
