package me.azz_9.flex_hud.screen.custom;

import com.demonwav.mcdev.annotations.Translatable;
import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import me.azz_9.flex_hud.client.HeldKeys;
import me.azz_9.flex_hud.client.modules.customModules.Variable;
import me.azz_9.flex_hud.client.modules.customModules.modifiers.Modifier;
import me.azz_9.flex_hud.client.modules.customModules.modifiers.Modifiers.ResolvedModifier;
import me.azz_9.flex_hud.client.modules.customModules.text.CustomCondition;
import me.azz_9.flex_hud.screen.custom.ContentEdit.Range;
import me.azz_9.flex_hud.screen.custom.ContentLayout.Hit;
import me.azz_9.flex_hud.screen.custom.ContentLayout.Part;
import me.azz_9.flex_hud.screen.custom.ContentLayout.Piece;
import me.azz_9.flex_hud.screen.custom.ContentLayout.Target;
import me.azz_9.flex_hud.screen.custom.ContentModel.ConditionElement;
import me.azz_9.flex_hud.screen.custom.ContentModel.TextElement;
import me.azz_9.flex_hud.screen.custom.ContentModel.VariableElement;
import me.azz_9.flex_lib.client.FlexColors;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexElement;
import me.azz_9.flex_lib.client.component.FlexPopup;
import me.azz_9.flex_lib.client.component.FocusPolicy;
import me.azz_9.flex_lib.client.component.ScreenGeometry;
import me.azz_9.flex_lib.client.component.input.TextInput;
import me.azz_9.flex_lib.client.event.Event;
import me.azz_9.flex_lib.client.event.keyboard.KeyDownEvent;
import me.azz_9.flex_lib.client.event.keyboard.TextInputEvent;
import me.azz_9.flex_lib.client.event.mouse.DragEvent;
import me.azz_9.flex_lib.client.event.mouse.MouseDownEvent;
import me.azz_9.flex_lib.client.event.mouse.MouseEvent;
import me.azz_9.flex_lib.client.event.mouse.MouseMoveEvent;
import me.azz_9.flex_lib.client.event.mouse.MouseUpEvent;
import me.azz_9.flex_lib.client.geometry.Box;
import me.azz_9.flex_lib.client.geometry.Rect;
import me.azz_9.flex_lib.client.graphics.FlexGraphics;
import me.azz_9.flex_lib.client.screen.FlexScreen;
import me.azz_9.flex_lib.client.style.PseudoState;
import me.azz_9.flex_lib.client.style.Sides;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.Border;
import me.azz_9.flex_lib.client.style.property.Cursor;
import me.azz_9.flex_lib.client.style.property.LineStyle;

/**
 * Where the content of a module is written. The variables and the conditions are chips, that are moved over like a letter
 * and that open a popup when they are clicked; a toolbar gives a style to what is selected.
 */
final class ContentField extends FlexElement {

	static final String INVALID_MODIFIER = "flex_hud.create_module_screen.editor.invalid_modifier";
	private static final String TOO_LONG = "flex_hud.create_module_screen.editor.too_long";

	private static final int PADDING = 3;
	private static final int TEXT_HEIGHT = 8;
	private static final int LINE_HEIGHT = 9;
	private static final int CHIP_MARGIN = 2;
	private static final int CHIP_HEIGHT = LINE_HEIGHT + 2 * CHIP_MARGIN;

	private static final int SELECTION_COLOR = 0x66357dff;
	private static final int VARIABLE_COLOR = 0xff24354c;
	private static final int VARIABLE_COLOR_SELECTED = 0xff365277;
	private static final int VARIABLE_BORDER = 0xff4d6d92;
	private static final int MODIFIER_COLOR = 0xff172332;
	private static final int MODIFIER_COLOR_SELECTED = 0xff27415f;
	private static final int MODIFIER_SEPARATOR = 0xff7892b0;
	private static final int CONDITION_COLOR = 0xff322a42;
	private static final int CONDITION_COLOR_SELECTED = 0xff4a3a66;
	private static final int CONDITION_BORDER = 0xff745c9c;
	private static final Component ADD = Component.literal("+");

