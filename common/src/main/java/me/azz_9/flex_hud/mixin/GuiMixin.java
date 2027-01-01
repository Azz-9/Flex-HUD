package me.azz_9.flex_hud.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import me.azz_9.flex_hud.client.modules.customModules.Variables;

@Mixin(Gui.class)
public abstract class GuiMixin {

	// trigger variables frame update on hud render
	@Inject(method = "render", at = @At("HEAD"))
	private void render(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		Variables.frame();
	}
}
