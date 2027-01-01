package me.azz_9.flex_hud.screen.crosshair;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;

import net.minecraft.client.gui.GuiGraphicsExtractor;

import me.azz_9.flex_hud.client.gui.render.QuadBatch;
import me.azz_9.flex_hud.module.vanilla.CrosshairTexture;
import me.azz_9.flex_hud.screen.RowButton;
import me.azz_9.flex_lib.client.config.gui.AbstractOptionControl;
import me.azz_9.flex_lib.client.style.PseudoState;
import me.azz_9.flex_lib.client.style.Sides;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.Border;
import me.azz_9.flex_lib.client.style.property.LineStyle;

/** A button that shows the crosshair and opens its editor. */
final class CrosshairControl extends AbstractOptionControl<int[][]> {

	private static final Border BORDER = Border.of(Length.px(1), LineStyle.SOLID, 0xff404040);
	private static final Border BORDER_HOVERED = Border.of(Length.px(1), LineStyle.SOLID, 0xffd0d0d0);

	CrosshairControl(CrosshairOption option) {
		super(new Preview(option));
	}

	/** The button always shows the value of the option. */
	@Override
	public void showValue(int[][] texture) {
	}

	private static final class Preview extends RowButton {
		private final CrosshairOption option;
		private final QuadBatch shapes = new QuadBatch();

		private Preview(CrosshairOption option) {
			this.option = option;
			declaredStyle().set(StyleProperties.BORDER, Sides.of(BORDER));
			declaredStyle().on(PseudoState.HOVER).set(StyleProperties.BORDER, Sides.of(BORDER_HOVERED));
		}

		@Override
		protected void activate() {
			super.activate();
			MINECRAFT.gui.setScreen(new CrosshairEditorScreen(option, MINECRAFT.gui.screen()));
		}

		@Override
		public void render(GuiGraphicsExtractor graphics, float opacity) {
			super.render(graphics, opacity);
			int margin = (SIZE - CrosshairTexture.SIZE) / 2;
			CrosshairTexture.draw(shapes, option.workingValue(), borderBox().roundedX() + margin, borderBox().roundedY() + margin, 1, opacity);
			shapes.submitShapes(graphics);
		}
	}
}