	/** The last text that was copied from one of these fields. */
	private static @Nullable String copied;

	private final FlexScreen screen;
	private final ContentEdit edit;
	private final boolean oneVariable;
	private @Nullable String hint;
	private Runnable onChange = () -> {
	};

	/** Null when the content changed since the last time. */
	private @Nullable ContentLayout layout;
	private int scroll;
	/** The next frame scrolls to the caret: only the player moves the rest. */
	private boolean caretMoved = true;
	private boolean selecting;
	private long focusedTime;
	private float pointerX;
	private float pointerY;

	private int frameCallback;
	private @Nullable StyleToolbar toolbar;
	private @Nullable FlexPopup popup;
	private @Nullable ConditionEditor conditionEditor;

	/** @param screen the one that the field is on */
	ContentField(FlexScreen screen, String text, int maxLength) {
		this(screen, text, maxLength, false);
	}

	private ContentField(FlexScreen screen, String text, int maxLength, boolean oneVariable) {
		this.screen = screen;
		this.oneVariable = oneVariable;
		edit = new ContentEdit(text);
		edit.setMaxLength(maxLength);
		if (oneVariable) edit.acceptOnlyVariables();

		setFocusPolicy(FocusPolicy.ALL);
		// the one of a text field
		declaredStyle()
			.set(StyleProperties.BACKGROUND_COLOR, TextInput.BACKGROUND_COLOR)
			.set(StyleProperties.BORDER, Sides.of(Border.of(Length.px(1), LineStyle.SOLID, TextInput.BORDER_COLOR)))
			.set(StyleProperties.PADDING, Sides.of(Length.zero(), Length.px(PADDING)))
			.set(StyleProperties.CURSOR, Cursor.TEXT);
		declaredStyle().on(PseudoState.FOCUS).set(StyleProperties.BORDER_COLOR, Sides.of(TextInput.BORDER_COLOR_FOCUSED));
	}

	/** A field for a variable and its modifiers only. Another variable takes its place. */
	static ContentField ofOneVariable(FlexScreen screen, String text, int maxLength) {
		return new ContentField(screen, text, maxLength, true);
	}

	// ---------------------------------------------------------------- content

	String text() {
		return edit.text();
	}

	ContentModel model() {
		return edit.model();
	}

	/** Shown while it is empty. */
	void setHint(@Translatable String translationKey) {
		hint = translationKey;
	}

	void setOnChange(Runnable onChange) {
		this.onChange = onChange;
	}

	void setText(String text) {
		closePopup();
		edit.setText(text);
		afterChange();
	}

	/** To call when the variables are not the same anymore, nor their names. */
	void reload() {
		closePopup();
		int caret = edit.caret();
		edit.setText(edit.text());
		edit.moveTo(caret, false);
		layout = null;
		caretMoved = true;
	}

	/** In the popup of a condition when there is one. */
	void insertVariable(Variable<?> variable) {
		if (conditionEditor != null) {
			conditionEditor.variableTarget().insertVariable(variable);
			return;
		}
		if (oneVariable) edit.select(0, edit.model().size());
		changed(edit.insert("{" + variable.getKey() + "}"));
	}

	/** Then the player can change it in its popup. */
	void insertCondition() {
		closePopup();
		Variable<?> variable = ConditionEditor.defaultVariable();
		if (variable == null) return;
		if (changed(edit.insertCondition(CustomCondition.defaultCondition(variable)))) editCondition(edit.caret() - 1);
	}

	private boolean changed(boolean changed) {
		if (changed) afterChange();
		caretMoved = true;
		return changed;
	}

	private void afterChange() {
		layout = null;
		caretMoved = true;
		onChange.run();
	}

	// ---------------------------------------------------------------- positions

	private ContentLayout layout() {
		if (layout == null) layout = new ContentLayout(edit.model(), Minecraft.getInstance().font);
		return layout;
	}

