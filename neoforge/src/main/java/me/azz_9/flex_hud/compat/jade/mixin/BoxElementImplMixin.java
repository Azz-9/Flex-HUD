package me.azz_9.flex_hud.compat.jade.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.client.renderer.Rect2i;
import net.minecraft.util.Mth;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.module.hud.VanillaBox;
import me.azz_9.flex_hud.module.vanilla.BossBar;
import snownee.jade.impl.ui.BoxElementImpl;

@Mixin(BoxElementImpl.class)
public abstract class BoxElementImplMixin {

	@ModifyExpressionValue(
		method = "updateExpectedRect",
		at = @At(
			value = "INVOKE",
			target = "Lsnownee/jade/util/ClientProxy;getBossBarRect()Lnet/minecraft/client/renderer/Rect2i;"
		)
	)
	private Rect2i modifyBossBarRect(Rect2i original) {
		BossBar bossBar = Modules.getInstance().bossBar;
		// Jade returns null when there is no boss bar on screen, keep it that way so Jade does not push down for nothing
		if (original == null || !bossBar.isActive()) {
			return original;
		}

		if (bossBar.isHidden()) {
			return new Rect2i(0, 0, 0, 0);
		}

		VanillaBox box = bossBar.box();
		return new Rect2i(
			box.getRoundedX(),
			box.getRoundedY(),
			Mth.ceil(box.getWidth() * box.getScale()),
			Mth.ceil(box.getHeight() * box.getScale())
		);
	}

	@WrapOperation(
		method = "updateExpectedRect",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/Rect2i;getHeight()I",
			ordinal = 1
		)
	)
	private int fixPushDownY(Rect2i rect, Operation<Integer> original) {
		int height = original.call(rect);
		return Modules.getInstance().bossBar.isActive() ? height + rect.getY() : height;
	}
}
