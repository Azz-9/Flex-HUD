package me.azz_9.flex_hud.screen.crosshair;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import org.jspecify.annotations.Nullable;

import java.util.Arrays;

import me.azz_9.flex_hud.client.gui.Colors;
import me.azz_9.flex_hud.client.gui.render.QuadBatch;
import me.azz_9.flex_hud.client.gui.undoManager.UndoManager;
import me.azz_9.flex_hud.module.vanilla.CrosshairTexture;
import me.azz_9.flex_hud.screen.HelpButton;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexClickableDiv;
import me.azz_9.flex_lib.client.component.FlexElement;
import me.azz_9.flex_lib.client.component.FlexPopup;
import me.azz_9.flex_lib.client.component.button.FlexButton;
import me.azz_9.flex_lib.client.component.input.FlexColorPicker;
import me.azz_9.flex_lib.client.component.input.TextInput;
import me.azz_9.flex_lib.client.config.gui.Clicks;
import me.azz_9.flex_lib.client.event.input.InputEvent;
import me.azz_9.flex_lib.client.screen.FlexScreen;
import me.azz_9.flex_lib.client.style.PseudoState;
import me.azz_9.flex_lib.client.style.Sides;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.AlignItems;
import me.azz_9.flex_lib.client.style.property.Border;
import me.azz_9.flex_lib.client.style.property.Cursor;
import me.azz_9.flex_lib.client.style.property.Display;
import me.azz_9.flex_lib.client.style.property.FlexDirection;
import me.azz_9.flex_lib.client.style.property.JustifyContent;
import me.azz_9.flex_lib.client.style.property.LineStyle;
import me.azz_9.flex_lib.client.style.property.Overflow;
import me.azz_9.flex_lib.client.style.property.ScrollBehavior;

/**
 * Where the player draws a crosshair, pixel by pixel. The changes go to the option at once: the screen that opened this
 * one saves or undoes them.
 */
public final class CrosshairEditorScreen extends FlexScreen {

	private static final int PANEL_COLOR = 0xff4a4a4a;
	private static final int PADDING = 4;
	/** What the panel needs above, under and around the canvas. */
	private static final int SPACE_AROUND_CANVAS = 100;

	private static final int SIDE_WIDTH = 76;
	private static final int SIDE_GAP = 20;
	private static final int COLOR_BUTTON_SIZE = 20;
	private static final Border COLOR_BORDER = Border.of(Length.px(1), LineStyle.SOLID, 0xff404040);
	private static final Border COLOR_BORDER_HOVERED = Border.of(Length.px(1), LineStyle.SOLID, 0xffd0d0d0);

	private static final int DONE_WIDTH = 200;
	private static final int DONE_HEIGHT = 20;
	private static final int DONE_MARGIN = 10;

	private final CrosshairOption option;
	private final UndoManager undoManager = new UndoManager();
	private final CrosshairCanvas canvas;
	private final Div side = new Div();
	private int color = Colors.WHITE;

	CrosshairEditorScreen(CrosshairOption option, @Nullable Screen parent) {
		super(Component.translatable("flex_hud.crosshair_editor"), parent);
		this.option = option;
		canvas = new CrosshairCanvas(option, () -> color, undoManager::addAction);
		side.declaredStyle()
			.set(StyleProperties.DISPLAY, Display.FLEX)
			.set(StyleProperties.FLEX_DIRECTION, FlexDirection.COLUMN)
			.set(StyleProperties.FLEX_SHRINK, 0f)
			.set(StyleProperties.WIDTH, Length.px(SIDE_WIDTH));
	}

