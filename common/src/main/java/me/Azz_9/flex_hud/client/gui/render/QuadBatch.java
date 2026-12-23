package me.Azz_9.flex_hud.client.gui.render;

import static me.Azz_9.flex_hud.CommonClass.MINECRAFT;

import com.mojang.blaze3d.pipeline.RenderPipeline;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;

import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3x2f;

import java.util.Arrays;

/**
 * Collects many quads and submits them as a single GUI render state, instead of one render state
 * per shape. A batch holds either plain colored quads or sprites of the GUI atlas, never both.
 * The instance is meant to be reused from one frame to the next.
 */
public final class QuadBatch {
	// x0, y0, x1, y1, u0, v0, u1, v1
	private static final int FLOATS_PER_QUAD = 8;

	private static final int OPAQUE_WHITE = 0xFFFFFFFF;
	// Some server resource packs (e.g. ManaCube) override core/gui.fsh to discard the pure white
	// pixels, one blue level less is enough to be drawn and can't be seen
	private static final int ALMOST_WHITE = 0xFFFFFFFE;

	private static final ResourceLocation GUI_ATLAS = ResourceLocation.withDefaultNamespace("textures/atlas/gui.png");

	private float[] quads = new float[32 * FLOATS_PER_QUAD];
	private int[] colors = new int[32];
	private int count;
	private float minX, minY, maxX, maxY;

	/**
	 * Adds a colored rectangle and, if requested, its drop shadow (same color rule as the font).
	 */
	public void rect(float x0, float y0, float x1, float y1, int color, boolean shadow, float shadowX, float shadowY) {
		if (shadow) {
			add(x0 + shadowX, y0 + shadowY, x1 + shadowX, y1 + shadowY, 0, 0, 0, 0, ARGB.scaleRGB(color, 0.25f));
		}
		add(x0, y0, x1, y1, 0, 0, 0, 0, color == OPAQUE_WHITE ? ALMOST_WHITE : color);
	}

	public void sprite(@NotNull TextureAtlasSprite sprite, float x, float y, float width, float height, int color) {
		add(x, y, x + width, y + height, sprite.getU0(), sprite.getV0(), sprite.getU1(), sprite.getV1(), color);
	}

	private void add(float x0, float y0, float x1, float y1, float u0, float v0, float u1, float v1, int color) {
		if (ARGB.alpha(color) == 0) return;

		if (count == colors.length) {
			colors = Arrays.copyOf(colors, count * 2);
			quads = Arrays.copyOf(quads, count * 2 * FLOATS_PER_QUAD);
		}

		int i = count * FLOATS_PER_QUAD;
		quads[i] = x0;
		quads[i + 1] = y0;
		quads[i + 2] = x1;
		quads[i + 3] = y1;
		quads[i + 4] = u0;
		quads[i + 5] = v0;
		quads[i + 6] = u1;
		quads[i + 7] = v1;
		colors[count] = color;

		if (count == 0) {
			minX = x0;
			minY = y0;
			maxX = x1;
			maxY = y1;
		} else {
			minX = Math.min(minX, x0);
			minY = Math.min(minY, y0);
			maxX = Math.max(maxX, x1);
			maxY = Math.max(maxY, y1);
		}
		count++;
	}

	/**
	 * Submits the colored quads with the current pose and scissor, then empties the batch.
	 */
	public void submitShapes(@NotNull GuiGraphics graphics) {
		submitShapes(graphics, RenderPipelines.GUI);
	}

	/**
	 * Same as {@link #submitShapes(GuiGraphics)} with another untextured pipeline, to change
	 * how the quads are blended.
	 */
	public void submitShapes(@NotNull GuiGraphics graphics, @NotNull RenderPipeline pipeline) {
		if (count == 0) return;
		submit(graphics, pipeline, TextureSetup.noTexture(), false);
	}

	/**
	 * Submits the sprites with the current pose and scissor, then empties the batch.
	 */
	public void submitSprites(@NotNull GuiGraphics graphics) {
		if (count == 0) return;
		AbstractTexture texture = guiAtlas();
		submit(graphics, RenderPipelines.GUI_TEXTURED, TextureSetup.singleTexture(texture.getTextureView()), true);
	}

	public static TextureAtlas guiAtlas() {
		return (TextureAtlas) MINECRAFT.getTextureManager().getTexture(GUI_ATLAS);
	}

	private void submit(GuiGraphics graphics, RenderPipeline pipeline, TextureSetup textureSetup, boolean textured) {
		// the pose stack keeps changing after this call, the render state needs its own copy
		Matrix3x2f pose = new Matrix3x2f(graphics.pose());
		ScreenRectangle scissor = graphics.scissorStack.peek();

		int left = (int) Math.floor(minX);
		int top = (int) Math.floor(minY);
		ScreenRectangle bounds = new ScreenRectangle(left, top, (int) Math.ceil(maxX) - left, (int) Math.ceil(maxY) - top)
				.transformMaxBounds(pose);
		if (scissor != null) {
			bounds = scissor.intersection(bounds);
		}

		graphics.guiRenderState.submitGuiElement(new QuadBatchRenderState(
				pipeline,
				textureSetup,
				pose,
				Arrays.copyOf(quads, count * FLOATS_PER_QUAD),
				Arrays.copyOf(colors, count),
				textured,
				scissor,
				bounds
		));
		count = 0;
	}
}
