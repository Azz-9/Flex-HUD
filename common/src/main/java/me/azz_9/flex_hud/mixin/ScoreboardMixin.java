package me.azz_9.flex_hud.mixin;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.ARGB;
import net.minecraft.world.scores.Objective;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.module.hud.VanillaBox;
import me.azz_9.flex_hud.module.vanilla.Scoreboard;

@Mixin(Hud.class)
public abstract class ScoreboardMixin {

	@Unique
	private static final int flex_hud$SCOREBOARD_PADDING = 2;

	@Inject(method = "extractScoreboardSidebar", at = @At("HEAD"), cancellable = true)
	private void extractScoreboardSidebar(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		if (Modules.getInstance().scoreboard.isHidden()) {
			ci.cancel();
		}
	}

	@ModifyVariable(
		method = "extractScoreboardSidebar",
		at = @At("STORE"),
		name = "displayObjective"
	)
	private Objective modifyDisplayedObjective(Objective displayObjective) {
		if (Modules.getInstance().scoreboard.isExample()) {
			return Modules.getInstance().scoreboard.example();
		}
		return displayObjective;
	}

	@ModifyExpressionValue(
		method = "lambda$displayScoreboardSidebar$1",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/scores/PlayerScoreEntry;formatValue(Lnet/minecraft/network/chat/numbers/NumberFormat;)Lnet/minecraft/network/chat/MutableComponent;"
		)
	)
	private MutableComponent modifyScoreString(MutableComponent original) {
		if (Modules.getInstance().scoreboard.isActive()
			&& !Modules.getInstance().scoreboard.showsScore()) {
			return Component.empty();
		}
		return original;
	}

	@ModifyExpressionValue(
		method = "lambda$displayScoreboardSidebar$1",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/Font;width(Lnet/minecraft/network/chat/FormattedText;)I"
		)
	)
	private int modifyScoreWidth(int original) {
		if (Modules.getInstance().scoreboard.isActive()
			&& !Modules.getInstance().scoreboard.showsScore()) {
			return 0;
		}
		return original;
	}

	@ModifyVariable(
		method = "displayScoreboardSidebar",
		at = @At("STORE"),
		name = "headerY"
	)
	private int beforeRender(
		int headerY,
		GuiGraphicsExtractor graphics,
		Objective objective,
		@Local(name = "biggestWidth") int biggestWidth,
		@Local(name = "height") int height,
		@Local(name = "bottom") LocalIntRef bottom,
		@Local(name = "left") LocalIntRef left,
		@Local(name = "right") LocalIntRef right,
		@Local(name = "backgroundColor") LocalIntRef backgroundColor,
		@Local(name = "headerBackgroundColor") LocalIntRef headerBackgroundColor
	) {
		Scoreboard scoreboard = Modules.getInstance().scoreboard;

		if (!scoreboard.isActive()) {
			return headerY;
		}

		VanillaBox box = scoreboard.box();
		box.setSize(biggestWidth + flex_hud$SCOREBOARD_PADDING * 2, MINECRAFT.font.lineHeight + 1 + height);

		bottom.set(box.getHeight());
		left.set(flex_hud$SCOREBOARD_PADDING);
		right.set(box.getWidth());
		backgroundColor.set(scoreboard.backgroundColor());
		headerBackgroundColor.set(scoreboard.headerBackgroundColor());

		box.pushPose(graphics);

		return box.getHeight() - height;
	}

	@WrapWithCondition(
		method = "displayScoreboardSidebar",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V"
		)
	)
	private boolean conditionBackground(GuiGraphicsExtractor instance, int x0, int y0, int x1, int y1, int col) {
		return !Modules.getInstance().scoreboard.isActive() || ARGB.alpha(col) != 0;
	}

	@WrapOperation(
		method = "displayScoreboardSidebar",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)V"
		)
	)
	private void textShadow(GuiGraphicsExtractor instance, Font font, Component str, int x, int y, int color, boolean dropShadow, Operation<Void> original) {
		if (Modules.getInstance().scoreboard.isActive()) {
			original.call(instance, font, str, x, y, color, Modules.getInstance().scoreboard.hasShadow());
		} else {
			original.call(instance, font, str, x, y, color, dropShadow);
		}
	}

	@Inject(method = "displayScoreboardSidebar", at = @At("RETURN"))
	private void popMatrix(GuiGraphicsExtractor graphics, Objective objective, CallbackInfo ci) {
		if (Modules.getInstance().scoreboard.isActive()) {
			graphics.pose().popMatrix();
		}
	}
}
