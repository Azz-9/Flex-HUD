package me.Azz_9.flex_hud.client.modules.hud.renderable;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;


public class RenderableImage extends Renderable {
	private final Identifier image;
	private final int width, height;

	public RenderableImage(int x, int y, Identifier image, int width, int height) {
		super(x, y, width);
		this.image = image;
		this.width = width;
		this.height = height;
	}

	@Override
	public void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, image, x, y, width, height);
	}
}
