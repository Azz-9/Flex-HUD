package me.Azz_9.flex_hud.client.gui.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTextureView;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Submits an already prepared text, such as the outline of a glowing sign, which
 * {@link GuiGraphicsExtractor} has no method for. The glyphs sharing a font texture are drawn by a
 * single render state.
 */
public final class GlyphBatch {
	private static final int FULL_BRIGHT = 15728880;

	private GlyphBatch() {
	}

	public static void submit(@NotNull GuiGraphicsExtractor graphics, Font.@NotNull PreparedText text) {
		ScreenRectangle textBounds = text.bounds();
		if (textBounds == null) return;

		Matrix3x2f pose = new Matrix3x2f(graphics.pose());
		ScreenRectangle scissor = graphics.scissorStack.peek();
		ScreenRectangle transformed = textBounds.transformMaxBounds(pose);
		ScreenRectangle bounds = scissor != null ? scissor.intersection(transformed) : transformed;

		Map<Source, List<TextRenderable>> glyphs = new LinkedHashMap<>();
		text.visit(new Font.GlyphVisitor() {
			@Override
			public void acceptRenderable(@NotNull TextRenderable renderable) {
				glyphs.computeIfAbsent(new Source(renderable.guiPipeline(), renderable.textureView()), source -> new ArrayList<>())
						.add(renderable);
			}
		});

		glyphs.forEach((source, renderables) -> graphics.guiRenderState.addGuiElement(new State(
				source.pipeline(),
				TextureSetup.singleTextureWithLightmap(source.texture(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST)),
				pose,
				renderables,
				scissor,
				bounds
		)));
	}

	private record Source(RenderPipeline pipeline, GpuTextureView texture) {
	}

	private record State(
			@NotNull RenderPipeline pipeline,
			@NotNull TextureSetup textureSetup,
			@NotNull Matrix3x2fc pose,
			@NotNull List<TextRenderable> glyphs,
			@Nullable ScreenRectangle scissorArea,
			@Nullable ScreenRectangle bounds
	) implements GuiElementRenderState {

		@Override
		public void buildVertices(@NotNull VertexConsumer consumer) {
			Matrix4f matrix = new Matrix4f().mul(pose);
			for (TextRenderable glyph : glyphs) {
				glyph.render(matrix, consumer, FULL_BRIGHT, true);
			}
		}
	}
}
