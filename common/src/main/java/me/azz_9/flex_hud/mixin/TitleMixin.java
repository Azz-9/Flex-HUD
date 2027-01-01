package me.azz_9.flex_hud.mixin;


import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.module.hud.VanillaBox;
import me.azz_9.flex_hud.module.vanilla.Titles;

@Mixin(Gui.class)
public abstract class TitleMixin {

	@Shadow
	private @Nullable Component title;
	@Shadow
	private @Nullable Component subtitle;
	@Shadow
	private int titleTime;
	@Shadow
	private int titleFadeInTime;
	@Shadow
	private int titleStayTime;
	@Shadow
	private int titleFadeOutTime;

	@Shadow
	public abstract Font getFont();

	@Unique
	private @Nullable TitleState flex_hud$savedTitleState;

	// title
	@ModifyArgs(
		method = "extractTitle",
		at = @At(
			value = "INVOKE",
			target = "Lorg/joml/Matrix3x2fStack;translate(FF)Lorg/joml/Matrix3x2f;",
			ordinal = 0
		)
	)
	private void removeVanillaTranslation(Args args) {
		if (Modules.getInstance().titles.isActive()) {
			args.set(0, 0.0F);
			args.set(1, 0.0F);
		}
	}

	@ModifyArgs(
		method = "extractTitle",
		at = @At(
			value = "INVOKE",
			target = "Lorg/joml/Matrix3x2fStack;scale(FF)Lorg/joml/Matrix3x2f;",
			ordinal = 0
		)
	)
	private void scaleAndTranslateTitle(Args args, GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		Titles titles = Modules.getInstance().titles;

		if (!titles.isActive()) {
			return;
		}

		float vanillaScaleX = args.get(0);
		float vanillaScaleY = args.get(1);

		VanillaBox box = titles.titleBox();
		if (title != null) {
			box.setSize(Math.round(getFont().width(title) * vanillaScaleX), Math.round(getFont().lineHeight * vanillaScaleY));
		} else {
			box.setSize(0, 0);
		}

		graphics.pose().translate(box.getRoundedX(), box.getRoundedY());
		args.set(0, vanillaScaleX * box.getScale());
		args.set(1, vanillaScaleY * box.getScale());
	}

	@WrapOperation(
		method = "extractTitle",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;textWithBackdrop(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIII)V",
			ordinal = 0
		)
	)
	private void modifyTitle(
		GuiGraphicsExtractor instance,
		Font font,
		Component str,
		int textX,
		int textY,
		int textWidth,
		int textColor,
		Operation<Void> original,
		@Local(name = "alpha") int alpha
	) {
		Titles titles = Modules.getInstance().titles;
		if (titles.isActive()) {
			if (titles.showsTitle()) {
				titles.renderText(instance, font, str, textWidth, alpha);
			}
		} else {
			original.call(instance, font, str, textX, textY, textWidth, textColor);
		}
	}

	// subtitle

	@ModifyArgs(
		method = "extractTitle",
		at = @At(
			value = "INVOKE",
			target = "Lorg/joml/Matrix3x2fStack;scale(FF)Lorg/joml/Matrix3x2f;",
			ordinal = 1
		)
	)
	private void scaleAndTranslateSubtitle(Args args, GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		Titles titles = Modules.getInstance().titles;

		if (!titles.isActive()) {
			return;
		}

		float vanillaScaleX = args.get(0);
		float vanillaScaleY = args.get(1);

		VanillaBox box = titles.subtitleBox();
		if (subtitle != null) {
			box.setSize(Math.round(getFont().width(subtitle) * vanillaScaleX), Math.round(getFont().lineHeight * vanillaScaleY));
		} else {
			box.setSize(0, 0);
		}

		graphics.pose().translate(box.getRoundedX(), box.getRoundedY());
		args.set(0, vanillaScaleX * box.getScale());
		args.set(1, vanillaScaleY * box.getScale());
	}

	@WrapOperation(
		method = "extractTitle",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;textWithBackdrop(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIII)V",
			ordinal = 1
		)
	)
	private void modifySubtitle(
		GuiGraphicsExtractor instance,
		Font font,
		Component str,
		int textX,
		int textY,
		int textWidth,
		int textColor,
		Operation<Void> original,
		@Local(name = "alpha") int alpha
	) {
		Titles titles = Modules.getInstance().titles;
		if (titles.isActive()) {
			if (titles.showsSubtitle()) {
				titles.renderText(instance, font, str, textWidth, alpha);
			}
		} else {
			original.call(instance, font, str, textX, textY, textWidth, textColor);
		}
	}

	// the example of the layout editor
	@Inject(method = "extractTitle", at = @At("HEAD"), cancellable = true)
	private void beforeExtractTitle(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		Titles titles = Modules.getInstance().titles;
		if (titles.isHidden()) {
			ci.cancel();
			return;
		}

		if (titles.isExample()) {
			flex_hud$savedTitleState = new TitleState(
				title,
				subtitle,
				titleTime,
				titleFadeInTime,
				titleStayTime,
				titleFadeOutTime
			);

			title = Titles.EXAMPLE_TITLE;
			subtitle = Titles.EXAMPLE_SUBTITLE;

			titleFadeInTime = 0;
			titleStayTime = Integer.MAX_VALUE;
			titleFadeOutTime = 0;
			titleTime = Integer.MAX_VALUE;
		}
	}

	@Inject(method = "extractTitle", at = @At("RETURN"))
	private void restoreRealTitle(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		if (flex_hud$savedTitleState == null) {
			return;
		}

		title = flex_hud$savedTitleState.title();
		subtitle = flex_hud$savedTitleState.subtitle();
		titleTime = flex_hud$savedTitleState.titleTime();
		titleFadeInTime = flex_hud$savedTitleState.fadeInTime();
		titleStayTime = flex_hud$savedTitleState.stayTime();
		titleFadeOutTime = flex_hud$savedTitleState.fadeOutTime();

		flex_hud$savedTitleState = null;
	}

	@Unique
	private record TitleState(
		@Nullable Component title,
		@Nullable Component subtitle,
		int titleTime,
		int fadeInTime,
		int stayTime,
		int fadeOutTime
	) {
	}
}
