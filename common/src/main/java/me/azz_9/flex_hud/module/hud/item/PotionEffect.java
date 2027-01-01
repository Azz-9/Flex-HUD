package me.azz_9.flex_hud.module.hud.item;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.azz_9.flex_hud.module.hud.AnchorPosition.END;
import static me.azz_9.flex_hud.module.hud.AnchorPosition.START;

import com.demonwav.mcdev.annotations.Translatable;
import com.google.common.collect.Ordering;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Holder;
import net.minecraft.util.ARGB;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import java.util.ArrayList;
import java.util.List;

import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.HudText;
import me.azz_9.flex_hud.module.hud.TextHudModule;
import me.azz_9.flex_lib.client.FlexColors;
import me.azz_9.flex_lib.client.ITranslatable;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexElement;
import me.azz_9.flex_lib.client.config.options.EnumOption;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.AlignItems;
import me.azz_9.flex_lib.client.style.property.Display;
import me.azz_9.flex_lib.client.style.property.FlexDirection;
import me.azz_9.flex_lib.config.ConfigEntry;

/** The effects of the player, with how long they last. */
public final class PotionEffect extends TextHudModule {

	private static final int ICON_SIZE = 18;
	private static final int TEXT_GAP = 1;
	private static final int ICON_GAP = 2;
	private static final int EFFECT_GAP = 6;

	private static final int TICKS_PER_SECOND = 20;

	private final ConfigEntry<Alignment> alignment = config().enumEntry("alignment", Alignment.AUTO);
	private final ConfigEntry<IconPlacement> iconPlacement = config().enumEntry("iconPlacement", IconPlacement.RIGHT);

	/** One for each effect that is shown. */
	private final List<EffectLine> lines = new ArrayList<>();

	public PotionEffect() {
		super("potion_effect", HudPlacement.at(0, 20, END, START));
		box().content().declaredStyle()
			.set(StyleProperties.DISPLAY, Display.FLEX)
			.set(StyleProperties.FLEX_DIRECTION, FlexDirection.COLUMN)
			.set(StyleProperties.ROW_GAP, Length.px(EFFECT_GAP));
	}

	@Override
	protected boolean isShown(HudContext context) {
		return super.isShown(context) && (context.preview() || MINECRAFT.player != null);
	}