	/** What it needs to show everything. */
	int fullWidth() {
		return layout().width() + 2 * (PADDING + 1) + 1;
	}

	private double toLine(float x, float y) {
		return ScreenGeometry.toLocal(this, x, y).x - contentBox().x() + scroll;
	}

	private @Nullable Hit hovered() {
		return isHovered() && !selecting ? layout().hit(toLine(pointerX, pointerY)) : null;
	}

	/** Where some elements are on the screen, as high as the field. */
	private Rect areaOf(int start, int end) {
		Rect bounds = ScreenGeometry.boundsOnScreen(this);
		float line = bounds.left() + contentBox().x() - borderBox().x() - scroll;
		float left = Math.clamp(line + layout().caretX(start), bounds.left(), bounds.right());
		float right = Math.clamp(line + layout().caretX(end), left, bounds.right());
		return Rect.fromEdges(left, bounds.top(), right, bounds.bottom());
	}

	private void scrollToCaret() {
		if (!caretMoved) return;
		caretMoved = false;
		// there may be no room left for the field in a narrow window
		int width = Math.max(1, contentBox().roundedWidth());
		int caret = layout().caretX(edit.caret());
		scroll = Math.clamp(scroll, caret - width + 1, caret);
		scroll = Math.clamp(scroll, 0, Math.max(0, layout().width() - width));
	}

	// ---------------------------------------------------------------- input

	@Override
	public void defaultAction(Event event) {
		super.defaultAction(event);
		if (isDisabled()) return;

		switch (event) {
			case MouseDownEvent mouse when mouse.leftClick() -> press(mouse);
			case DragEvent mouse when selecting -> moveTo(caretAt(mouse), true);
			case MouseUpEvent mouse when selecting && mouse.leftClick() -> {
				mouse.releasePointerCapture();
				selecting = false;
			}
			case MouseMoveEvent mouse -> {
				pointerX = mouse.mouseX();
				pointerY = mouse.mouseY();
			}
			case KeyDownEvent key -> press(key);
			case TextInputEvent text when isFocused() -> changed(edit.insert(text.data()));
			default -> {
			}
		}
	}

	private int caretAt(MouseEvent event) {
		return layout().caretAt(toLine(event.mouseX(), event.mouseY()));
	}

	private void press(MouseDownEvent event) {
		closePopup();
		Hit hit = layout().hit(toLine(event.mouseX(), event.mouseY()));
		if (hit != null && open(hit)) {
			playClickSound();
			return;
		}

		if (event.detail() >= 2) {
			edit.selectWord(hit == null ? edit.model().size() : hit.index());
			caretMoved = true;
		} else {
			moveTo(caretAt(event), HeldKeys.hasShift());
		}
		// the selection goes on out of the field
		event.setPointerCapture();
		selecting = true;
	}

	private void playClickSound() {
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
	}

	/** Opens what is clicked, if it opens something. */
	private boolean open(Hit hit) {
		switch (hit.target()) {
			case ADD_MODIFIER -> addModifier(hit.index());
			case MODIFIER -> editModifier(hit.index(), hit.modifier());
			case ELEMENT -> {
				if (!(edit.element(hit.index()) instanceof ConditionElement)) return false;
				moveTo(hit.index() + 1, false);
				editCondition(hit.index());
			}
		}
		return true;
	}

	private void moveTo(int index, boolean extendSelection) {
		edit.moveTo(index, extendSelection);
		caretMoved = true;
	}

	private void press(KeyDownEvent event) {
		if (event.isSelectAll()) {
			edit.select(0, edit.model().size());
		} else if (event.isCopy()) {
			copy();
		} else if (event.isCut()) {
			if (copy()) changed(edit.delete(-1, false));
		} else if (event.isPaste()) {
			String text = Minecraft.getInstance().keyboardHandler.getClipboard();
			changed(text.equals(copied) ? edit.insertCopied(text) : edit.insert(text));
		} else {
			pressOther(event);
		}
	}

