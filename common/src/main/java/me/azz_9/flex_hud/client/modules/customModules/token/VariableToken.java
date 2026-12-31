package me.azz_9.flex_hud.client.modules.customModules.token;


import java.util.List;
import java.util.function.Function;

import me.azz_9.flex_hud.client.modules.customModules.Variable;
import me.azz_9.flex_hud.client.modules.customModules.modifiers.Modifiers;

record VariableToken<T>(Variable<T> variable, List<Modifiers.ResolvedModifier<?, ?>> modifiers,
                        Function<T, String> formatter) implements Token {

	VariableToken(Variable<T> variable, List<Modifiers.ResolvedModifier<?, ?>> modifiers) {
		this(variable, modifiers, Modifiers.formatterFromModifiers(modifiers));
	}

	@Override
	public String getString() {
		return formatter.apply(variable.getValue());
	}
}
