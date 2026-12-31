package me.azz_9.flex_hud.client.modules.hud.renderable;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.Arrays;
import java.util.List;

public class MultiRenderable {
	private final List<Renderable> renderables;
	private final int left;
	private final int right;

	public MultiRenderable(int left, int right, Renderable... renderable) {
		this.renderables = Arrays.stream(renderable).toList();
		this.left = left;
		this.right = right;
	}

	public void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		for (Renderable renderable : renderables) {
			renderable.render(graphics, deltaTracker);
		}
	}

	public void addX(int offsetX) {
		for (Renderable renderable : renderables) {
			renderable.x += offsetX;
		}
	}

	public static void alignRight(List<MultiRenderable> renderables, int right) {
		for (MultiRenderable multiRenderable : renderables) {
			multiRenderable.addX(right - multiRenderable.right);
		}
	}

	public static void alignCenter(List<MultiRenderable> renderables, int centerX) {
		for (MultiRenderable multiRenderable : renderables) {
			multiRenderable.addX(centerX - (multiRenderable.right - multiRenderable.left) / 2);
		}
	}
}
