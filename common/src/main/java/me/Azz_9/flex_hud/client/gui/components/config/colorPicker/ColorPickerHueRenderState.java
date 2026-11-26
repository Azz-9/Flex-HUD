package me.Azz_9.flex_hud.client.gui.components.config.colorPicker;

import static me.Azz_9.flex_hud.Constants.MOD_ID;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;

import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2fc;

public record ColorPickerHueRenderState(
		Matrix3x2fc pose,
		int x0, int y0,
		int x1, int y1,
		@Nullable ScreenRectangle scissorArea,
		@Nullable ScreenRectangle bounds
) implements GuiElementRenderState {

	public static final GuiPipeline COLOR_PICKER_HUE = GuiPipeline.of(() -> RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
			.withLocation(Identifier.fromNamespaceAndPath(MOD_ID, "pipeline/color_picker_hue"))
			.withBindGroupLayout(BindGroupLayouts.PROJECTION)
			.withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
			.withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
			.withPrimitiveTopology(PrimitiveTopology.QUADS)
			.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
			.withVertexShader(Identifier.withDefaultNamespace("core/gui"))
			.withFragmentShader(Identifier.fromNamespaceAndPath(MOD_ID, "core/color_picker_hue"))
			.withCull(false)
			.build());

	public ColorPickerHueRenderState(Matrix3x2fc pose, int x0, int y0, int x1, int y1, @Nullable ScreenRectangle scissorArea) {
		this(pose, x0, y0, x1, y1, scissorArea, getBounds(x0, y0, x1, y1, pose, scissorArea));
	}

	@Override
	public void buildVertices(VertexConsumer consumer) {
		consumer.addVertexWith2DPose(this.pose, this.x0, this.y0)
				.setColor(ARGB.color(255, 0, 255, 255));

		consumer.addVertexWith2DPose(this.pose, this.x0, this.y1)
				.setColor(ARGB.color(255, 255, 255, 255));

		consumer.addVertexWith2DPose(this.pose, this.x1, this.y1)
				.setColor(ARGB.color(255, 255, 255, 255));

		consumer.addVertexWith2DPose(this.pose, this.x1, this.y0)
				.setColor(ARGB.color(255, 0, 255, 255));
	}

	@Override
	public @NotNull GuiPipeline pipeline() {
		return COLOR_PICKER_HUE;
	}

	@Override
	public @NotNull TextureSetup textureSetup() {
		return TextureSetup.noTexture();
	}

	@Override
	public @Nullable ScreenRectangle scissorArea() {
		return this.scissorArea;
	}

	private static @Nullable ScreenRectangle getBounds(int x0, int y0, int x1, int y1, Matrix3x2fc pose, @Nullable ScreenRectangle scissorArea) {
		ScreenRectangle bounds = new ScreenRectangle(x0, y0, x1 - x0, y1 - y0).transformMaxBounds(pose);

		return scissorArea != null
				? scissorArea.intersection(bounds)
				: bounds;
	}
}
