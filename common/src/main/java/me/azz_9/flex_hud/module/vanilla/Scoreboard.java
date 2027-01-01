package me.azz_9.flex_hud.module.vanilla;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.azz_9.flex_hud.module.hud.AnchorPosition.CENTER;
import static me.azz_9.flex_hud.module.hud.AnchorPosition.END;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

import org.jspecify.annotations.Nullable;

import java.util.List;

import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_hud.module.hud.BackgroundLook;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.VanillaHudModule;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.config.ConfigEntry;

/** Drawn by ScoreboardMixin. */
public final class Scoreboard extends VanillaHudModule {

	private static final float BACKGROUND_ALPHA = 0.3f;
	private static final float HEADER_BACKGROUND_ALPHA = 0.4f;

	private final ConfigEntry<Boolean> showScoreboard = config().boolEntry("showScoreboard", true);
	private final ConfigEntry<Boolean> showScore = config().boolEntry("showScore", true);
	private final ConfigEntry<Boolean> shadow = config().boolEntry("shadow", false);
	private final BackgroundLook background = new BackgroundLook(config(), true, 0xff000000);

	private @Nullable Objective example;

	public Scoreboard() {
		super("scoreboard", HudPlacement.at(0, 0, END, CENTER));
	}

	@Override
	protected boolean isShown(HudContext context) {
		return super.isShown(context) && showScoreboard.value();
	}

	public boolean showsScore() {
		return showScore.value();
	}

	public boolean hasShadow() {
		return shadow.value();
	}

	/** Behind the lines, or transparent. */
	public int backgroundColor() {
		return background.color(BACKGROUND_ALPHA);
	}

	/** Behind the title, or transparent. */
	public int headerBackgroundColor() {
		return background.color(HEADER_BACKGROUND_ALPHA);
	}

	public Objective example() {
		if (example == null) {
			net.minecraft.world.scores.Scoreboard scoreboard = new net.minecraft.world.scores.Scoreboard();
			example = new Objective(
					scoreboard,
					"health",
					ObjectiveCriteria.HEALTH,
					Component.literal("Health"),
					ObjectiveCriteria.HEALTH.getDefaultRenderType(),
					false,
					null
			);
			for (String player : List.of("Player1", "Player2", "Player3")) {
				scoreboard.getOrCreatePlayerScore(() -> player, example);
			}
		}
		return example;
	}

	@Override
	protected void renderOutsideWorld(GuiGraphicsExtractor graphics) {
		MINECRAFT.gui.hud.displayScoreboardSidebar(graphics, example());
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		options.add(BooleanOption.builder(showScoreboard).label(label("show_scoreboard")));
		options.add(BooleanOption.builder(shadow).label("flex_hud.global.config.text_shadow"));
		background.addOptions(options);
		super.addOptions(options);
		options.add(BooleanOption.builder(showScore).label(label("show_score")));
	}
}
