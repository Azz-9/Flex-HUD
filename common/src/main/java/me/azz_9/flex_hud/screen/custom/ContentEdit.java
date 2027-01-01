package me.azz_9.flex_hud.screen.custom;

import net.minecraft.util.StringUtil;

import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

import me.azz_9.flex_hud.client.modules.customModules.modifiers.Modifiers.ResolvedModifier;
import me.azz_9.flex_hud.client.modules.customModules.text.CustomCondition;
import me.azz_9.flex_hud.screen.custom.ContentModel.ColorLayer;
import me.azz_9.flex_hud.screen.custom.ContentModel.InlineElement;
import me.azz_9.flex_hud.screen.custom.ContentModel.SelectionSummary;
import me.azz_9.flex_hud.screen.custom.ContentModel.StyleFlag;
import me.azz_9.flex_hud.screen.custom.ContentModel.TextElement;
import me.azz_9.flex_hud.screen.custom.ContentModel.TriState;
import me.azz_9.flex_hud.screen.custom.ContentModel.VariableElement;

/**
 * A content that the player writes, with the caret and the selection. The caret is between two elements: a variable or a
 * condition is passed over, selected and deleted as if it were a letter. It knows nothing about the screen.
 */
final class ContentEdit {

	/** Some elements, {@code end} excluded. */
	record Range(int start, int end) {

		static Range between(int a, int b) {
			return new Range(Math.min(a, b), Math.max(a, b));
		}

		boolean isEmpty() {
			return start == end;
		}

		boolean contains(int index) {
			return start <= index && index < end;
		}
	}

	private ContentModel model;
	private String text;
	private int maxLength = Integer.MAX_VALUE;
	private boolean onlyVariables;
	private int caret;
	/** The other end of the selection: where the caret is when nothing is selected. */
	private int anchor;

	ContentEdit(String text) {
		this.text = text;
		this.model = ContentModel.parse(text);
		moveTo(model.size(), false);
	}

	String text() {
		return text;
	}

	ContentModel model() {
		return model;
	}

	/** Replaces everything, and puts the caret at the end. */
	void setText(String newText) {
		text = newText;
		model = ContentModel.parse(newText);
		moveTo(model.size(), false);
	}

	/**
	 * In characters, once written as a text. What the player does is refused when the text would be longer, unless it was
	 * already too long and does not get longer.
	 */
	void setMaxLength(int maxLength) {
		this.maxLength = maxLength;
	}

	/** Refuses anything else. */
	void acceptOnlyVariables() {
		onlyVariables = true;
	}

	// ---------------------------------------------------------------- caret

	int caret() {
		return caret;
	}

	Range selection() {
		return Range.between(anchor, caret);
	}

	void moveTo(int index, boolean extendSelection) {
		caret = clamp(index);
		if (!extendSelection) anchor = caret;
	}

	/** By one element, or to the side of the selection when it is not extended. */
	void moveBy(int direction, boolean extendSelection) {
		Range selection = selection();
		if (selection.isEmpty() || extendSelection) {
			moveTo(caret + direction, extendSelection);
		} else {
			moveTo(direction < 0 ? selection.start() : selection.end(), false);
		}
	}

	void moveByWord(int direction, boolean extendSelection) {
		moveTo(nextWord(direction), extendSelection);
	}

	void select(int start, int end) {
		anchor = clamp(start);
		caret = clamp(end);
	}

	/** The word that has this element, or a space alone. A variable is a part of the word that it touches. */
	void selectWord(int index) {
		if (model.isEmpty()) return;
		int element = Math.clamp(index, 0, model.size() - 1);
		int start = element;
		int end = element + 1;
		if (!isSpace(element)) {
			while (start > 0 && !isSpace(start - 1)) start--;
			while (end < model.size() && !isSpace(end)) end++;
		}
		select(start, end);
	}

