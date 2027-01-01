package me.azz_9.flex_hud.module.other;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.net.URI;
import java.util.List;

import me.azz_9.flex_hud.client.config.Configurable;
import me.azz_9.flex_hud.screen.MovedModuleScreen;
import me.azz_9.flex_hud.screen.MovedModuleScreen.Link;

/** It has become another mod: what is left of it says where to find it. */
public final class DurabilityPing implements Configurable {

	private static final Link MODRINTH = new Link("Modrinth", URI.create("https://modrinth.com/mod/durability-alert-azz_9"));
	private static final Link CURSEFORGE = new Link("CurseForge", URI.create("https://www.curseforge.com/minecraft/mc-mods/durabilityalert"));

	@Override
	public String getID() {
		return "durability_ping";
	}

	@Override
	public Component getName() {
		return Component.translatable("flex_hud.durability_ping");
	}

	@Override
	public boolean isEnabled() {
		return false;
	}

	@Override
	public Screen getConfigScreen(Screen parent) {
		Component message = Component.translatable("flex_hud.durability_ping.config_screen_message", MODRINTH.name(), CURSEFORGE.name());
		return new MovedModuleScreen(getName(), parent, message, List.of(MODRINTH, CURSEFORGE));
	}
}
