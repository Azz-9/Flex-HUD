package me.Azz_9.flex_hud.client.gui.render;

import static me.Azz_9.flex_hud.CommonClass.MINECRAFT;

import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;

import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

import java.util.Arrays;

/**
 * Collects many quads and draws them at once, instead of one call per shape. A batch holds either
 * plain colored quads or sprites of the GUI atlas, never both. The instance is meant to be reused
 * from one frame to the next.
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
		count++;
	}

	/**
	 * Draws the colored quads with the current pose and scissor, then empties the batch.
	 */
	public void submitShapes(@NotNull GuiGraphics graphics) {
		submitShapes(graphics, RenderType.gui());
	}

	/**
	 * Same as {@link #submitShapes(GuiGraphics)} with another untextured render type, to change
	 * how the quads are blended.
	 */
	public void submitShapes(@NotNull GuiGraphics graphics, @NotNull RenderType renderType) {
		if (count == 0) return;
		submit(graphics, renderType, false);
	}

	/**
	 * Draws the sprites with the current pose and scissor, then empties the batch.
	 */
	public void submitSprites(@NotNull GuiGraphics graphics) {
		if (count == 0) return;
		submit(graphics, RenderType.guiTextured(guiAtlas().location()), true);
	}

	public static TextureAtlas guiAtlas() {
		return (TextureAtlas) MINECRAFT.getTextureManager().getTexture(GUI_ATLAS);
	}

	private void submit(GuiGraphics graphics, RenderType renderType, boolean textured) {
		Matrix4f pose = graphics.pose().last().pose();
		VertexConsumer consumer = graphics.bufferSource.getBuffer(renderType);

		for (int quad = 0; quad < count; quad++) {
			int i = quad * FLOATS_PER_QUAD;
			float x0 = quads[i], y0 = quads[i + 1], x1 = quads[i + 2], y1 = quads[i + 3];
			float u0 = quads[i + 4], v0 = quads[i + 5], u1 = quads[i + 6], v1 = quads[i + 7];
			int color = colors[quad];

			vertex(consumer, pose, x0, y0, u0, v0, color, textured);
			vertex(consumer, pose, x0, y1, u0, v1, color, textured);
			vertex(consumer, pose, x1, y1, u1, v1, color, textured);
			vertex(consumer, pose, x1, y0, u1, v0, color, textured);
		}
		count = 0;
	}

	private static void vertex(VertexConsumer consumer, Matrix4f pose, float x, float y, float u, float v, int color, boolean textured) {
		VertexConsumer vertex = consumer.addVertex(pose, x, y, 0);
		if (textured) vertex.setUv(u, v);
		vertex.setColor(color);
	}
}
