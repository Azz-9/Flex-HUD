package me.azz_9.flex_hud.client.modules.customModules.token;


sealed public interface Token permits TextToken, VariableToken {

	String getString();
}
