package me.azz_9.flex_hud.module.hud.text;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.END;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.START;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;

import org.joml.Matrix3x2fStack;

import java.util.function.Function;
import java.util.function.IntSupplier;

import me.azz_9.flex_hud.client.config.FlexHudConfig;
import me.azz_9.flex_hud.client.tickables.ChromaColorTickable;
import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_hud.module.hud.HudBox;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.TextHudModule;
import me.azz_9.flex_hud.utils.CpsUtils;
import me.azz_9.flex_lib.client.FlexColors;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexElement;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.client.config.options.ColorOption;
import me.azz_9.flex_lib.client.graphics.FlexGraphics;
import me.azz_9.flex_lib.client.style.Sides;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.AlignItems;
import me.azz_9.flex_lib.client.style.property.Display;
import me.azz_9.flex_lib.client.style.property.FlexDirection;
import me.azz_9.flex_lib.config.ConfigEntry;

/** The keys to move and the buttons of the mouse, that light up when they are pressed. */
public final class KeyStrokes extends TextHudModule {

	private static final int KEY_SIZE = 22;
	private static final int JUMP_HEIGHT = KEY_SIZE / 2;
	private static final int BUTTON_WIDTH = KEY_SIZE * 3 / 2;
	/** Between the keys and around them, where their borders are. */
	private static final int GAP = 1;
	private static final int ROW_WIDTH = KEY_SIZE * 3 + GAP * 2;
	/** The same without the buttons of the mouse, for the module not to move when the player hides them. */
	private static final int HEIGHT = KEY_SIZE * 3 + JUMP_HEIGHT + GAP * 5;

	private static final float CPS_SCALE = 0.7f;
	private static final float FADE_IN = 100;
	private static final float FADE_OUT = 400;

	private final ConfigEntry<Boolean> chromaPressed = config().boolEntry("chromaColorPressed", false);
	private final ConfigEntry<Integer> colorPressed = FlexHudConfig.colorEntry(config(), "colorPressed", 0xff323232);
	private final ConfigEntry<Boolean> drawBackgroundPressed = config().boolEntry("drawBackgroundPressed", true);
	private final ConfigEntry<Integer> backgroundColorPressed = FlexHudConfig.colorEntry(config(), "backgroundColorPressed", 0xffffffff);
	private final ConfigEntry<Boolean> showBorder = config().boolEntry("showBorder", false);
	private final ConfigEntry<Integer> borderColor = FlexHudConfig.colorEntry(config(), "borderColor", 0xffffffff);
	private final ConfigEntry<Boolean> displayCps = config().boolEntry("displayCps", true);
	private final ConfigEntry<Boolean> useArrow = config().boolEntry("useArrow", false);

	private final Div buttons = row(
			new Button("LMB", options -> options.keyAttack, CpsUtils::getLeftCps),
			new Button("RMB", options -> options.keyUse, CpsUtils::getRightCps)
	);

	/** That of the module, for the keys to mix it with that of a pressed key. */
	private int releasedColor;

	public KeyStrokes() {
		super("key_strokes", HudPlacement.at(-5, 68, END, START), FlexColors.WHITE, true);

		Div keys = new Div();
		keys.declaredStyle()
				.set(StyleProperties.DISPLAY, Display.FLEX)
				.set(StyleProperties.FLEX_DIRECTION, FlexDirection.COLUMN)
				.set(StyleProperties.ALIGN_ITEMS, AlignItems.CENTER)
				.set(StyleProperties.WIDTH, Length.px(ROW_WIDTH + GAP * 2))
				.set(StyleProperties.HEIGHT, Length.px(HEIGHT))
				.set(StyleProperties.PADDING, Sides.of(Length.px(GAP)))
				.set(StyleProperties.ROW_GAP, Length.px(GAP));
		keys.addAll(
				new MovementKey("▲", options -> options.keyUp),
				row(
						new MovementKey("◀", options -> options.keyLeft),
						new MovementKey("▼", options -> options.keyDown),
						new MovementKey("▶", options -> options.keyRight)
				),
				new JumpKey(),
				buttons
		);
		box().content().add(keys);
	}

	private static Div row(Key... keys) {
		Div row = new Div();
		row.declaredStyle()
				.set(StyleProperties.DISPLAY, Display.FLEX)
				// what the keys leave: a pixel more between the buttons
				.set(StyleProperties.COLUMN_GAP, Length.px((ROW_WIDTH - keys.length * keys[0].width) / (keys.length - 1f)));
		row.addAll(keys);
		return row;
	}

	/** Each key has its own colors, that depend on whether it is pressed, and its own background. */
	@Override
	protected void applyLook(HudBox box, HudContext context) {
		releasedColor = textColor(context);
	}

	@Override
	protected void update(HudContext context) {
		buttons.declaredStyle().set(StyleProperties.DISPLAY, displayCps.value() ? Display.FLEX : Display.NONE);
	}

	@Override
	protected void addTextOptions(ModuleOptions options) {
		super.addTextOptions(options);
		BooleanOption chromaOption = options.add(BooleanOption.builder(chromaPressed).label(label("chroma_color_pressed")));
		options.add(ColorOption.builder(colorPressed).label(label("color_pressed")).dependsOn(chromaOption, false));
	}

	@Override
	protected void addBackgroundOptions(ModuleOptions options) {
		super.addBackgroundOptions(options);
		BooleanOption backgroundOption = options.add(BooleanOption.builder(drawBackgroundPressed).label(label("show_background_pressed")));
		options.add(ColorOption.builder(backgroundColorPressed).label(label("background_color_pressed")).dependsOn(backgroundOption));
		BooleanOption borderOption = options.add(BooleanOption.builder(showBorder).label(label("show_border")));
		options.add(ColorOption.builder(borderColor).label(label("border_color")).dependsOn(borderOption));
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		super.addOptions(options);
		options.add(BooleanOption.builder(displayCps).label(label("display_cps")));
		options.add(BooleanOption.builder(useArrow).label(label("use_arrow")));
	}

