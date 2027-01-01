package me.azz_9.flex_hud.module.hud.strip;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.CENTER;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.END;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;

import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;

import java.util.stream.IntStream;

import me.azz_9.flex_hud.client.gui.render.CachedLabel;
import me.azz_9.flex_hud.client.gui.render.QuadBatch;
import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.TextHudModule;
import me.azz_9.flex_lib.client.component.FlexElement;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.config.ConfigEntry;

/** How far up or down the player looks, on a vertical strip. */
public final class PitchDisplay extends TextHudModule {

	private static final int HEIGHT = 150;
	/** Without the degrees and the marker. */
	private static final int STRIP_WIDTH = 34;
	/** With the space after it. */
	private static final float MARKER_WIDTH = 8.5f;
	private static final int DEGREES_GAP = 2;
	private static final float ANGLE_SCALE = 0.75f;

	/** From -135 to 135, every 45 degrees. */
	private static final CachedLabel[] ANGLES = IntStream.rangeClosed(-3, 3)
			.mapToObj(step -> new CachedLabel(Component.literal(String.valueOf(step * 45))))
			.toArray(CachedLabel[]::new);

	private final ConfigEntry<Boolean> displayWhenElytraIsEquipped = config().boolEntry("displayWhenElytraIsEquipped", false);
	private final ConfigEntry<Boolean> showMarker = config().boolEntry("showMarker", true);
	private final Degrees degrees = new Degrees(config());

	private final Strip strip = new Strip();

	public PitchDisplay() {
		super("pitch_display", HudPlacement.at(0, 0, END, CENTER));
		strip.declaredStyle().set(StyleProperties.HEIGHT, Length.px(HEIGHT));
		box().content().add(strip);
	}

	@Override
	protected boolean isShown(HudContext context) {
		if (!super.isShown(context)) return false;
		if (context.preview()) return true;
		LocalPlayer player = MINECRAFT.player;
		return player != null
				&& (!displayWhenElytraIsEquipped.value() || player.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA));
	}

	@Override
	protected void update(HudContext context) {
		LocalPlayer player = MINECRAFT.player;
		strip.update(context.preview() || player == null ? 0 : -player.getXRot(), textColor(context));
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		super.addOptions(options);
		options.add(BooleanOption.builder(displayWhenElytraIsEquipped).label(label("display_when_elytra_equipped")));
		options.add(BooleanOption.builder(showMarker).label(label("show_marker")));
		degrees.addOptions(options, label("show_degrees"), label("degrees_decimals"));
	}

	/** It changes each time the player looks elsewhere: it draws itself, in a few batches, rather than having elements. */
	private final class Strip extends FlexElement {
		private final QuadBatch shapes = new QuadBatch();
		private float pitch;
		private int color;
		private @Nullable CachedLabel degreesLabel;
		private float degreesWidth;
		private float markerWidth;

		/** @param upwardPitch how far up the player looks, in degrees */
		private void update(float upwardPitch, int newColor) {
			pitch = (-upwardPitch % 360 + 360) % 360;
			color = newColor;
			degreesLabel = degrees.isShown() ? degrees.label(upwardPitch) : null;
			degreesWidth = degreesLabel != null ? degreesLabel.width() * Degrees.SCALE + DEGREES_GAP : 0;
			markerWidth = showMarker.value() ? MARKER_WIDTH : 0;
			declaredStyle().set(StyleProperties.WIDTH, Length.px((int) (degreesWidth + markerWidth + STRIP_WIDTH)));
		}

		@Override
		public void render(GuiGraphicsExtractor graphics, float opacity) {
			super.render(graphics, opacity);
			Matrix3x2fStack pose = graphics.pose();
			pose.pushMatrix();
			pose.translate(contentBox().roundedX(), contentBox().roundedY());
			graphics.enableScissor(0, 0, Math.round(contentBox().width()), HEIGHT);

			float textY = (HEIGHT - MINECRAFT.font.lineHeight) / 2f;
			if (degreesLabel != null) degreesLabel.draw(graphics, 0, textY, Degrees.SCALE, color, hasShadow());
			if (showMarker.value()) addMarker(degreesWidth, textY);
			drawAngles(graphics, degreesWidth + markerWidth);
			shapes.submitShapes(graphics);

			graphics.disableScissor();
			pose.popMatrix();
		}

		/** Same shape as the "▶" glyph scaled by (0.5, 1). */
		private void addMarker(float x, float y) {
			// all the shadows first, so they never cover a row of the marker
			if (hasShadow()) addMarkerRows(x + 0.5f, y + 1, ARGB.scaleRGB(color, 0.25f));
			addMarkerRows(x, y, color);
		}

		private void addMarkerRows(float x, float y, int rowColor) {
			for (int row = 1; row <= 5; row++) {
				int width = 3 - Math.abs(row - 3);
				shapes.rect(x, y + row, x + width, y + row + 1, rowColor, false, 0, 0);
			}
		}

		/** A line every 15 degrees, longer and with its angle every 45 degrees. */
		private void drawAngles(GuiGraphicsExtractor graphics, float x) {
			boolean shadow = hasShadow();
			float angleHeight = MINECRAFT.font.lineHeight * ANGLE_SCALE;

			for (int angle = -165; angle <= 165; angle += 15) {
				float difference = AngleStrip.difference(-angle, pitch);
				if (!AngleStrip.isVisible(difference)) continue;

				float y = AngleStrip.position(difference, HEIGHT);
				int angleColor = ARGB.color(AngleStrip.alpha(y, HEIGHT), color);

				if (angle % 45 == 0 && Math.abs(angle) <= 135) {
					// same shape as the "|" glyph rotated by 90° and scaled by 1.25
					shapes.rect(x + 0.25f, y - 1.25f, x + 9, y, angleColor, shadow, 1.25f, 1.25f);
					ANGLES[(angle + 135) / 45].draw(graphics, x + 14, y - angleHeight / 2, ANGLE_SCALE, angleColor, shadow);
				} else {
					// same shape as the "|" glyph rotated by 90° and scaled by 0.75
					shapes.rect(x + 0.35f, y - 0.75f, x + 5.6f, y, angleColor, shadow, 0.75f, 0.75f);
				}
			}
		}
	}
}
