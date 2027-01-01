package me.azz_9.flex_hud.compat.jade.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.module.hud.VanillaBox;
import me.azz_9.flex_hud.module.vanilla.BossBar;
import snownee.jade.api.ui.Rect2f;
import snownee.jade.impl.ui.BoxElementImpl;

@Mixin(BoxElementImpl.class)
public abstract class BoxElementImplMixin {

	@ModifyExpressionValue(
			method = "updateExpectedRect",
			at = @At(
					value = "INVOKE",
					target = "Lsnownee/jade/util/ClientProxy;getBossBarRect()Lsnownee/jade/api/ui/Rect2f;"
			)
	)
	private Rect2f modifyBossBarRect(Rect2f original) {
		BossBar bossBar = Modules.getInstance().bossBar;
		// Jade returns null when there is no boss bar on screen, keep it that way so Jade does not push down for nothing
		if (original == null || !bossBar.isActive()) {
			return original;
		}

		if (bossBar.isHidden()) {
			return new Rect2f();
		}

		VanillaBox box = bossBar.box();
		return new Rect2f(
				box.getRoundedX(),
				box.getRoundedY(),
				box.getWidth() * box.getScale(),
				box.getHeight() * box.getScale()
		);
	}
}
