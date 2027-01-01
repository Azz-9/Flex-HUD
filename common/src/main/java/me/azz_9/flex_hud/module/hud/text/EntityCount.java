package me.azz_9.flex_hud.module.hud.text;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.CENTER;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.END;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;

import me.azz_9.flex_hud.client.modules.TickableModule;
import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.LineHudModule;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.client.config.options.IntFieldOption;
import me.azz_9.flex_lib.config.ConfigEntry;

/** How many entities are around the player. */
public final class EntityCount extends LineHudModule implements TickableModule {

	private static final int PREVIEW_COUNT = 10;

	private final ConfigEntry<Boolean> onlyMobs = config().boolEntry("onlyMobs", false);
	private final ConfigEntry<Boolean> onlyItems = config().boolEntry("onlyItems", false);
	private final ConfigEntry<Integer> range = config().intEntry("range", 16, 0, 512);
	private final ConfigEntry<Integer> yRange = config().intEntry("yRange", 16, 0, 512);

	private String count = "";

	public EntityCount() {
		super("entity_count", HudPlacement.at(0, -65, CENTER, END));
	}

	@Override
	public void tick() {
		if (MINECRAFT.level == null || MINECRAFT.player == null) return;

		Vec3 center = MINECRAFT.player.position();
		int entities = 0;
		for (Entity entity : MINECRAFT.level.entitiesForRendering()) {
			if (entity != MINECRAFT.player && isCounted(entity) && entity.position().closerThan(center, range.value(), yRange.value())) entities++;
		}
		count = format(entities);
	}

	private boolean isCounted(Entity entity) {
		if (onlyMobs.value()) return entity instanceof Mob;
		return !onlyItems.value() || entity instanceof ItemEntity;
	}

	private String format(int entities) {
		String key = "flex_hud.entity_count.text." + (onlyMobs.value() ? "mobs" : onlyItems.value() ? "items" : "entities");
		if (!range.value().equals(yRange.value())) key += ".different_y";
		return Component.translatable(key, entities, range.value(), yRange.value()).getString();
	}

	@Override
	protected String text(HudContext context) {
		return context.preview() ? format(PREVIEW_COUNT) : count;
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		super.addOptions(options);
		options.add(BooleanOption.builder(onlyMobs).label(label("only_mbos")));
		options.add(BooleanOption.builder(onlyItems).label(label("only_items")));
		options.add(IntFieldOption.builder(range).label(label("range")));
		options.add(IntFieldOption.builder(yRange).label(label("y_range")));
	}
}
