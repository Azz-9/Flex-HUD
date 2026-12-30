package me.Azz_9.flex_hud.client.gui.components.config.entries;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

import me.Azz_9.flex_hud.client.config.option.ConfigInteger;
import me.Azz_9.flex_hud.client.gui.components.TrackableChange;
import me.Azz_9.flex_hud.client.gui.components.config.DataGetter;
import me.Azz_9.flex_hud.client.gui.components.config.Observer;
import me.Azz_9.flex_hud.client.gui.components.config.ScrollableConfigList;
import me.Azz_9.flex_hud.client.gui.components.config.slider.ConfigIntSliderWidget;

public class IntSliderEntry extends ScrollableConfigList.AbstractConfigEntry {
	private final ConfigIntSliderWidget<?> sliderWidget;

	private final List<Dependency<?>> dependencies = new ArrayList<>();

	private IntSliderEntry(
			int intSliderWidth,
			int intSliderHeight,
			ConfigInteger variable,
			@Nullable Integer step,
			int resetButtonSize,
			@Nullable Function<Integer, Tooltip> getTooltip
	) {
		super(resetButtonSize, Component.translatable(Objects.requireNonNull(variable.getConfigTextTranslationKey())));
		sliderWidget = new ConfigIntSliderWidget<>(intSliderWidth, intSliderHeight, variable, step, observers, getTooltip);
		setResetButtonPressAction((btn) -> sliderWidget.setToDefaultState());

		sliderWidget.addObserver(this.resetButtonWidget);
		this.resetButtonWidget.onChange(sliderWidget);
	}

	@Override
	public void setX(int x) {
		super.setX(x);
		sliderWidget.setX(x + getWidth() - resetButtonWidget.getWidth() - 10 - sliderWidget.getWidth());
	}

	@Override
	public void setY(int y) {
		super.setY(y);
		sliderWidget.setY(y);
	}

	@Override
	public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float deltaTicks) {
		super.extractContent(graphics, mouseX, mouseY, hovered, deltaTicks);

		sliderWidget.extractRenderState(graphics, mouseX, mouseY, deltaTicks);
	}

	@Override
	public List<? extends NarratableEntry> narratables() {
		return List.of(sliderWidget, resetButtonWidget);
	}

	@Override
	public List<? extends GuiEventListener> children() {
		return List.of(sliderWidget, resetButtonWidget);
	}

	@Override
	public TrackableChange getTrackableChangeWidget() {
		return this.sliderWidget;
	}

	@Override
	public DataGetter<?> getDataGetter() {
		return this.sliderWidget;
	}

	@Override
	public void onChange(DataGetter<?> dataGetter) {
		boolean shouldDisable = false;

		for (Dependency<?> dependency : dependencies) {
			Object value = dependency.entry().getDataGetter().getData();
			if (Objects.equals(value, dependency.disableWhen())) {
				shouldDisable = true;
				break;
			}
		}

		setActive(!shouldDisable);
	}

	@Override
	public void setActive(boolean active) {
		sliderWidget.active = active;
		super.setActive(active);
		resetButtonWidget.active = active && !sliderWidget.isCurrentValueDefault();
	}

	public <T> void addDependency(ScrollableConfigList.AbstractConfigEntry entry, T disableWhen) {
		dependencies.add(new Dependency<>(entry, disableWhen));
	}

	// Builder
	public static class Builder extends AbstractBuilder<Integer> {
		private int intSliderWidth;
		private int intSliderHeight = 20;
		private @Nullable ConfigInteger variable;
		private @Nullable Integer step = null;
		private final List<Dependency<?>> dependencies = new ArrayList<>();

		public Builder setIntSliderWidth(int width) {
			this.intSliderWidth = width;
			return this;
		}

		public Builder setIntSliderSize(int width, int height) {
			this.intSliderWidth = width;
			this.intSliderHeight = height;
			return this;
		}

		public Builder setVariable(ConfigInteger variable) {
			this.variable = variable;
			return this;
		}

		public Builder setStep(int step) {
			this.step = step;
			return this;
		}

		public <T> Builder addDependency(ScrollableConfigList.AbstractConfigEntry entry, T disableWhen) {
			dependencies.add(new Dependency<>(entry, disableWhen));
			return this;
		}

		@Override
		public IntSliderEntry build() {
			if (variable == null)
				throw new IllegalArgumentException("IntSliderEntry requires a variable to be set using setVariable()!");

			IntSliderEntry entry = new IntSliderEntry(
					intSliderWidth, intSliderHeight,
					variable,
					step,
					resetButtonSize,
					getTooltip
			);
			for (Observer observer : observers) {
				entry.addObserver(observer);
			}
			for (Dependency<?> dependency : dependencies) {
				entry.addDependency(dependency.entry(), dependency.disableWhen());
				dependency.entry().addObserver(entry);
				entry.onChange(dependency.entry().getDataGetter());
			}
			return entry;
		}
	}
}