	private void pressOther(KeyDownEvent event) {
		boolean word = event.hasControlDownWithQuirk();
		boolean select = event.hasShiftDown();
		switch (event.keyCode()) {
			case InputConstants.KEY_BACKSPACE -> changed(edit.delete(-1, word));
			case InputConstants.KEY_DELETE -> changed(edit.delete(1, word));
			case InputConstants.KEY_LEFT -> move(-1, word, select);
			case InputConstants.KEY_RIGHT -> move(1, word, select);
			case InputConstants.KEY_HOME -> moveTo(0, select);
			case InputConstants.KEY_END -> moveTo(edit.model().size(), select);
			default -> {
			}
		}
	}

	private void move(int direction, boolean word, boolean select) {
		if (word) edit.moveByWord(direction, select);
		else edit.moveBy(direction, select);
		caretMoved = true;
	}

	/** Returns whether something was selected. */
	private boolean copy() {
		if (edit.selection().isEmpty()) return false;
		copied = edit.selectedText();
		Minecraft.getInstance().keyboardHandler.setClipboard(copied);
		return true;
	}

	@Override
	protected void onFocusChanged(boolean focused) {
		if (focused) {
			focusedTime = animationTime();
			// like a click: what the popup of a condition changes is found by its place, that the keyboard can now move
			if (conditionEditor != null) closePopup();
		} else {
			selecting = false;
			// the popups change what is selected
			if (popup == null) edit.moveTo(edit.caret(), false);
		}
	}

	// ---------------------------------------------------------------- popups

	void closePopup() {
		if (popup != null) popup.close();
	}

	private void addModifier(int index) {
		if (!(edit.element(index) instanceof VariableElement variable)) return;
		ModifierPicker picker = new ModifierPicker(ModifierChoices.compatibleWith(variable), modifier -> {
			closePopup();
			if (modifier.uiMetadata().editorKind() == Modifier.EditorKind.NONE) {
				setModifiers(index, ModifierChoices.added(variable, ModifierChoices.withDefaults(modifier)));
				return;
			}
			showModifierEditor(index, new ModifierEditor(
				modifier, ModifierChoices.defaultArguments(modifier),
				edited -> setModifiers(index, ModifierChoices.added(variable, edited)),
				null, this::closePopup
			));
		});
		show(picker, picker.firstField(), index, index + 1, true);
	}

	private void editModifier(int index, int modifierIndex) {
		if (!(edit.element(index) instanceof VariableElement variable)) return;
		ResolvedModifier<?, ?> current = variable.modifiers().get(modifierIndex);
		List<ResolvedModifier<?, ?>> others = new ArrayList<>(variable.modifiers());
		others.remove(modifierIndex);
		showModifierEditor(index, new ModifierEditor(
			current.modifier(), current.arguments(),
			edited -> {
				List<ResolvedModifier<?, ?>> modifiers = new ArrayList<>(others);
				modifiers.add(modifierIndex, edited);
				return setModifiers(index, modifiers);
			},
			() -> setModifiers(index, others), this::closePopup
		));
	}

	private void showModifierEditor(int index, ModifierEditor editor) {
		show(editor, editor.firstField(), index, index + 1, true);
	}

	/** Returns the translation key of what prevents it, or null. */
	private @Nullable String setModifiers(int index, List<ResolvedModifier<?, ?>> modifiers) {
		if (!(edit.element(index) instanceof VariableElement element)) return INVALID_MODIFIER;
		if (!ModifierChoices.areCompatible(element.variable(), modifiers)) return INVALID_MODIFIER;
		if (!changed(edit.setModifiers(index, modifiers))) return TOO_LONG;
		closePopup();
		return null;
	}

	private void editCondition(int index) {
		if (!(edit.element(index) instanceof ConditionElement condition)) return;
		ConditionEditor editor = new ConditionEditor(
			screen, condition,
			(edited, content) -> {
				if (!changed(edit.setCondition(index, edited, content))) return TOO_LONG;
				closePopup();
				return null;
			},
			() -> {
				closePopup();
				changed(edit.delete(new Range(index, index + 1)));
			},
			this::closePopup
		);
		// the variables of the list go in its fields
		show(editor, editor.firstField(), index, index + 1, false);
		conditionEditor = editor;
	}

