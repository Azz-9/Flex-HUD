package me.Azz_9.flex_hud.client.gui.render;

import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.state.GuiElementRenderState;
import net.minecraft.util.FormattedCharSequence;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2f;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Submits an already prepared text, such as the outline of a glowing sign, which
 * {@link GuiGraphics} has no method for. The glyphs sharing a font texture are drawn by a
 * single render state.
 */
public final class GlyphBatch {
	private static final int FULL_BRIGHT = 15728880;

	private GlyphBatch() {
	}

	public static void submit(@NotNull GuiGraphics graphics, Font.@NotNull PreparedText text) {
		ScreenRectangle textBounds = text.bounds();
		if (textBounds == null) return;

		Matrix3x2f pose = new Matrix3x2f(graphics.pose());
		ScreenRectangle scissor = graphics.scissorStack.peek();
		ScreenRectangle transformed = textBounds.transformMaxBounds(pose);
		ScreenRectangle bounds = scissor != null ? scissor.intersection(transformed) : transformed;

		Map<Source, List<BakedGlyph.GlyphInstance>> glyphs = new LinkedHashMap<>();
		text.visit(new Font.GlyphVisitor() {
			@Override
			public void acceptGlyph(@NotNull BakedGlyph.GlyphInstance glyph) {
				glyphs.computeIfAbsent(new Source(glyph.glyph().guiPipeline(), glyph.glyph().textureView()), source -> new ArrayList<>())
						.add(glyph);
			}

			@Override
			public void acceptEffect(@NotNull BakedGlyph glyph, @NotNull BakedGlyph.Effect effect) {
				// the outline doesn't have any
			}
		});

		glyphs.forEach((source, renderables) -> graphics.guiRenderState.submitGuiElement(new State(
				source.pipeline(),
				TextureSetup.singleTextureWithLightmap(source.texture()),
				pose,
				renderables,
				scissor,
				bounds
		)));
	}

	// MC_COPY Partially copied from net.minecraft.client.gui.Font.drawInBatch8xOutline()
	public static @NotNull Font.PreparedText prepare8xTextOutline(@NotNull Font font, @NotNull FormattedCharSequence text, float x, float y, int outlineColor) {
		Font.PreparedTextBuilder outline = font.new PreparedTextBuilder(0, 0, outlineColor, false);

		for (int offsetX = -1; offsetX <= 1; offsetX++) {
			for (int offsetY = -1; offsetY <= 1; offsetY++) {
				if (offsetX == 0 && offsetY == 0) continue;

				float[] glyphX = {x};
				int finalOffsetX = offsetX;
				int finalOffsetY = offsetY;
				text.accept((position, style, codepoint) -> {
					GlyphInfo glyph = font.getFontSet(style.getFont()).getGlyphInfo(codepoint, font.filterFishyGlyphs);
					outline.x = glyphX[0] + finalOffsetX * glyph.getShadowOffset();
					outline.y = y + finalOffsetY * glyph.getShadowOffset();
					glyphX[0] += glyph.getAdvance(style.isBold());
					return outline.accept(position, style.withColor(outlineColor), codepoint);
				});
			}
		}

		return outline;
	}

	private record Source(RenderPipeline pipeline, GpuTextureView texture) {
	}

	private record State(
			@NotNull RenderPipeline pipeline,
			@NotNull TextureSetup textureSetup,
			@NotNull Matrix3x2f pose,
			@NotNull List<BakedGlyph.GlyphInstance> glyphs,
			@Nullable ScreenRectangle scissorArea,
			@Nullable ScreenRectangle bounds
	) implements GuiElementRenderState {

		@Override
		public void buildVertices(@NotNull VertexConsumer consumer, float z) {
			Matrix4f matrix = new Matrix4f().mul(pose).translate(0, 0, z);
			for (BakedGlyph.GlyphInstance glyph : glyphs) {
				glyph.glyph().renderChar(glyph, matrix, consumer, FULL_BRIGHT, true);
			}
		}
	}
}