	@Override
	protected void onInit() {
		root().declaredStyle()
			.set(StyleProperties.DISPLAY, Display.FLEX)
			.set(StyleProperties.ALIGN_ITEMS, AlignItems.CENTER)
			.set(StyleProperties.JUSTIFY_CONTENT, JustifyContent.CENTER)
			.set(StyleProperties.BACKGROUND_COLOR, Colors.BLACK_TRANSPARENT);

		Div main = new Div();
		main.declaredStyle()
			.set(StyleProperties.DISPLAY, Display.FLEX)
			.set(StyleProperties.FLEX_DIRECTION, FlexDirection.COLUMN)
			.set(StyleProperties.ALIGN_ITEMS, AlignItems.CENTER);
		main.addAll(canvas, createDoneButton());

		side.removeAll();
		side.addAll(createColorRow(), createClearButton(), createPresetsTitle(), createPresets());

		Div panel = new Div();
		panel.declaredStyle()
			.set(StyleProperties.DISPLAY, Display.FLEX)
			.set(StyleProperties.COLUMN_GAP, Length.px(PADDING))
			.set(StyleProperties.PADDING, Sides.of(Length.px(PADDING)))
			.set(StyleProperties.BACKGROUND_COLOR, PANEL_COLOR);
		panel.addAll(main, side);

		root().addAll(panel, new HelpButton(
			"flex_hud.crosshair_editor.help_widget.line1",
			"flex_hud.crosshair_editor.help_widget.line2",
			"flex_hud.crosshair_editor.help_widget.line3",
			"flex_hud.crosshair_editor.help_widget.line4"
		));
		fitWindow();
	}

	@Override
	public void resize(Minecraft minecraft, int width, int height) {
		super.resize(minecraft, width, height);
		fitWindow();
	}

	/** The pixels are as large as they can, and the side is as high as what is next to it. */
	private void fitWindow() {
		int pixelSize = Math.max(1, (height - SPACE_AROUND_CANVAS) / CrosshairTexture.SIZE);
		canvas.setPixelSize(pixelSize);
		side.declaredStyle().set(StyleProperties.HEIGHT, Length.px(CrosshairTexture.SIZE * pixelSize + DONE_HEIGHT + 2 * DONE_MARGIN));
	}

	private FlexElement createDoneButton() {
		FlexButton done = new FlexButton();
		done.addText("gui.done");
		done.declaredStyle()
			.set(StyleProperties.WIDTH, Length.percent(100))
			.set(StyleProperties.MAX_WIDTH, Length.px(DONE_WIDTH))
			.set(StyleProperties.MARGIN_TOP, Length.px(DONE_MARGIN + PADDING));
		Clicks.onPress(done, this::onClose);
		return done;
	}

	private FlexElement createColorRow() {
		Div label = new Div();
		label.addText("flex_hud.crosshair_editor.color");

		FlexClickableDiv button = new FlexClickableDiv();
		button.setNarrationLabel("flex_hud.crosshair_editor.color");
		button.declaredStyle()
			.set(StyleProperties.WIDTH, Length.px(COLOR_BUTTON_SIZE))
			.set(StyleProperties.HEIGHT, Length.px(COLOR_BUTTON_SIZE))
			.set(StyleProperties.FLEX_SHRINK, 0f)
			.set(StyleProperties.CURSOR, Cursor.POINTER)
			.set(StyleProperties.BACKGROUND_COLOR, color)
			.set(StyleProperties.BORDER, Sides.of(COLOR_BORDER));
		button.declaredStyle().on(PseudoState.HOVER).set(StyleProperties.BORDER, Sides.of(COLOR_BORDER_HOVERED));
		Clicks.onPress(button, () -> openColorPicker(button));

		Div row = new Div();
		row.declaredStyle()
			.set(StyleProperties.DISPLAY, Display.FLEX)
			.set(StyleProperties.ALIGN_ITEMS, AlignItems.CENTER)
			.set(StyleProperties.FLEX_SHRINK, 0f)
			.set(StyleProperties.COLUMN_GAP, Length.px(PADDING))
			.set(StyleProperties.MARGIN_TOP, Length.px(SIDE_GAP - PADDING));
		row.addAll(label, button);
		return row;
	}

	private void openColorPicker(FlexElement button) {
		FlexColorPicker picker = new FlexColorPicker(color, false);
		picker.events().addEventListener(InputEvent.class, event -> {
			color = picker.color();
			button.declaredStyle().set(StyleProperties.BACKGROUND_COLOR, color);
		});
		FlexPopup.open(button, picker, () -> {
		});
	}

