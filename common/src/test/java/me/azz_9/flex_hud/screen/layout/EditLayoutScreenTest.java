package me.azz_9.flex_hud.screen.layout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.SharedConstants;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.server.Bootstrap;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Objects;

import me.azz_9.flex_hud.CommonClass;
import me.azz_9.flex_hud.client.config.FlexHudConfig;
import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.client.modules.hud.MovableHud;
import me.azz_9.flex_hud.module.hud.AnchorPosition;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.MovableBox;
import me.azz_9.flex_hud.module.hud.VanillaBox;
import me.azz_9.flex_hud.testing.FakeMinecraft;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexNode;
import me.azz_9.flex_lib.client.component.ScreenGeometry;
import me.azz_9.flex_lib.client.geometry.Rect;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.config.ConfigEntry;

/** With the boss bar, whose box is of 182x22, and the hotbar as another box, in a window of 640x360. */
class EditLayoutScreenTest {

	private static final int WIDTH = 640;
	private static final int HEIGHT = 360;
	private static final HudPlacement START = HudPlacement.at(20, 100, AnchorPosition.START, AnchorPosition.START);
	private static final HudPlacement OTHER = HudPlacement.at(400, 200, AnchorPosition.START, AnchorPosition.START);

	private FakeMinecraft game;
	private MovableBox box;
	private EditLayoutScreen screen;
	private double pointerX;
	private double pointerY;

	/** The sound of the buttons is in a registry. */
	@BeforeAll
	static void loadRegistries() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@BeforeEach
	void openEditor() {
		game = FakeMinecraft.install(WIDTH, HEIGHT);
		Modules.getInstance(false);
		for (MovableHud module : Modules.getMovableModules()) {
			enabled(module).setValue(module.getID().equals("boss_bar") || module.getID().equals("hotbar"));
		}
		place("hotbar", OTHER);
		box = place("boss_bar", START);
		// it depends on the bars that were drawn
		((VanillaBox) box).setSize(182, 22);
		screen = new EditLayoutScreen(null);
		screen.init(WIDTH, HEIGHT);
	}

	@AfterEach
	void restoreTheModules() {
		screen.removed();
		for (MovableHud module : Modules.getMovableModules()) enabled(module).resetToDefault();
		for (String id : List.of("boss_bar", "hotbar"))
			FlexHudConfig.FILE.group(id).entries().values().forEach(ConfigEntry::resetToDefault);
	}

	@SuppressWarnings("unchecked")
	private static ConfigEntry<Boolean> enabled(MovableHud module) {
		return (ConfigEntry<Boolean>) FlexHudConfig.FILE.group(module.getID()).entries().get("enabled");
	}

	private static MovableBox place(String id, HudPlacement placement) {
		MovableBox placed = Modules.getMovableModules().stream()
			.filter(module -> module.getID().equals(id))
			.findFirst().orElseThrow()
			.getMovableBoxes().getFirst();
		placed.setPlacement(placement);
		return placed;
	}

