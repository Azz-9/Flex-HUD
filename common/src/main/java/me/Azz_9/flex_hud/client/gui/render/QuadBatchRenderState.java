package me.Azz_9.flex_hud.client.gui.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.state.GuiElementRenderState;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2f;

/**
 * Immutable snapshot of a {@link QuadBatch}.
 */
record QuadBatchRenderState(
		@NotNull RenderPipeline pipeline,
		@NotNull TextureSetup textureSetup,
		@NotNull Matrix3x2f pose,
		float[] quads,
		int[] colors,
		boolean textured,
		@Nullable ScreenRectangle scissorArea,
		@Nullable ScreenRectangle bounds
) implements GuiElementRenderState {

	@Override
	public void buildVertices(@NotNull VertexConsumer consumer, float z) {
		for (int quad = 0; quad < colors.length; quad++) {
			int i = quad * 8;
			float x0 = quads[i], y0 = quads[i + 1], x1 = quads[i + 2], y1 = quads[i + 3];
			float u0 = quads[i + 4], v0 = quads[i + 5], u1 = quads[i + 6], v1 = quads[i + 7];
			int color = colors[quad];

			vertex(consumer, x0, y0, z, u0, v0, color);
			vertex(consumer, x0, y1, z, u0, v1, color);
			vertex(consumer, x1, y1, z, u1, v1, color);
			vertex(consumer, x1, y0, z, u1, v0, color);
		}
	}

	private void vertex(@NotNull VertexConsumer consumer, float x, float y, float z, float u, float v, int color) {
		VertexConsumer vertex = consumer.addVertexWith2DPose(pose, x, y, z);
		if (textured) vertex.setUv(u, v);
		vertex.setColor(color);
	}
}
