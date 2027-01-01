package me.azz_9.flex_hud.utils;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;

import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.module.hud.VanillaBox;
import me.azz_9.flex_hud.module.vanilla.Scoreboard;

/** What the mixins of Fabric and NeoForge do on the scoreboard: only the local variables they capture are different. */
public final class ScoreboardMixinHelper {

	private static final int PADDING = 2;

	private ScoreboardMixinHelper() {
	}

	public static int beforeRender(
		int headerY,
		GuiGraphics graphics,
		int biggestWidth,
		int height,
		LocalIntRef bottom,
		LocalIntRef left,
		LocalIntRef right,
		LocalIntRef backgroundColor,
		LocalIntRef headerBackgroundColor
	) {
		Scoreboard scoreboard = Modules.getInstance().scoreboard;

		if (!scoreboard.isActive()) {
			return headerY;
		}

		VanillaBox box = scoreboard.box();
		box.setSize(biggestWidth + PADDING * 2, MINECRAFT.font.lineHeight + 1 + height);

		bottom.set(box.getHeight());
		left.set(PADDING);
		right.set(box.getWidth());
		backgroundColor.set(scoreboard.backgroundColor());
		headerBackgroundColor.set(scoreboard.headerBackgroundColor());

		box.pushPose(graphics);

		return box.getHeight() - height;
	}

	public static MutableComponent modifyScoreString(MutableComponent original) {
		return hidesScore() ? Component.empty() : original;
	}

	public static int modifyScoreWidth(int original) {
		return hidesScore() ? 0 : original;
	}

	private static boolean hidesScore() {
		Scoreboard scoreboard = Modules.getInstance().scoreboard;
		return scoreboard.isActive() && !scoreboard.showsScore();
	}
}
