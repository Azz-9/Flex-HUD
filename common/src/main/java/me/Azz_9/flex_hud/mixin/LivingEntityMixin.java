package me.Azz_9.flex_hud.mixin;

import static me.Azz_9.flex_hud.CommonClass.MINECRAFT;

import net.minecraft.world.entity.LivingEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import me.Azz_9.flex_hud.client.modules.Modules;
import me.Azz_9.flex_hud.client.tickables.ReachTickable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

	// entity event 2 is broadcast by the server each time a spear charge (kinetic weapon) affects an entity
	@Inject(method = "handleEntityEvent", at = @At("HEAD"))
	private void onHandleEntityEvent(byte id, CallbackInfo ci) {
		if (id != 2 || MINECRAFT.player == null || (Object) this != MINECRAFT.player) {
			return;
		}

		if (!Modules.getInstance().isEnabled.getValue() || !Modules.getInstance().reach.enabled.getValue()) {
			return;
		}

		ReachTickable.calculateSpearReach(MINECRAFT.player, MINECRAFT.player.getUseItem().isEmpty() ? MINECRAFT.player.getMainHandItem() : MINECRAFT.player.getUseItem());
	}
}
