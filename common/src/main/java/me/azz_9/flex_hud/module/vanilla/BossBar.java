package me.azz_9.flex_hud.module.vanilla;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.azz_9.flex_hud.Constants.MOD_ID;
import static me.azz_9.flex_hud.module.hud.AnchorPosition.CENTER;
import static me.azz_9.flex_hud.module.hud.AnchorPosition.START;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.world.BossEvent;

import org.jspecify.annotations.Nullable;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.VanillaHudModule;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.config.ConfigEntry;

/** Drawn by BossHealthOverlayMixin. */
public final class BossBar extends VanillaHudModule {

	/** Where the game draws the first bar, under its name. */
	private static final int FIRST_BAR_Y = 12;
	/** From the top of the last bar to the bottom of the box. */
	private static final int LAST_BAR_HEIGHT = 10;

	private final ConfigEntry<Boolean> showBossBar = config().boolEntry("showBossBar", true);

	private @Nullable LerpingBossEvent example;

	public BossBar() {
		super("boss_bar", HudPlacement.at(0, 35, CENTER, START));
		fitLastBar(FIRST_BAR_Y);
	}

	/** Makes the box end with the bar that is drawn at {@code y}. */
	public void fitLastBar(int y) {
		box().setSize(BossHealthOverlay.BAR_WIDTH, y + LAST_BAR_HEIGHT);
	}

	@Override
	protected boolean isShown(HudContext context) {
		return super.isShown(context) && showBossBar.value();
	}

	public LerpingBossEvent example() {
		if (example == null) {
			example = new LerpingBossEvent(
				UUID.nameUUIDFromBytes((MOD_ID + ":bossbar_placeholder").getBytes(StandardCharsets.UTF_8)),
				getName(),
				1,
				BossEvent.BossBarColor.PURPLE,
				BossEvent.BossBarOverlay.PROGRESS,
				false,
				false,
				false
			);
		}
		return example;
	}

	@Override
	protected void renderOutsideWorld(GuiGraphicsExtractor graphics) {
		MINECRAFT.gui.hud.extractBossOverlay(graphics, MINECRAFT.getDeltaTracker());
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		options.add(BooleanOption.builder(showBossBar).label(label("show_bossbar")));
		super.addOptions(options);
	}
}
