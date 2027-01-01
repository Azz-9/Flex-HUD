package me.azz_9.flex_hud.screen.custom;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.regex.Pattern;

import me.azz_9.flex_hud.client.modules.customModules.Variable;
import me.azz_9.flex_hud.client.modules.customModules.modifiers.Modifier;
import me.azz_9.flex_hud.client.modules.customModules.modifiers.Modifiers;
import me.azz_9.flex_hud.client.modules.customModules.modifiers.Modifiers.ResolvedModifier;
import me.azz_9.flex_hud.screen.custom.ContentModel.VariableElement;

/** Which modifiers a variable can have, and what can be written in their fields. */
final class ModifierChoices {

	private static final Pattern UNSIGNED_INTEGER = Pattern.compile("\\d{0,9}");
	private static final Pattern TWO_DIGITS = Pattern.compile("\\d{0,2}");
	private static final Pattern SIGNED_INTEGER = Pattern.compile("-?\\d{0,9}");
	private static final Pattern SIGNED_INTEGER_BUT_ZERO = Pattern.compile("-?([1-9]\\d{0,8})?");
	private static final Pattern SIGNED_DECIMAL = Pattern.compile("-?\\d{0,9}(\\.\\d{0,6})?");

	private ModifierChoices() {
	}

	/** Those that can be added after the ones that the variable has. */
	static List<Modifier<?, ?>> compatibleWith(VariableElement element) {
		List<Modifier<?, ?>> compatible = new ArrayList<>();
		for (Modifier<?, ?> modifier : Modifiers.getAll()) {
			// replaced by the conditions, it is only there for the old modules
			if (modifier.key().equals("conditional")) continue;
			if (areCompatible(element.variable(), added(element, withDefaults(modifier)))) compatible.add(modifier);
		}
		return compatible;
	}

	/** Whether each modifier takes what the previous one gives. */
	static boolean areCompatible(Variable<?> variable, List<ResolvedModifier<?, ?>> modifiers) {
		Object value = variable.getValue();
		return Modifiers.compileFormatter(value == null ? String.class : value.getClass(), modifiers) != null;
	}

	static List<ResolvedModifier<?, ?>> added(VariableElement element, ResolvedModifier<?, ?> modifier) {
		List<ResolvedModifier<?, ?>> modifiers = new ArrayList<>(element.modifiers());
		modifiers.add(modifier);
		return modifiers;
	}

	static ResolvedModifier<?, ?> withDefaults(Modifier<?, ?> modifier) {
		List<String> arguments = defaultArguments(modifier);
		ResolvedModifier<?, ?> resolved = resolve(modifier, arguments);
		return resolved == null ? new ResolvedModifier<>(modifier, arguments, modifier.uiMetadata().rawFormatter().apply(arguments)) : resolved;
	}

	/** Null when the modifier does not accept the arguments. */
	static @Nullable ResolvedModifier<?, ?> resolve(Modifier<?, ?> modifier, List<String> arguments) {
		ResolvedModifier<?, ?> resolved = Modifiers.get(modifier.uiMetadata().rawFormatter().apply(arguments));
		return resolved != null && resolved.modifier().key().equals(modifier.key()) ? resolved : null;
	}

	static List<String> defaultArguments(Modifier<?, ?> modifier) {
		if (modifier.uiMetadata().editorKind() == Modifier.EditorKind.CONDITIONAL_BRANCHES)
			return List.of("if_gt", "0", "");
		return modifier.uiMetadata().parameters().stream().map(parameter -> defaultValue(modifier, parameter.kind())).toList();
	}

	private static String defaultValue(Modifier<?, ?> modifier, Modifier.ParameterKind kind) {
		return switch (kind) {
			case INTEGER -> "0";
			case DECIMAL -> isDivision(modifier) ? "1" : "0";
			case CHARACTER -> " ";
			case TEXT, CONDITIONAL_BRANCHES -> "";
		};
	}

	/** What can be typed in the field of a parameter, which may not be finished yet. */
	static Predicate<String> typed(Modifier<?, ?> modifier, Modifier.ParameterKind kind) {
		return switch (kind) {
			case INTEGER -> matches(isSmall(modifier) ? TWO_DIGITS : UNSIGNED_INTEGER);
			case DECIMAL -> matches(isDivision(modifier) ? SIGNED_INTEGER_BUT_ZERO : SIGNED_INTEGER);
			case TEXT, CHARACTER, CONDITIONAL_BRANCHES -> text -> true;
		};
	}

	static Predicate<String> typedInteger() {
		return matches(SIGNED_INTEGER);
	}

	static Predicate<String> typedDecimal() {
		return matches(SIGNED_DECIMAL);
	}

	private static Predicate<String> matches(Pattern pattern) {
		return pattern.asMatchPredicate();
	}

	/** Whether it counts digits or letters. */
	static boolean isSmall(Modifier<?, ?> modifier) {
		return switch (modifier.key()) {
			case "round", "floor", "ceil", "percent", "pad_left", "pad_right", "pad_center", "truncate" -> true;
			default -> false;
		};
	}

	private static boolean isDivision(Modifier<?, ?> modifier) {
		return modifier.key().equals("div");
	}
}
