package me.azz_9.flex_hud.module.hud.text;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.START;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;
import java.math.RoundingMode;

import me.azz_9.flex_hud.client.modules.hud.DisplayMode;
import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.TextHudModule;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexText;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.client.config.options.EnumOption;
import me.azz_9.flex_lib.client.config.options.IntSliderOption;
import me.azz_9.flex_lib.client.style.Sides;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.Display;
import me.azz_9.flex_lib.client.style.property.FlexDirection;
import me.azz_9.flex_lib.config.ConfigEntry;

/** Where the player is, and the direction they face. */
public final class Coordinates extends TextHudModule {

	private static final int LINE_HEIGHT = 10;
	private static final int DIRECTION_GAP = 24;
	private static final int DIRECTION_INDENT = 8;

	private static final Vec3 PREVIEW_POSITION = new Vec3(12, 73, -48);
	private static final float PREVIEW_YAW = 45;

	private final ConfigEntry<Boolean> showY = config().boolEntry("showY", true);
	private final ConfigEntry<Integer> numberOfDigits = config().intEntry("numberOfDigits", 0, 0, 14);
	private final ConfigEntry<Boolean> showDirection = config().boolEntry("showDirection", true);
	private final ConfigEntry<Boolean> directionAbbreviation = config().boolEntry("directionAbbreviation", true);
	private final ConfigEntry<DisplayMode> displayMode = config().enumEntry("displayMode", DisplayMode.VERTICAL);

	private final Line x = new Line();
	private final Line y = new Line();
	private final Line z = new Line();
	private final Line axisX = new Line();
	private final Line facing = new Line();
	private final Line axisZ = new Line();
	private final Line horizontal = new Line();

	private @Nullable Shape shape;

	public Coordinates() {
		super("coordinates", HudPlacement.at(2, 15, START, START));
	}

	@Override
	protected boolean isShown(HudContext context) {
		return super.isShown(context) && (context.preview() || MINECRAFT.player != null);
	}

	@Override
	protected void updateContent(HudContext context) {
		LocalPlayer player = context.preview() ? null : MINECRAFT.player;
		show(
				player == null ? PREVIEW_POSITION : player.position(),
				player == null ? PREVIEW_YAW : player.getVisualRotationYInDegrees()
		);
	}

	void show(Vec3 position, float yaw) {
		Shape newShape = new Shape(displayMode.value(), showY.value(), showDirection.value());
		if (!newShape.equals(shape)) {
			shape = newShape;
			build(newShape);
		}

		String xText = "X: " + rounded(position.x);
		String yText = "Y: " + rounded(position.y);
		String zText = "Z: " + rounded(position.z);
		Direction direction = Direction.of(yaw);
		String directionText = Component.translatable((directionAbbreviation.value()
				? "flex_hud.coordinates.hud.direction_abbr."
				: "flex_hud.coordinates.hud.direction.") + direction.key).getString();

		if (newShape.mode == DisplayMode.HORIZONTAL) {
			horizontal.setText("(" + xText + (newShape.withY ? "; " + yText : "") + "; " + zText + ")"
					+ (newShape.withDirection ? " " + directionText : ""));
			return;
		}
		x.setText(xText);
		y.setText(yText);
		z.setText(zText);
		axisX.setText(direction.axisX);
		facing.setText(directionText);
		axisZ.setText(direction.axisZ);
	}

	private String rounded(double coordinate) {
		return BigDecimal.valueOf(coordinate).setScale(numberOfDigits.value(), RoundingMode.FLOOR).toString();
	}

	/** Puts the lines of {@code shape} in the box. */
	private void build(Shape shape) {
		Div content = box().content();
		content.removeAll();
		if (shape.mode == DisplayMode.HORIZONTAL) {
			content.declaredStyle().set(StyleProperties.DISPLAY, Display.BLOCK);
			horizontal.setHeight(MINECRAFT.font.lineHeight);
			content.add(horizontal);
			return;
		}

		content.declaredStyle()
				.set(StyleProperties.DISPLAY, Display.FLEX)
				.set(StyleProperties.COLUMN_GAP, Length.px(DIRECTION_GAP));
		content.add(shape.withY ? column(x, y, z) : column(x, z));
		if (shape.withDirection) {
			// with only two lines, the direction is between them
			facing.declaredStyle().set(StyleProperties.MARGIN, shape.withY
					? Sides.of(Length.zero())
					: Sides.of(Length.px(-LINE_HEIGHT / 2f), Length.zero(), Length.px(-LINE_HEIGHT / 2f), Length.px(DIRECTION_INDENT)));
			content.add(column(axisX, facing, axisZ));
		}
	}

	private static Div column(Line... lines) {
		Div column = new Div();
		column.declaredStyle()
				.set(StyleProperties.DISPLAY, Display.FLEX)
				.set(StyleProperties.FLEX_DIRECTION, FlexDirection.COLUMN);
		column.addAll(lines);
		return column;
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		super.addOptions(options);
		options.add(BooleanOption.builder(showY).label(label("show_y")));
		BooleanOption showDirectionOption = options.add(BooleanOption.builder(showDirection).label(label("show_direction")));
		options.add(BooleanOption.builder(directionAbbreviation).label(label("direction_abbreviation")).dependsOn(showDirectionOption));
		options.add(IntSliderOption.builder(numberOfDigits).label(label("number_of_digits")));
		options.add(EnumOption.builder(displayMode).label(label("orientation")));
	}

	/** What decides which lines there are. */
	private record Shape(DisplayMode mode, boolean withY, boolean withDirection) {
	}

	private static final class Line extends Div {
		private final FlexText text = addTextLiteral("");
		private String shown = "";

		private Line() {
			setHeight(LINE_HEIGHT);
		}

		private void setHeight(int height) {
			declaredStyle().set(StyleProperties.HEIGHT, Length.px(height));
		}

		private void setText(String newText) {
			if (newText.equals(shown)) return;
			shown = newText;
			text.setTextLiteral(newText);
		}
	}

	/** The eight directions, in the order of the yaw, with the side each axis grows to. */
	private enum Direction {
		SOUTH("south", "", "+"),
		SOUTH_WEST("south_west", "-", "+"),
		WEST("west", "-", ""),
		NORTH_WEST("north_west", "-", "-"),
		NORTH("north", "", "-"),
		NORTH_EAST("north_east", "+", "-"),
		EAST("east", "+", ""),
		SOUTH_EAST("south_east", "+", "+");

		private static final Direction[] VALUES = values();

		private final String key;
		private final String axisX;
		private final String axisZ;

		Direction(String key, String axisX, String axisZ) {
			this.key = key;
			this.axisX = axisX;
			this.axisZ = axisZ;
		}

		private static Direction of(float yaw) {
			return VALUES[Math.floorMod((int) Math.floor(yaw / 45 + 0.5), VALUES.length)];
		}
	}
}
