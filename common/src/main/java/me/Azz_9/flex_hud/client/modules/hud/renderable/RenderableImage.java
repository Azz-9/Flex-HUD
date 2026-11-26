package me.Azz_9.flex_hud.client.modules.hud.renderable;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;

import org.jetbrains.annotations.NotNull;

public class RenderableImage extends Renderable {
	@NotNull
	private final Identifier image;
	private final int width, height;

	public RenderableImage(int x, int y, @NotNull Identifier image, int width, int height) {
		super(x, y, width);
		this.image = image;
		this.width = width;
		this.height = height;
	}

	@Override
	public void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		graphics.blitSprite(GuiPipeline.TEXTURED, image, x, y, width, height);
	}
}
