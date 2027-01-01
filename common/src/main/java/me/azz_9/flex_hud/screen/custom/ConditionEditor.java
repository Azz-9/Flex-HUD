package me.azz_9.flex_hud.screen.custom;

import net.minecraft.network.chat.Component;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import java.util.regex.Pattern;

import me.azz_9.flex_hud.client.modules.customModules.Variable;
import me.azz_9.flex_hud.client.modules.customModules.Variables;
import me.azz_9.flex_hud.client.modules.customModules.text.CustomCondition;
import me.azz_9.flex_hud.client.modules.customModules.text.CustomCondition.Condition;
import me.azz_9.flex_hud.screen.custom.ContentModel.ConditionElement;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexElement;
import me.azz_9.flex_lib.client.component.input.TextInput;
import me.azz_9.flex_lib.client.event.focus.FocusEvent;
import me.azz_9.flex_lib.client.screen.FlexScreen;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.Display;
import me.azz_9.flex_lib.client.style.property.FlexDirection;

/** What a condition compares, and what is shown when it is true. */
final class ConditionEditor extends EditorPanel {

	private static final int MIN_WIDTH = 260;
	private static final int MAX_WIDTH = 360;
	private static final int LABEL_GAP = 2;
	private static final int MAX_VARIABLE_LENGTH = 128;
	private static final int MAX_CONTENT_LENGTH = 256;
	private static final String INVALID = "flex_hud.create_module_screen.editor.invalid_condition";

	private final FlexScreen screen;
	private final BiFunction<Condition, ContentModel, @Nullable String> onApply;
	private final List<Row> rows = new ArrayList<>();
	private final Div rowList = new Div();
	private final ContentField content;
	/** The last one that had the keyboard: a variable picked in the list goes there. */
	private ContentField variableTarget;

	/** @param onApply returns the translation key of what prevents the change, or null when it is done */
	ConditionEditor(
			FlexScreen screen, ConditionElement condition,
			BiFunction<Condition, ContentModel, @Nullable String> onApply, Runnable onDelete, Runnable onCancel
	) {
		super(Component.translatable("flex_hud.create_module_screen.editor.condition"), onDelete, onCancel);
		this.screen = screen;
		this.onApply = onApply;

		content = new ContentField(screen, condition.content().serialize(), MAX_CONTENT_LENGTH);
		content.declaredStyle()
				.set(StyleProperties.HEIGHT, Length.px(EditorTheme.FIELD_HEIGHT))
				.set(StyleProperties.MARGIN_TOP, Length.px(LABEL_GAP));
		content.setNarrationLabel("flex_hud.create_module_screen.editor.condition_content");
		variableTarget = content;
		followFocus(content);

		rowList.declaredStyle()
				.set(StyleProperties.DISPLAY, Display.FLEX)
				.set(StyleProperties.FLEX_DIRECTION, FlexDirection.COLUMN)
				.set(StyleProperties.ROW_GAP, Length.px(EditorTheme.GAP));
		for (CustomCondition.Term term : condition.condition().terms()) {
			CustomCondition.Clause clause = term.clause();
			addRow(new Row(term.connector(), clause.operand().format(), clause.operator(), clause.threshold()));
		}
		if (rows.isEmpty()) addRow(defaultRow());

		Div contentPart = EditorTheme.label(Component.translatable("flex_hud.create_module_screen.editor.condition_content"));
		contentPart.add(content);
		addContent(
				rowList,
				EditorTheme.row(new EditorButton("flex_hud.create_module_screen.editor.add_condition_clause", this::addClause)),
				contentPart
		);
		declaredStyle()
				.set(StyleProperties.MIN_WIDTH, Length.px(MIN_WIDTH))
				.set(StyleProperties.MAX_WIDTH, Length.px(MAX_WIDTH));
	}

	private void followFocus(ContentField field) {
		field.events().addEventListener(FocusEvent.class, event -> variableTarget = field);
	}

	ContentField variableTarget() {
		return variableTarget;
	}

	@Override
	FlexElement firstField() {
		return rows.getFirst().variable;
	}

	/** The one that a new condition compares, or null when there is none. */
	static @Nullable Variable<?> defaultVariable() {
		Variable<?> health = ContentModel.variable("player.health");
		return health != null ? health : Variables.getAllVariables().values().stream().findFirst().orElse(null);
	}

	private Row defaultRow() {
		Variable<?> variable = defaultVariable();
		return new Row(CustomCondition.Connector.AND, variable == null ? "" : variable.getKey(), CustomCondition.Operator.GREATER_THAN, "0");
	}

	private void addClause() {
		Row row = defaultRow();
		addRow(row);
		screen.requestFocus(row.variable);
	}

	private void addRow(Row row) {
		rows.add(row);
		rowList.add(row);
		showConnectors();
	}

	private void removeRow(Row row) {
		if (variableTarget == row.variable) variableTarget = content;
		rows.remove(row);
		rowList.remove(row);
		if (rows.isEmpty()) addRow(defaultRow());
		showConnectors();
		screen.requestFocus(rows.getLast().variable);
	}

	/** There is nothing before the first row. */
	private void showConnectors() {
		for (Row row : rows) {
			row.connectorButton.declaredStyle().set(StyleProperties.DISPLAY, row == rows.getFirst() ? Display.NONE : Display.FLEX);
		}
	}

	@Override
	@Nullable String apply() {
		StringBuilder source = new StringBuilder();
		for (Row row : rows) {
			if (!source.isEmpty()) source.append(row.connector.symbol());
			source.append(row.clause());
		}
		Condition condition = CustomCondition.parse(source.toString(), ContentModel::variable);
		return condition == null ? INVALID : onApply.apply(condition, content.model());
	}