	private FlexElement createClearButton() {
		FlexButton clear = new FlexButton();
		clear.addText("flex_hud.crosshair_editor.clear");
		clear.declaredStyle()
			.set(StyleProperties.WIDTH, Length.px(SIDE_WIDTH))
			.set(StyleProperties.FLEX_SHRINK, 0f)
			.set(StyleProperties.MARGIN_TOP, Length.px(SIDE_GAP));
		Clicks.onPress(clear, () -> replaceTexture(CrosshairTexture.empty()));
		return clear;
	}

	private static FlexElement createPresetsTitle() {
		Div title = new Div();
		title.addText("flex_hud.crosshair_editor.presets");
		title.declaredStyle()
			.set(StyleProperties.FLEX_SHRINK, 0f)
			.set(StyleProperties.MARGIN_TOP, Length.px(SIDE_GAP))
			.set(StyleProperties.MARGIN_BOTTOM, Length.px(2));
		return title;
	}

	private FlexElement createPresets() {
		Div presets = new Div();
		presets.declaredStyle()
			.set(StyleProperties.DISPLAY, Display.FLEX)
			.set(StyleProperties.FLEX_DIRECTION, FlexDirection.COLUMN)
			.set(StyleProperties.FLEX_GROW, 1f)
			.set(StyleProperties.MIN_HEIGHT, Length.zero())
			.set(StyleProperties.OVERFLOW_Y, Overflow.AUTO)
			.set(StyleProperties.SCROLL_BEHAVIOR, ScrollBehavior.SMOOTH);
		for (int[][] texture : CrosshairTexture.PRESETS) {
			FlexElement preset = new Preset(texture);
			Clicks.onPress(preset, () -> replaceTexture(texture));
			presets.add(preset);
		}
		return presets;
	}

	private void replaceTexture(int[][] texture) {
		int[][] before = option.workingValue();
		if (Arrays.deepEquals(before, texture)) return;
		option.setWorkingValue(texture);
		undoManager.addAction(new CrosshairOption.Change(option, before, texture));
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		// the field of the color picker undoes what is typed in it
		return !(focusedElement() instanceof TextInput) && undoManager.handleKeyPressed(keyCode, scanCode, modifiers)
			|| super.keyPressed(keyCode, scanCode, modifiers);
	}

	/** The game is seen around the panel, with the crosshair that is being drawn behind it. */
	@Override
	public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
		if (minecraft.level == null) super.renderBackground(graphics, mouseX, mouseY, delta);
	}

	/** A crosshair to start from. */
	private static final class Preset extends FlexClickableDiv {
		private static final int PIXEL_SIZE = 2;
		private static final int SIZE = CrosshairTexture.SIZE * PIXEL_SIZE;
		private static final int COLOR = 0x50000000;
		private static final int COLOR_HOVERED = 0x10000000;

		private final int[][] texture;
		private final QuadBatch shapes = new QuadBatch();

		private Preset(int[][] texture) {
			this.texture = texture;
			setNarrationLabel("flex_hud.crosshair_editor.presets");
			declaredStyle()
				.set(StyleProperties.HEIGHT, Length.px(SIZE))
				.set(StyleProperties.FLEX_SHRINK, 0f)
				.set(StyleProperties.CURSOR, Cursor.POINTER)
				.set(StyleProperties.BACKGROUND_COLOR, COLOR);
			declaredStyle().on(PseudoState.HOVER).set(StyleProperties.BACKGROUND_COLOR, COLOR_HOVERED);
			declaredStyle().on(PseudoState.FOCUS_VISIBLE).set(StyleProperties.BACKGROUND_COLOR, COLOR_HOVERED);
		}

		@Override
		public void render(GuiGraphics graphics, float opacity) {
			super.render(graphics, opacity);
			int left = contentBox().roundedX() + (contentBox().roundedWidth() - SIZE) / 2;
			CrosshairTexture.draw(shapes, texture, left, contentBox().roundedY(), PIXEL_SIZE, opacity);
			shapes.submitShapes(graphics);
		}
	}
}