	private void editColor() {
		Range selection = edit.selection();
		ColorPanel panel = ColorPanel.color(edit.summary().colorSummary(), layers -> changed(edit.color(selection, layers)), this::closePopup);
		show(panel, panel, selection.start(), selection.end(), true);
	}

	private void editGradient() {
		Range selection = edit.selection();
		ColorPanel panel = ColorPanel.gradient(edit.summary().colorSummary(), layers -> changed(edit.color(selection, layers)), this::closePopup);
		show(panel, panel, selection.start(), selection.end(), true);
	}

	/** Shows {@code panel} next to some elements, which stay visible. There is only one popup at a time. */
	private void show(Div panel, FlexElement firstField, int start, int end, boolean modal) {
		closePopup();
		FlexPopup.Builder builder = FlexPopup.builder(this, panel)
			.area(() -> areaOf(start, end))
			.gap(EditorTheme.OVERLAY_GAP)
			.onClose(() -> onPopupClosed(panel))
			.fade(100);
		if (!modal) builder.modeless();
		popup = builder.open();
		screen.requestFocus(firstField);
	}

	private void onPopupClosed(Div panel) {
		popup = null;
		conditionEditor = null;
		if (!isConnected()) return;
		FlexElement focused = screen.focusedElement();
		if (focused == null || focused.pathToRoot().contains(panel)) screen.requestFocus(this);
	}

	// ---------------------------------------------------------------- each frame

	@Override
	protected void onInserted() {
		super.onInserted();
		layout = null;
		frameCallback = root().requestAnimationFrame(this::update);
	}

	@Override
	protected void onRemoved() {
		super.onRemoved();
		root().cancelAnimationFrame(frameCallback);
		hideToolbar();
	}

	private void update(long now) {
		scrollToCaret();
		Hit hit = hovered();
		boolean opens = hit != null && (hit.target() != Target.ELEMENT || edit.element(hit.index()) instanceof ConditionElement);
		declaredStyle().set(StyleProperties.CURSOR, opens ? Cursor.POINTER : Cursor.TEXT);

		if (oneVariable || selecting || edit.selection().isEmpty()) hideToolbar();
		else showToolbar();
		frameCallback = root().requestAnimationFrame(this::update);
	}

	private void showToolbar() {
		StyleToolbar shown = toolbar;
		if (shown == null) {
			shown = new StyleToolbar(style -> changed(edit.toggle(style)), this::editColor, this::editGradient);
			toolbar = root().add(shown);
		}
		shown.show(edit.summary());
		shown.placeNextTo(areaOf(edit.selection().start(), edit.selection().end()));
	}

	private void hideToolbar() {
		if (toolbar == null) return;
		Div parent = toolbar.parent();
		if (parent != null) parent.remove(toolbar);
		toolbar = null;
	}

	// ---------------------------------------------------------------- what it says

	@Override
	public @Nullable Component tooltip() {
		Hit hit = hovered();
		if (hit == null) return null;
		Piece piece = layout().pieces().get(hit.index());
		return switch (hit.target()) {
			case ADD_MODIFIER -> Component.translatable("flex_hud.create_module_screen.editor.add_modifier");
			case MODIFIER -> piece.modifiers().get(hit.modifier()).description();
			case ELEMENT -> switch (piece.element()) {
				case VariableElement variable -> variable.variable().getDescription();
				case ConditionElement condition -> Component.literal(ContentLayout.describe(condition.condition()));
				case TextElement text -> null;
			};
		};
	}

	@Override
	protected void updateElementNarration(NarrationElementOutput output) {
		output.add(NarratedElementType.TITLE, Component.translatable("gui.narrate.editBox", accessibleName(), edit.model().visibleText()));
	}

	// ---------------------------------------------------------------- render

