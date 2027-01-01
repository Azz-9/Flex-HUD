package me.azz_9.flex_hud.mixin;

import net.minecraft.client.ClientClockManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.module.other.TimeChanger;

@Mixin(ClientClockManager.ClientClockInstance.class)
public abstract class ClientClockManagerMixin {

	@Inject(method = "totalTicks", at = @At("RETURN"), cancellable = true)
	private void getTotalTicks(CallbackInfoReturnable<Long> cir) {
		TimeChanger timeChanger = Modules.getInstance().timeChanger;
		if (timeChanger.isActive()) cir.setReturnValue(timeChanger.time());
	}
}