	private static MouseButtonEvent at(double x, double y) {
		return new MouseButtonEvent(x, y, new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0));
	}

	private void press(double x, double y) {
		screen.root().updateLayout();
		move(x, y);
		screen.mouseClicked(at(x, y), false);
	}

	private void move(double x, double y) {
		pointerX = x;
		pointerY = y;
		screen.mouseMoved(x, y);
	}

	private void release() {
		screen.mouseReleased(at(pointerX, pointerY));
	}

	/** Grabs the box by its corner, so that it goes to these coordinates. */
	private void drag(double x, double y) {
		press(box.getRoundedX() + 5, box.getRoundedY() + 5);
		move(x + 5, y + 5);
	}

	/** From its corner at the bottom right, by a part of its size at scale 1. */
	private void resize(double part) {
		double right = box.getRoundedX() + box.getScaledWidth();
		double bottom = box.getRoundedY() + box.getScaledHeight();
		press(right, bottom);
		move(right + part * box.getWidth(), bottom + part * box.getHeight());
	}

	private void keyDown(int key, int keycode, int modifiers) {
		screen.keyPressed(new KeyEvent(key, keycode, modifiers, false));
	}

	private void undo() {
		keyDown(InputConstants.KEY_Z, InputConstants.KEYCODE_Z, InputConstants.MOD_CONTROL);
	}

	private void redo() {
		keyDown(InputConstants.KEY_Y, InputConstants.KEYCODE_Y, InputConstants.MOD_CONTROL);
	}

	private void assertPosition(int x, int y) {
		assertEquals(x + "," + y, box.getRoundedX() + "," + box.getRoundedY());
	}

	private List<Guide> shownGuides() {
		screen.root().updateLayout();
		return ((Div) screen.root().child(0)).children().stream()
			.filter(Guide.class::isInstance).map(Guide.class::cast)
			.filter(guide -> ScreenGeometry.boundsOnScreen(guide) != null)
			.filter(guide -> guide.usedStyle().get(StyleProperties.VISIBLE))
			.toList();
	}

	private Rect boundsOfTheBox() {
		screen.root().updateLayout();
		for (FlexNode child : ((Div) screen.root().child(0)).children()) {
			if (child instanceof LayoutBox layoutBox && layoutBox.box() == box)
				return Objects.requireNonNull(ScreenGeometry.boundsOnScreen(layoutBox));
		}
		throw new AssertionError("no box");
	}

	@Test
	void theBoxFollowsThePointer() {
		drag(50, 150);

		assertPosition(50, 150);
		assertEquals(50, boundsOfTheBox().left());
		assertEquals(150, boundsOfTheBox().top());
		assertEquals(182, boundsOfTheBox().width());
		assertEquals(List.of(), shownGuides());
	}

	/** In the middle of the window, and at the top of the hotbar. */
	@Test
	void theGuidesShowWhatTheBoxIsAlignedWithUntilTheRelease() {
		drag(225, 202);
		assertPosition(229, 200);
		assertEquals(2, shownGuides().size());

		release();
		assertEquals(List.of(), shownGuides());
	}

	@Test
	void controlIgnoresTheOtherBoxesAndShiftEverything() {
		game.holdKeys(false, true);
		drag(225, 202);
		assertPosition(229, 202);

		game.holdKeys(true, false);
		move(230, 208);
		assertPosition(225, 203);
	}

	@Test
	void theBoxCannotLeaveTheWindow() {
		drag(-50, 900);
		assertPosition(0, HEIGHT - 22);
	}

	@Test
	void theAnchorIsTheClosestOne() {
		drag(450, 20);
		assertEquals(AnchorPosition.END, box.getAnchorX());
		assertEquals(AnchorPosition.START, box.getAnchorY());
	}

	@Test
	void theHandleResizesTheBox() {
		resize(0.6);
		assertEquals(1.6f, box.getScale(), 0.001f);
		assertPosition(20, 100);

		move(0, 0);
		assertEquals(MovableBox.MIN_SCALE, box.getScale());
		move(WIDTH, HEIGHT);
		assertEquals(MovableBox.MAX_SCALE, box.getScale());
	}

	/** A box that is measured from its center grows on both sides. */
	@Test
	void theHandleStaysUnderThePointer() {
		drag(160, 150);
		release();
		assertEquals(AnchorPosition.CENTER, box.getAnchorX());

		resize(0.5);

		assertEquals(pointerX, box.getX() + box.getScaledWidth(), 0.01);
		assertEquals(pointerY, box.getY() + box.getScaledHeight(), 0.01);
	}

	@Test
	void theHandleIsOppositeToTheAnchor() {
		box.setPlacement(HudPlacement.at(450, 300, AnchorPosition.START, AnchorPosition.START));
		screen = new EditLayoutScreen(null);
		screen.init(WIDTH, HEIGHT);

		resize(-0.3);

		assertEquals(0.7f, box.getScale(), 0.001f);
	}

	/** The boss bar is over the hotbar, that is larger. */
	@Test
	void aBoxInALargerOneCanBeGrabbed() {
		place("hotbar", new HudPlacement(10, 90, AnchorPosition.START, AnchorPosition.START, 2));
		screen = new EditLayoutScreen(null);
		screen.init(WIDTH, HEIGHT);

		drag(60, 250);

		assertPosition(60, 250);
	}

	@Test
	void shiftResizesTheBoxByStepsThatFitInTheWindow() {
		game.holdKeys(true, false);
		resize(0.6);
		assertEquals(1.5f, box.getScale());
		release();

		// measured from the center of the window: there are 245 pixels for the 91 of its half
		drag(108, 100);
		release();
		resize(2);
		assertEquals(2.5f, box.getScale());
	}

	@Test
	void eachGestureIsUndoneAtOnce() {
		drag(40, 120);
		move(65, 55);
		release();
		resize(0.5);
		release();
		assertEquals(1.5f, box.getScale(), 0.001f);

		HudPlacement end = box.placement();

		undo();
		assertEquals(1, box.getScale());
		assertPosition(60, 50);
		undo();
		assertEquals(START, box.placement());
		undo();

		redo();
		redo();
		assertEquals(end, box.placement());
	}

	/** Otherwise the next undo would seem to do nothing. */
	@Test
	void aClickIsNotUndone() {
		drag(40, 120);
		release();
		drag(40, 120);
		release();

		undo();
		assertEquals(START, box.placement());
	}

	@Test
	void theArrowsMoveTheFocusedBox() {
		press(25, 105);
		release();
		keyDown(InputConstants.KEY_RIGHT, InputConstants.KEYCODE_RIGHT, 0);
		keyDown(InputConstants.KEY_DOWN, InputConstants.KEYCODE_DOWN, 0);
		keyDown(InputConstants.KEY_DOWN, InputConstants.KEYCODE_DOWN, 0);
		assertPosition(23, 102);

		// nothing is undone while the keys are held
		undo();
		assertPosition(23, 102);
		screen.keyReleased(new KeyEvent(InputConstants.KEY_RIGHT, InputConstants.KEYCODE_RIGHT, 0, false));
		screen.keyReleased(new KeyEvent(InputConstants.KEY_DOWN, InputConstants.KEYCODE_DOWN, 0, false));
		undo();
		assertEquals(START, box.placement());
	}

	@Test
	void leavingAsksWhatToDoWithTheChanges() {
		assertFalse(screen.session().canSave());
		drag(50, 150);
		release();
		assertTrue(screen.session().canSave());

		screen.onClose();
		// the keys go to the question
		undo();
		assertPosition(50, 150);

		screen.session().revert();
		assertEquals(START, box.placement());
		assertFalse(screen.session().canSave());
	}

	@Test
	void theModulesShowExampleValuesOnlyInTheEditor() {
		assertTrue(CommonClass.isEditingLayout);
		screen.removed();
		assertFalse(CommonClass.isEditingLayout);
	}
}