	@Override
	public void render(GuiGraphics graphics, float opacity) {
		super.render(graphics, opacity);
		Box inside = paddingBox();
		int left = contentBox().roundedX() - scroll;
		int y = contentBox().roundedY() + (contentBox().roundedHeight() - TEXT_HEIGHT) / 2;
		Font font = Minecraft.getInstance().font;

		graphics.enableScissor(inside.roundedLeft(), inside.roundedTop(), inside.roundedRight(), inside.roundedBottom());
		if (edit.model().isEmpty() && hint != null) {
			FlexGraphics.text(graphics, font, Component.translatable(hint).getVisualOrderText(), left, y, FlexColors.multiplyAlpha(opacity, EditorTheme.SECONDARY_COLOR), false);
		}

		Range selection = edit.selection();
		List<Piece> pieces = layout().pieces();
		for (int i = 0; i < pieces.size(); i++) {
			Piece piece = pieces.get(i);
			int x = left + piece.x();
			if (x + piece.width() < inside.left() || x > inside.right()) continue;
			boolean selected = selection.contains(i);
			if (selected) {
				graphics.fill(x, y - CHIP_MARGIN, x + piece.width(), y - CHIP_MARGIN + CHIP_HEIGHT, FlexColors.multiplyAlpha(opacity, SELECTION_COLOR));
			}
			drawPiece(graphics, font, piece, x, y, selected, FlexColors.multiplyAlpha(opacity, layout().color(i)), opacity);
		}

		if (isFocused() && selection.isEmpty() && isCursorVisible(animationTime() - focusedTime)) {
			int x = left + layout().caretX(edit.caret());
			FlexGraphics.fill(graphics, x, y - 1, x + 1, y + LINE_HEIGHT + 1, FlexColors.whiteWithAlpha(opacity));
		}
		graphics.disableScissor();
	}

	/** Whether the cursor is in the visible half of its blinking, like in the text fields of the game. */
	private static boolean isCursorVisible(long millis) {
		return millis / 300 % 2 == 0;
	}

	private static void drawPiece(GuiGraphics graphics, Font font, Piece piece, int x, int y, boolean selected, int color, float opacity) {
		if (!piece.isChip()) {
			FlexGraphics.text(graphics, font, piece.label().getVisualOrderText(), x, y, color, false);
			return;
		}

		boolean variable = piece.element() instanceof VariableElement;
		int background = variable
			? selected ? VARIABLE_COLOR_SELECTED : VARIABLE_COLOR
			: selected ? CONDITION_COLOR_SELECTED : CONDITION_COLOR;
		int top = y - CHIP_MARGIN;
		int bottom = top + CHIP_HEIGHT;
		graphics.fill(x, top, x + piece.width(), bottom, FlexColors.multiplyAlpha(opacity, background));
		FlexGraphics.outline(graphics, x, top, piece.width(), CHIP_HEIGHT, FlexColors.multiplyAlpha(opacity, variable ? VARIABLE_BORDER : CONDITION_BORDER));
		FlexGraphics.text(graphics, font, piece.label().getVisualOrderText(), x + ContentLayout.CHIP_PADDING, y, color, false);
		if (!variable) return;

		for (Part part : piece.modifiers()) {
			int partX = x + part.x();
			graphics.fill(partX, top + 1, partX + part.width(), bottom - 1, FlexColors.multiplyAlpha(opacity, selected ? MODIFIER_COLOR_SELECTED : MODIFIER_COLOR));
			FlexGraphics.text(graphics, font, part.label().getVisualOrderText(), partX + ContentLayout.MODIFIER_PADDING, y, color, false);
			if (part == piece.modifiers().getFirst()) continue;
			int separator = partX - ContentLayout.MODIFIER_GAP / 2;
			graphics.fill(separator, top + 2, separator + 1, bottom - 1, FlexColors.multiplyAlpha(opacity, MODIFIER_SEPARATOR));
		}
		FlexGraphics.text(graphics, font, ADD.getVisualOrderText(), x + piece.add(), y, color, false);
	}
}
