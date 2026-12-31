package me.azz_9.flex_hud.mixin;

import net.minecraft.client.gui.Hud;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import me.azz_9.flex_hud.client.modules.Modules;

@Mixin(Hud.class)
public abstract class ExperienceBarMixin {

	// always display xp bar when compass overrides the locator bar
	@Inject(method = "willPrioritizeExperienceInfo", at = @At("RETURN"), cancellable = true)
	private void willPrioritizeExperienceInfo(CallbackInfoReturnable<Boolean> cir) {
		if (Modules.getInstance().isEnabled.getValue() &&
				Modules.getInstance().compass.isEnabled() &&
				Modules.getInstance().compass.overrideLocatorBar.getValue()) {
			cir.setReturnValue(true);
		}
	}
}
