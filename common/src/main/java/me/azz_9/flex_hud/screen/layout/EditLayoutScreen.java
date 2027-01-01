package me.azz_9.flex_hud.screen.layout;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToDoubleFunction;

import me.azz_9.flex_hud.CommonClass;
import me.azz_9.flex_hud.Constants;
import me.azz_9.flex_hud.client.HeldKeys;
import me.azz_9.flex_hud.client.config.FlexHudConfig;
import me.azz_9.flex_hud.client.gui.undoManager.UndoManager;
import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.client.modules.TickableModule;
import me.azz_9.flex_hud.client.modules.hud.MovableHud;
import me.azz_9.flex_hud.module.hud.MovableBox;
import me.azz_9.flex_hud.screen.HelpButton;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.config.ConfigSession;
import me.azz_9.flex_lib.client.config.gui.SavableScreen;
import me.azz_9.flex_lib.client.style.StyleProperties;

/** Where the player moves and resizes the boxes of the HUD, over the game. The modules show example values. */
public final class EditLayoutScreen extends SavableScreen {

	private final List<LayoutBox> boxes = new ArrayList<>();
	private final Guide verticalGuide = Guide.vertical();
	private final Guide horizontalGuide = Guide.horizontal();
	private final UndoManager undoManager = new UndoManager();

	public EditLayoutScreen(@Nullable Screen parent) {
		super(Component.translatable("flex_hud.edit_layout_screen"), parent, new ConfigSession(FlexHudConfig.FILE));
	}

	@Override
	protected void onInitContent(Div content) {
		CommonClass.isEditingLayout = true;
		if (boxes.isEmpty()) createBoxes();

		// the boxes can also be grabbed over the buttons at the bottom
		content.declaredStyle().set(StyleProperties.Z_INDEX, 1);
		content.add(new HelpButton(
			"flex_hud.move_module_screen.help_widget.line1",
			"flex_hud.move_module_screen.help_widget.line2",
			"flex_hud.move_module_screen.help_widget.line3",
			"flex_hud.move_module_screen.help_widget.line4",
			"flex_hud.move_module_screen.help_widget.line5"
		));
		boxes.forEach(content::add);
		content.addAll(verticalGuide, horizontalGuide);
	}

	private void createBoxes() {
		for (MovableHud module : Modules.getMovableModules()) {
			if (!module.shouldShowInEditLayoutScreen()) continue;
			// for the example values, that give the boxes their size
			if (module instanceof TickableModule tickable && tickable.shouldTick()) tickable.tick();

			for (MovableBox box : module.getMovableBoxes()) {
				LayoutBox layoutBox = new LayoutBox(this, module, box);
				boxes.add(layoutBox);
				session().track(layoutBox.changes());
			}
		}
	}

	@Override
	public void removed() {
		super.removed();
		CommonClass.isEditingLayout = false;
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
		// in a world, the game draws them
		if (minecraft.level == null) {
			renderPanorama(graphics, delta);
			renderModules(graphics);
		}
		// their size is known once they are drawn
		boxes.forEach(LayoutBox::follow);
		super.render(graphics, mouseX, mouseY, delta);
	}

	private static void renderModules(GuiGraphics graphics) {
		for (MovableHud module : Modules.getMovableModules()) {
			if (!module.shouldShowInEditLayoutScreen()) continue;
			if (Constants.DEBUG) {
				module.renderWithPerfTest(graphics, DeltaTracker.ZERO);
			} else {
				module.render(graphics, DeltaTracker.ZERO);
			}
		}
	}

	/**
	 * Neither blur nor darkening: the modules have to be seen as in the game. This version of the game would draw it over
	 * the modules: it is already there.
	 */
	@Override
	public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		boolean canUndo = !isUnsavedDialogShown() && boxes.stream().noneMatch(LayoutBox::isChanging);
		return canUndo && undoManager.handleKeyPressed(keyCode, scanCode, modifiers) || super.keyPressed(keyCode, scanCode, modifiers);
	}

	/** Moves {@code moved} there, or to what is close, and shows what it is aligned with. */
	void drag(LayoutBox moved, double x, double y) {
		AxisSnap.Targets targets = AxisSnap.Targets.WINDOW_AND_BOXES;
		if (HeldKeys.hasControl()) targets = AxisSnap.Targets.WINDOW;
		if (HeldKeys.hasShift()) targets = AxisSnap.Targets.NONE;

		AxisSnap snapX = AxisSnap.of(x, moved.box().getScaledWidth(), width, targets, others(moved, MovableBox::getRoundedX, MovableBox::getScaledWidth));
		AxisSnap snapY = AxisSnap.of(y, moved.box().getScaledHeight(), height, targets, others(moved, MovableBox::getRoundedY, MovableBox::getScaledHeight));
		verticalGuide.show(snapX.guide());
		horizontalGuide.show(snapY.guide());
		moved.moveTo(snapX.position(), snapY.position());
	}

	private List<AxisSnap.Span> others(LayoutBox moved, ToDoubleFunction<MovableBox> start, ToDoubleFunction<MovableBox> size) {
		return boxes.stream()
			.filter(other -> other != moved)
			.map(LayoutBox::box)
			.map(box -> new AxisSnap.Span(start.applyAsDouble(box), start.applyAsDouble(box) + Math.ceil(size.applyAsDouble(box))))
			.toList();
	}

	void onChange() {
		session().notifyChanged();
	}

	/** @param change what the player just did, or null when it changed nothing */
	void onChangeEnd(LayoutBox.@Nullable Change change) {
		verticalGuide.show(null);
		horizontalGuide.show(null);
		if (change != null) undoManager.addAction(change);
	}
}