	@Override
	protected void update(HudContext context) {
		LocalPlayer player = MINECRAFT.player;
		show(context, context.preview() || player == null
			? List.of(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1800, 1), new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 200))
			: Ordering.natural().sortedCopy(player.getActiveEffects()));
	}

	private void show(HudContext context, List<MobEffectInstance> effects) {
		Div content = box().content();
		AlignItems side = alignment.value().toAlignItems(box().getAnchorX());
		content.declaredStyle().set(StyleProperties.ALIGN_ITEMS, side);

		while (lines.size() > effects.size()) content.remove(lines.removeLast());
		for (int i = 0; i < effects.size(); i++) {
			MobEffectInstance effect = effects.get(i);
			if (i == lines.size()) lines.add(content.add(new EffectLine(effect.getEffect())));

			EffectLine line = lines.get(i);
			line.show(effect);
			line.place(iconPlacement.value(), side);
			int color = textColor(context);
			setColor(line.duration, effect.isInfiniteDuration() ? color : ARGB.color(blink(effect.getDuration()), color));
		}
	}

	static String format(int seconds) {
		int minutes = seconds / 60 % 60;
		return seconds < 3600
			? String.format("%02d:%02d", minutes, seconds % 60)
			: String.format("%02d:%02d:%02d", seconds / 3600, minutes, seconds % 60);
	}

	/** The alpha of a duration, that blinks when the effect is about to end. */
	private static int blink(int duration) {
		if (duration > 200 || MINECRAFT.isPaused() || MINECRAFT.level == null) return 255;

		// the game time, not the day clock: that one stops when the daylight cycle is disabled
		float partialTick = MINECRAFT.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		float cycle = (MINECRAFT.level.getGameTime() % TICKS_PER_SECOND + partialTick) / TICKS_PER_SECOND;
		float alpha = (float) (Math.sin(cycle * Math.PI * 2) * 0.5 + 0.5);
		// less at first
		return (int) ((duration <= 100 ? alpha : alpha * 0.5f + 0.5f) * 255);
	}

	@Override
	public List<String> getKeywords() {
		List<String> keywords = super.getKeywords();
		keywords.add("buffs & debuffs");
		keywords.add("buffs and debuffs");
		return keywords;
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		super.addOptions(options);
		options.add(EnumOption.builder(alignment).label(label("alignment")));
		options.add(EnumOption.builder(iconPlacement).label(label("icon_placement")));
	}

	/** An effect: its icon, its name and its level, and its duration below. */
	private static final class EffectLine extends Div {
		private static final int NO_DURATION = -1;

		private final EffectIcon icon;
		private final HudText name = new HudText();
		private final HudText duration = new HudText();

		private Holder<MobEffect> effect;
		private int shownSeconds = NO_DURATION;

		private EffectLine(Holder<MobEffect> effect) {
			this.effect = effect;
			icon = new EffectIcon(effect);
			icon.declaredStyle()
				.set(StyleProperties.WIDTH, Length.px(ICON_SIZE))
				.set(StyleProperties.HEIGHT, Length.px(ICON_SIZE))
				.set(StyleProperties.FLEX_SHRINK, 0f);

			Div texts = new Div();
			texts.declaredStyle()
				.set(StyleProperties.DISPLAY, Display.FLEX)
				.set(StyleProperties.FLEX_DIRECTION, FlexDirection.COLUMN)
				.set(StyleProperties.FLEX_SHRINK, 0f)
				.set(StyleProperties.ROW_GAP, Length.px(TEXT_GAP));
			texts.addAll(name, duration);

			declaredStyle()
				.set(StyleProperties.DISPLAY, Display.FLEX)
				.set(StyleProperties.FLEX_SHRINK, 0f)
				.set(StyleProperties.GAP, Length.px(ICON_GAP));
			addAll(icon, texts);
		}

		private void show(MobEffectInstance instance) {
			if (!instance.getEffect().equals(effect)) {
				effect = instance.getEffect();
				icon.effect = effect;
			}
			name.setText(translate(instance.getDescriptionId()) + " " + (instance.getAmplifier() + 1));

			if (instance.isInfiniteDuration()) {
				shownSeconds = NO_DURATION;
				duration.setText("∞");
				return;
			}
			int seconds = instance.getDuration() / TICKS_PER_SECOND;
			if (seconds == shownSeconds) return;
			shownSeconds = seconds;
			duration.setText(format(seconds));
		}

		/** @param side where the icon goes when it is above or below the texts */
		private void place(IconPlacement placement, AlignItems side) {
			declaredStyle()
				.set(StyleProperties.FLEX_DIRECTION, placement.direction)
				.set(StyleProperties.ALIGN_ITEMS, placement.isBeside() ? AlignItems.START : side);
		}
	}

	/** The icons of the effects are not in the atlas of the GUI in this version of the game. */
	private static final class EffectIcon extends FlexElement {
		private Holder<MobEffect> effect;

		private EffectIcon(Holder<MobEffect> effect) {
			this.effect = effect;
		}

		@Override
		public void render(GuiGraphics graphics, float opacity) {
			super.render(graphics, opacity);
			graphics.blitSprite(
				RenderType::guiTextured, MINECRAFT.getMobEffectTextures().get(effect),
				contentBox().roundedX(), contentBox().roundedY(),
				contentBox().roundedWidth(), contentBox().roundedHeight(),
				FlexColors.whiteWithAlpha(opacity)
			);
		}
	}

	/** The side of the texts on which the icon is. */
	private enum IconPlacement implements ITranslatable {
		TOP("flex_hud.enum.potion_effect.icon_placement.top", FlexDirection.COLUMN),
		RIGHT("flex_hud.enum.potion_effect.icon_placement.right", FlexDirection.ROW_REVERSE),
		BOTTOM("flex_hud.enum.potion_effect.icon_placement.bottom", FlexDirection.COLUMN_REVERSE),
		LEFT("flex_hud.enum.potion_effect.icon_placement.left", FlexDirection.ROW);

		private final String translationKey;
		private final FlexDirection direction;

		IconPlacement(@Translatable String translationKey, FlexDirection direction) {
			this.translationKey = translationKey;
			this.direction = direction;
		}

		private boolean isBeside() {
			return this == LEFT || this == RIGHT;
		}

		@Override
		public String getTranslationKey() {
			return translationKey;
		}
	}
}
