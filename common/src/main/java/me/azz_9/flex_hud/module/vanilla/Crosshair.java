package me.azz_9.flex_hud.module.vanilla;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;

import org.joml.Matrix3x2fStack;

import me.azz_9.flex_hud.client.gui.render.QuadBatch;
import me.azz_9.flex_hud.module.Module;
import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_hud.screen.crosshair.CrosshairOption;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.client.config.options.DecimalSliderOption;
import me.azz_9.flex_lib.config.ConfigEntry;

/** A crosshair drawn by the player, that CrosshairMixin puts in the place of the one of the game. */
public final class Crosshair extends Module {

	private static final float MIN_SCALE = 0.25f;
	private static final float MAX_SCALE = 5;

	private final ConfigEntry<Float> scale = config().floatEntry("scale", 1);
	private final ConfigEntry<int[][]> texture = CrosshairTexture.entry(config(), "pixels");
	private final ConfigEntry<Boolean> disableBlending = config().boolEntry("disableBlending", false);

	// reused every frame
	private final QuadBatch shapes = new QuadBatch();

	public Crosshair() {
		super("crosshair", false);
	}

	/** Whether it has its own colors, whatever is behind it. */
	public boolean isBlendingDisabled() {
		return disableBlending.value();
	}

	public void render(GuiGraphicsExtractor graphics) {
		Matrix3x2fStack pose = graphics.pose();
		pose.pushMatrix();
		pose.translate(graphics.guiWidth() / 2f, graphics.guiHeight() / 2f);
		pose.scale(scale.value());
		pose.translate(-CrosshairTexture.SIZE / 2f, -CrosshairTexture.SIZE / 2f);
		CrosshairTexture.draw(shapes, texture.value(), 0, 0, 1, 1);
		shapes.submitShapes(graphics, isBlendingDisabled() ? RenderPipelines.GUI : Pipelines.INVERTING);
		pose.popMatrix();
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		options.add(CrosshairOption.builder(texture).label(label("custom_texture")));
		options.add(DecimalSliderOption.builder(scale, MIN_SCALE, MAX_SCALE).step(MIN_SCALE).label(label("scale")));
		options.add(BooleanOption.builder(disableBlending).label(label("disable_blending")));
	}

	/** Made when it is first drawn: a module is created before the game on NeoForge. */
	private static final class Pipelines {
		/** The blending of the crosshair of the game, whose pipeline needs a texture. */
		private static final RenderPipeline INVERTING = RenderPipelines.register(RenderPipeline.builder(RenderPipelines.GUI_SNIPPET)
			.withLocation("pipeline/crosshair_no_tex")
			.withColorTargetState(new ColorTargetState(new BlendFunction(SourceFactor.ONE_MINUS_DST_COLOR, DestFactor.ONE_MINUS_SRC_COLOR, SourceFactor.ONE, DestFactor.ZERO)))
			.build()
		);
	}
}