	/** How much a key is lit, from 0 to 1: it lights up when it is pressed and goes out more slowly. */
	static final class Fade {
		private boolean pressed;
		private long changeTime = Long.MIN_VALUE / 2;

		float update(boolean nowPressed, long now) {
			if (nowPressed != pressed) {
				pressed = nowPressed;
				changeTime = now;
			}
			float elapsed = now - changeTime;
			return pressed ? Math.min(1, elapsed / FADE_IN) : 1 - Math.min(1, elapsed / FADE_OUT);
		}
	}

	/** It changes at each frame when it is pressed: it draws itself rather than having a style. */
	private abstract class Key extends FlexElement {
		private final int width;
		private final int height;
		/** The options of the game do not exist yet when the module is created. */
		private final Function<Options, KeyMapping> mapping;
		private final Fade fade = new Fade();

		private Key(int width, int height, Function<Options, KeyMapping> mapping) {
			this.width = width;
			this.height = height;
			this.mapping = mapping;
			declaredStyle()
					.set(StyleProperties.WIDTH, Length.px(width))
					.set(StyleProperties.HEIGHT, Length.px(height))
					.set(StyleProperties.FLEX_SHRINK, 0f);
		}

		final KeyMapping mapping() {
			return mapping.apply(MINECRAFT.options);
		}

		/** Draws what is on the key. */
		abstract void renderLabel(GuiGraphicsExtractor graphics, int x, int y, int color);

		@Override
		public void render(GuiGraphicsExtractor graphics, float opacity) {
			super.render(graphics, opacity);
			int x = contentBox().roundedX();
			int y = contentBox().roundedY();
			float lit = fade.update(mapping().isDown(), System.currentTimeMillis());

			FlexGraphics.fill(graphics, x, y, x + width, y + height, background());
			if (drawBackgroundPressed.value()) {
				FlexGraphics.fill(graphics, x, y, x + width, y + height, ARGB.color(lit / 2, backgroundColorPressed.value()));
			}
			if (showBorder.value()) {
				FlexGraphics.outline(graphics, x - GAP, y - GAP, width + GAP * 2, height + GAP * 2, GAP, borderColor.value());
			}

			int pressedColor = chromaPressed.value() ? ChromaColorTickable.getColor() : colorPressed.value();
			renderLabel(graphics, x, y, ARGB.srgbLerp(lit, releasedColor, pressedColor));
		}

		/** Writes a text in the middle of the width of the key, even between two pixels. */
		final void text(GuiGraphicsExtractor graphics, Component text, int x, float y, float scale, int color) {
			Font font = MINECRAFT.font;
			Matrix3x2fStack pose = graphics.pose();
			pose.pushMatrix();
			pose.translate(x + (width - font.width(text) * scale) / 2, y);
			pose.scale(scale);
			graphics.text(font, text, 0, 0, color, hasShadow());
			pose.popMatrix();
		}
	}

	private final class MovementKey extends Key {
		private final Component arrow;

		private MovementKey(String arrow, Function<Options, KeyMapping> mapping) {
			super(KEY_SIZE, KEY_SIZE, mapping);
			this.arrow = Component.literal(arrow);
		}

		@Override
		void renderLabel(GuiGraphicsExtractor graphics, int x, int y, int color) {
			Component label = useArrow.value() ? arrow : mapping().getTranslatedKeyMessage();
			text(graphics, label, x, y + (KEY_SIZE - MINECRAFT.font.lineHeight) / 2f, 1, color);
		}
	}

	/** With a line instead of a text. */
	private final class JumpKey extends Key {
		private static final int LINE_WIDTH = ROW_WIDTH / 2;
		private static final int LINE_HEIGHT = 2;

		private JumpKey() {
			super(ROW_WIDTH, JUMP_HEIGHT, options -> options.keyJump);
		}

		@Override
		void renderLabel(GuiGraphicsExtractor graphics, int x, int y, int color) {
			int left = x + (ROW_WIDTH - LINE_WIDTH) / 2;
			int top = y + JUMP_HEIGHT / 2 - LINE_HEIGHT;
			FlexGraphics.fill(graphics, left + 1, top + 1, left + LINE_WIDTH + 1, top + LINE_HEIGHT + 1, FlexColors.getShadowColor(color));
			FlexGraphics.fill(graphics, left, top, left + LINE_WIDTH, top + LINE_HEIGHT, color);
		}
	}

	/** A button of the mouse, with its clicks per second. */
	private final class Button extends Key {
		private static final int NAME_Y = 4;
		private static final int CPS_Y = 14;

		private final Component name;
		private final IntSupplier cps;
		private int shownCps;
		private Component cpsText = cpsText(0);

		private Button(String name, Function<Options, KeyMapping> mapping, IntSupplier cps) {
			super(BUTTON_WIDTH, KEY_SIZE, mapping);
			this.name = Component.literal(name);
			this.cps = cps;
		}

		private static Component cpsText(int cps) {
			return Component.literal(cps + " CPS");
		}

		@Override
		void renderLabel(GuiGraphicsExtractor graphics, int x, int y, int color) {
			int newCps = cps.getAsInt();
			if (newCps != shownCps) {
				shownCps = newCps;
				cpsText = cpsText(newCps);
			}
			text(graphics, name, x, y + NAME_Y, 1, color);
			text(graphics, cpsText, x, y + CPS_Y, CPS_SCALE, color);
		}
	}
}