	private final class Row extends Div {
		private static final int CONNECTOR_WIDTH = 40;
		private static final int OPERATOR_WIDTH = 30;
		private static final int NUMBER_WIDTH = 58;
		private static final int TEXT_WIDTH = 110;
		private static final int REMOVE_WIDTH = 16;
		private static final int MIN_VARIABLE_WIDTH = 80;
		private static final int MAX_THRESHOLD_LENGTH = 128;
		/** As long as the conditions accept, maybe not finished. */
		private static final Pattern TYPED_NUMBER = Pattern.compile("-?\\d*(\\.\\d*)?");

		private static final List<CustomCondition.Operator> NUMBER_OPERATORS = List.of(
				CustomCondition.Operator.GREATER_THAN,
				CustomCondition.Operator.LOWER_THAN,
				CustomCondition.Operator.EQUAL,
				CustomCondition.Operator.GREATER_OR_EQUAL,
				CustomCondition.Operator.LOWER_OR_EQUAL,
				CustomCondition.Operator.NOT_EQUAL
		);
		private static final List<CustomCondition.Operator> TEXT_OPERATORS = List.of(
				CustomCondition.Operator.EQUAL,
				CustomCondition.Operator.NOT_EQUAL
		);

		private CustomCondition.Connector connector;
		private CustomCondition.Operator operator;
		private final EditorButton connectorButton;
		private final ContentField variable;
		private final EditorButton operatorButton;
		private final TextInput threshold;

		private Row(CustomCondition.Connector connector, String operand, CustomCondition.Operator operator, String threshold) {
			this.connector = connector;
			this.operator = operator;
			connectorButton = new EditorButton(ContentLayout.connectorName(connector), this::nextConnector).withSize(CONNECTOR_WIDTH, EditorTheme.FIELD_HEIGHT);
			operatorButton = new EditorButton(Component.literal(operator.primarySymbol()), this::nextOperator).withSize(OPERATOR_WIDTH, EditorTheme.FIELD_HEIGHT);
			this.threshold = EditorTheme.input(threshold, MAX_THRESHOLD_LENGTH, NUMBER_WIDTH);
			this.threshold.declaredStyle().set(StyleProperties.FLEX_SHRINK, 0f);

			variable = ContentField.ofOneVariable(screen, asContent(operand), MAX_VARIABLE_LENGTH);
			variable.setNarrationLabel("flex_hud.create_module_screen.editor.condition");
			variable.declaredStyle()
					.set(StyleProperties.HEIGHT, Length.px(EditorTheme.FIELD_HEIGHT))
					.set(StyleProperties.MIN_WIDTH, Length.px(MIN_VARIABLE_WIDTH))
					.set(StyleProperties.FLEX_GROW, 1f);
			variable.setOnChange(this::followVariable);
			followFocus(variable);

			declaredStyle()
					.set(StyleProperties.DISPLAY, Display.FLEX)
					.set(StyleProperties.COLUMN_GAP, Length.px(EditorTheme.GAP));
			addAll(connectorButton, variable, operatorButton, this.threshold,
					new EditorButton(Component.literal("x"), () -> removeRow(this)).withSize(REMOVE_WIDTH, EditorTheme.FIELD_HEIGHT));
			followVariable();
		}

		private static String asContent(String operand) {
			String key = operand.strip();
			return key.isEmpty() || key.startsWith("{") ? key : "{" + key + "}";
		}

		private boolean comparesTexts() {
			return CustomCondition.resolveOperandValueKind(variable.text(), ContentModel::variable) == CustomCondition.ValueKind.STRING;
		}

		/** A text is not compared like a number. */
		private void followVariable() {
			CustomCondition.ValueKind kind = CustomCondition.resolveOperandValueKind(variable.text(), ContentModel::variable);
			// the value is kept while the variable is being replaced
			if (kind == CustomCondition.ValueKind.STRING) followKind(true);
			else if (kind == CustomCondition.ValueKind.NUMERIC) followKind(false);
			variable.declaredStyle().set(StyleProperties.FLEX_BASIS, Length.px(Math.max(MIN_VARIABLE_WIDTH, variable.fullWidth())));
		}

		private void followKind(boolean texts) {
			if (texts && !operator.supportsStringComparison()) setOperator(CustomCondition.Operator.EQUAL);
			Predicate<String> accepted = texts ? text -> true : TYPED_NUMBER.asMatchPredicate();
			threshold.setValidator(accepted);
			if (!accepted.test(threshold.value())) threshold.setValue("0");
			threshold.declaredStyle().set(StyleProperties.WIDTH, Length.px(texts ? TEXT_WIDTH : NUMBER_WIDTH));
		}

		private void nextConnector() {
			connector = connector.next();
			connectorButton.setLabel(ContentLayout.connectorName(connector).getString());
		}

		private void nextOperator() {
			List<CustomCondition.Operator> operators = comparesTexts() ? TEXT_OPERATORS : NUMBER_OPERATORS;
			setOperator(operators.get((operators.indexOf(operator) + 1) % operators.size()));
		}

		private void setOperator(CustomCondition.Operator newOperator) {
			operator = newOperator;
			operatorButton.setLabel(newOperator.primarySymbol());
		}

		private String clause() {
			String value = comparesTexts() ? CustomCondition.formatStringLiteral(threshold.value()) : threshold.value().strip();
			return variable.text().strip() + operator.primarySymbol() + value;
		}
	}
}
