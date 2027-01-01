package me.azz_9.flex_hud.screen.custom;

import net.minecraft.network.chat.Component;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import me.azz_9.flex_hud.client.modules.customModules.modifiers.Modifier;
import me.azz_9.flex_hud.client.modules.customModules.modifiers.Modifiers.ResolvedModifier;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexElement;
import me.azz_9.flex_lib.client.component.input.TextInput;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.Display;
import me.azz_9.flex_lib.client.style.property.FlexDirection;
import me.azz_9.flex_lib.client.style.property.WhiteSpace;

/** The arguments of a modifier. */
final class ModifierEditor extends EditorPanel {

	private static final int LABEL_GAP = 2;
	private static final int MAX_DESCRIPTION_WIDTH = 220;
	private static final int SMALL_NUMBER_WIDTH = 52;
	private static final int NUMBER_WIDTH = 72;
	private static final int TEXT_WIDTH = 140;
	private static final int MAX_LENGTH = 128;

	private final Modifier<?, ?> modifier;
	private final Function<ResolvedModifier<?, ?>, @Nullable String> onApply;
	private final List<TextInput> fields = new ArrayList<>();
	private final List<Branch> branches = new ArrayList<>();
	private final Div branchRows = new Div();

	/** @param onApply returns the translation key of what prevents the change, or null when it is done */
	ModifierEditor(
			Modifier<?, ?> modifier, List<String> arguments,
			Function<ResolvedModifier<?, ?>, @Nullable String> onApply, @Nullable Runnable onDelete, Runnable onCancel
	) {
		super(modifier.uiMetadata().getName(modifier.key()), onDelete, onCancel);
		this.modifier = modifier;
		this.onApply = onApply;
		switch (modifier.uiMetadata().editorKind()) {
			case NONE -> addDescription();
			case FIXED_FIELDS -> addFields(arguments);
			case CONDITIONAL_BRANCHES -> addBranches(arguments);
		}
	}

	private void addDescription() {
		Div description = EditorTheme.label(modifier.uiMetadata().getDescription(modifier.key()));
		description.declaredStyle()
				.set(StyleProperties.COLOR, EditorTheme.SECONDARY_COLOR)
				.set(StyleProperties.WHITE_SPACE, WhiteSpace.WRAP)
				.set(StyleProperties.MAX_WIDTH, Length.px(MAX_DESCRIPTION_WIDTH));
		addContent(description);
	}

	private void addFields(List<String> arguments) {
		List<Modifier.ParameterDefinition> parameters = modifier.uiMetadata().parameters();
		List<String> defaults = ModifierChoices.defaultArguments(modifier);
		for (int i = 0; i < parameters.size(); i++) {
			Modifier.ParameterKind kind = parameters.get(i).kind();
			String value = i < arguments.size() ? arguments.get(i) : defaults.get(i);
			TextInput field = EditorTheme.input(value, kind == Modifier.ParameterKind.CHARACTER ? 1 : MAX_LENGTH, widthOf(kind));
			field.setValidator(ModifierChoices.typed(modifier, kind));
			// as wide as the popup
			field.declaredStyle()
					.set(StyleProperties.MIN_WIDTH, Length.percent(100))
					.set(StyleProperties.MARGIN_TOP, Length.px(LABEL_GAP));
			fields.add(field);

			Div part = EditorTheme.label(parameters.get(i).getName(modifier.key()));
			part.add(field);
			addContent(part);
		}
	}

	private int widthOf(Modifier.ParameterKind kind) {
		return switch (kind) {
			case CHARACTER -> EditorTheme.FIELD_HEIGHT;
			case INTEGER -> ModifierChoices.isSmall(modifier) ? SMALL_NUMBER_WIDTH : NUMBER_WIDTH;
			case DECIMAL -> NUMBER_WIDTH;
			case TEXT, CONDITIONAL_BRANCHES -> TEXT_WIDTH;
		};
	}

	private void addBranches(List<String> arguments) {
		branchRows.declaredStyle()
				.set(StyleProperties.DISPLAY, Display.FLEX)
				.set(StyleProperties.FLEX_DIRECTION, FlexDirection.COLUMN)
				.set(StyleProperties.ROW_GAP, Length.px(EditorTheme.GAP));
		List<String> values = arguments.isEmpty() ? ModifierChoices.defaultArguments(modifier) : arguments;
		for (int i = 0; i + 2 < values.size(); i += 3) addBranch(values.get(i), values.get(i + 1), values.get(i + 2));
		addContent(branchRows, EditorTheme.row(new EditorButton(Component.literal("+"), this::addDefaultBranch)));
	}

	private void addDefaultBranch() {
		List<String> values = ModifierChoices.defaultArguments(modifier);
		addBranch(values.get(0), values.get(1), values.get(2));
	}

	private void addBranch(String operator, String threshold, String result) {
		Branch branch = new Branch(operator, threshold, result);
		branches.add(branch);
		branchRows.add(branch.row);
	}

	private void removeBranch(Branch branch) {
		branches.remove(branch);
		branchRows.remove(branch.row);
		if (branches.isEmpty()) addDefaultBranch();
	}

	@Override
	FlexElement firstField() {
		if (!fields.isEmpty()) return fields.getFirst();
		return branches.isEmpty() ? this : branches.getFirst().threshold;
	}

	@Override
	@Nullable String apply() {
		ResolvedModifier<?, ?> resolved = ModifierChoices.resolve(modifier, arguments());
		return resolved == null ? ContentField.INVALID_MODIFIER : onApply.apply(resolved);
	}

	private List<String> arguments() {
		List<String> arguments = new ArrayList<>();
		for (TextInput field : fields) arguments.add(field.value());
		for (Branch branch : branches) arguments.addAll(List.of(branch.operator, branch.threshold.value(), branch.result.value()));
		return arguments;
	}

	/** What the variable becomes when it is compared to a number. */
	private final class Branch {
		private static final int OPERATOR_WIDTH = 28;
		private static final int THRESHOLD_WIDTH = 46;
		private static final int RESULT_WIDTH = 120;
		private static final int REMOVE_WIDTH = 16;
		private static final int MAX_THRESHOLD_LENGTH = 32;

		private String operator;
		private final EditorButton operatorButton;
		private final TextInput threshold;
		private final TextInput result;
		private final Div row;

		private Branch(String operator, String threshold, String result) {
			this.operator = operator;
			this.threshold = EditorTheme.input(threshold, MAX_THRESHOLD_LENGTH, THRESHOLD_WIDTH);
			this.threshold.setValidator(ModifierChoices.typedInteger());
			this.result = EditorTheme.input(result, MAX_LENGTH, RESULT_WIDTH);
			operatorButton = new EditorButton(Component.literal(symbol()), this::nextOperator).withSize(OPERATOR_WIDTH, EditorTheme.FIELD_HEIGHT);
			EditorButton remove = new EditorButton(Component.literal("x"), () -> removeBranch(this)).withSize(REMOVE_WIDTH, EditorTheme.FIELD_HEIGHT);
			row = EditorTheme.row(operatorButton, this.threshold, this.result, remove);
		}

		private void nextOperator() {
			operator = switch (operator) {
				case "if_gt" -> "if_lt";
				case "if_lt" -> "if_eq";
				default -> "if_gt";
			};
			operatorButton.setLabel(symbol());
		}

		private String symbol() {
			return switch (operator) {
				case "if_gt" -> ">";
				case "if_lt" -> "<";
				default -> "=";
			};
		}
	}
}
