package me.azz_9.flex_hud.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import me.azz_9.flex_hud.client.modules.Modules;

@Mixin(Hud.class)
public abstract class EffectsMixin {

	// potion effect
	@Inject(method = "extractEffects", at = @At("HEAD"), cancellable = true)
	private void extractEffects(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		if (Modules.getInstance().isEnabled.getValue() && Modules.getInstance().potionEffect.enabled.getValue()) {
			ci.cancel();
		}
	}
}