	private int nextWord(int direction) {
		int index = caret;
		if (direction < 0) {
			while (index > 0 && isSpace(index - 1)) index--;
			while (index > 0 && !isSpace(index - 1)) index--;
		} else {
			while (index < model.size() && !isSpace(index)) index++;
			while (index < model.size() && isSpace(index)) index++;
		}
		return index;
	}

	private boolean isSpace(int index) {
		return model.get(index) instanceof TextElement element && element.text().isBlank();
	}

	private int clamp(int index) {
		return Math.clamp(index, 0, model.size());
	}

	// ---------------------------------------------------------------- changes

	// each one returns whether the content changed

	/** Writes a text in place of the selection, with the style of what is there. It may have variables and styles. */
	boolean insert(String typed) {
		Range selection = selection();
		return insert(selection, ContentModel.parse(StringUtil.filterText(typed), model.getInsertionStyle(selection.start())));
	}

	/** Writes what {@link #selectedText} gave in place of the selection: it has its own style, whatever is there. */
	boolean insertCopied(String copied) {
		return insert(selection(), ContentModel.parse(copied));
	}

	private boolean insert(Range selection, ContentModel inserted) {
		if (onlyVariables && !inserted.elements().stream().allMatch(VariableElement.class::isInstance)) return false;
		return replace(selection, inserted);
	}

	/** Like {@link #insert}; the condition is then before the caret. */
	boolean insertCondition(CustomCondition.Condition condition) {
		Range selection = selection();
		ContentModel inserted = ContentModel.empty();
		inserted.insertCondition(0, condition, ContentModel.empty(), model.getInsertionStyle(selection.start()));
		return replace(selection, inserted);
	}

	/** Deletes the selection, or else what is next to the caret. */
	boolean delete(int direction, boolean wholeWord) {
		Range selection = selection();
		if (!selection.isEmpty()) return delete(selection);
		return delete(Range.between(caret, wholeWord ? nextWord(direction) : clamp(caret + direction)));
	}

	boolean delete(Range range) {
		return !range.isEmpty() && replace(range, ContentModel.empty());
	}

	private boolean replace(Range range, ContentModel inserted) {
		if (range.isEmpty() && inserted.isEmpty()) return false;
		boolean changed = change(draft -> {
			draft.deleteRange(range.start(), range.end());
			draft.insertModel(range.start(), inserted);
		});
		if (changed) moveTo(range.start() + inserted.size(), false);
		return changed;
	}

	/** Gives the style to the selection, or takes it back when all of it has it. */
	boolean toggle(StyleFlag style) {
		Range selection = selection();
		if (selection.isEmpty()) return false;
		boolean enabled = summary().of(style) != TriState.ON;
		return change(draft -> draft.setStyleFlag(selection.start(), selection.end(), style, enabled));
	}

	/** @param layers empty for the color of the module */
	boolean color(Range range, List<ColorLayer> layers) {
		return change(draft -> draft.replaceColorLayers(range.start(), range.end(), layers));
	}

	boolean setModifiers(int variable, List<ResolvedModifier<?, ?>> modifiers) {
		return change(draft -> draft.updateVariableModifiers(variable, modifiers));
	}

	boolean setCondition(int index, CustomCondition.Condition condition, ContentModel content) {
		return change(draft -> draft.updateCondition(index, condition, content));
	}

	private boolean change(Consumer<ContentModel> change) {
		ContentModel draft = model.copy();
		change.accept(draft);
		String newText = draft.serialize();
		// what was saved by an older version can be longer once written again
		if (newText.length() > maxLength && newText.length() > model.serialize().length()) return false;
		model = draft;
		text = newText;
		return true;
	}

	// ---------------------------------------------------------------- what is selected

	SelectionSummary summary() {
		return model.summarize(selection().start(), selection().end());
	}

	/** With its variables and its styles, to be pasted. */
	String selectedText() {
		return model.copyRange(selection().start(), selection().end()).serialize();
	}

	@Nullable InlineElement element(int index) {
		return 0 <= index && index < model.size() ? model.get(index) : null;
	}
}
