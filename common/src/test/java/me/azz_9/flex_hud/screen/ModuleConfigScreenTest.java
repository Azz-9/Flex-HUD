package me.azz_9.flex_hud.screen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.server.Bootstrap;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import me.azz_9.flex_hud.client.config.FlexHudConfig;
import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.module.hud.AnchorPosition;
import me.azz_9.flex_hud.module.hud.HudBox;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.testing.FakeMinecraft;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexElement;
import me.azz_9.flex_lib.client.component.FlexNode;
import me.azz_9.flex_lib.client.config.ConfigSession;
import me.azz_9.flex_lib.client.geometry.Box;
import me.azz_9.flex_lib.config.ConfigEntry;
import me.azz_9.flex_lib.config.ConfigGroup;

/** The screen of the FPS, used with the keyboard, in a window of 640x360. */
class ModuleConfigScreenTest {

	private static final int ENABLED = 0;
	private static final int CHROMA = 2;
	private static final int COLOR = 3;
	private static final int BACKGROUND = 4;
	private static final int BACKGROUND_COLOR = 5;
	private static final int ANCHOR_X = 7;

	private final ConfigGroup config = FlexHudConfig.FILE.group("fps");
	private HudBox box;
	private ModuleConfigScreen screen;

	/** The sound of the buttons is in a registry. */
	@BeforeAll
	static void loadRegistries() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@BeforeEach
	void openScreen() {
		FakeMinecraft.install(640, 360);
		box = (HudBox) Modules.getInstance(false).fps.getMovableBoxes().getFirst();
		set("enabled", true);
		open(640, 360);
	}

	private void open(int width, int height) {
		screen = (ModuleConfigScreen) Modules.getInstance(false).fps.getConfigScreen(null);
		screen.init(Minecraft.getInstance(), width, height);
		screen.root().updateFrame();
	}

	@AfterEach
	void restoreTheDefaultValues() {
		config.allEntries().forEach(ConfigEntry::resetToDefault);
	}

	// ---------------------------------------------------------------- the parts of the screen

	private Div panel() {
		return (Div) ((Div) screen.root().child(0)).child(0);
	}

	private Div list() {
		return (Div) panel().child(1);
	}

	/** The label then the control. */
	private Div main(int row) {
		return (Div) ((Div) list().child(row)).child(0);
	}

	private FlexElement control(int row) {
		return (FlexElement) main(row).child(1);
	}

	private FlexElement reset(int row) {
		return (FlexElement) ((Div) list().child(row)).child(1);
	}

	private void press(FlexElement button) {
		screen.requestFocus(button);
		screen.keyPressed(new KeyEvent(InputConstants.KEY_RETURN, 0, 0));
		screen.keyReleased(new KeyEvent(InputConstants.KEY_RETURN, 0, 0));
		screen.root().updateFrame();
	}

	private Object value(String option) {
		return config.entries().get(option).value();
	}

	@SuppressWarnings("unchecked")
	private <T> void set(String option, T value) {
		((ConfigEntry<T>) config.entries().get(option)).setValue(value);
	}

	// ---------------------------------------------------------------- layout

	@Test
	void thePanelIsInTheMiddle() {
		Box panel = panel().borderBox();
		assertEquals(640 / 2f, panel.x() + panel.width() / 2, 0.5);
		assertEquals(360 / 2f, panel.y() + panel.height() / 2, 0.5);
		assertTrue(panel.width() < 400, "the game must be visible around: " + panel.width());
		assertEquals(0, list().maxScrollY());
	}

	@Test
	void theListScrollsInASmallWindow() {
		open(320, 180);
		Box panel = panel().borderBox();
		assertTrue(panel.y() >= 0 && panel.bottom() <= 180, panel.toString());
		assertTrue(panel.x() >= 0 && panel.right() <= 320, panel.toString());
		assertTrue(list().maxScrollY() > 0);
		for (FlexNode row : list().children()) assertEquals(20, row.borderBox().height());
	}

	// ---------------------------------------------------------------- options

	@Test
	void theOptionsActAtOnceAndAreUndoneOnCancel() {
		press(control(BACKGROUND));
		assertEquals(true, value("drawBackground"));

		screen.onClose();
		// it asks first
		assertEquals(true, value("drawBackground"));
		session().revert();
		assertEquals(false, value("drawBackground"));
	}

	@Test
	void theColorsDependOnTheSwitchesAbove() {
		assertFalse(control(COLOR).isDisabled());
		assertTrue(control(BACKGROUND_COLOR).isDisabled());

		press(control(CHROMA));
		press(control(BACKGROUND));
		assertTrue(control(COLOR).isDisabled());
		assertFalse(control(BACKGROUND_COLOR).isDisabled());
	}

	@Test
	void nothingCanBeChangedWhileTheModuleIsOff() {
		press(control(ENABLED));

		assertEquals(false, value("enabled"));
		assertFalse(control(ENABLED).isDisabled());
		for (int row = 1; row < list().children().size(); row++) assertTrue(control(row).isDisabled(), "row " + row);
	}

	@Test
	void theResetButtonIsForTheChangedOptions() {
		assertTrue(reset(CHROMA).isDisabled());
		press(control(CHROMA));
		assertFalse(reset(CHROMA).isDisabled());

		press(reset(CHROMA));
		assertEquals(false, value("chroma_color"));
		assertTrue(reset(CHROMA).isDisabled());
	}

	// ---------------------------------------------------------------- placement

	@Test
	void theAnchorModeDoesNotMoveTheBoxAndIsUndoneExactly() {
		box.layout(640, 360);
		HudPlacement before = new HudPlacement(100.5, 20, AnchorPosition.START, AnchorPosition.START, 1);
		box.setPlacement(before);
		open(640, 360);
		int x = box.getRoundedX();

		// Auto, then Start, Center
		press(control(ANCHOR_X));
		press(control(ANCHOR_X));
		assertEquals(AnchorPosition.CENTER, box.getAnchorX());
		assertEquals(x, box.getRoundedX(), 1);

		session().revert();
		assertEquals(before, box.placement());
	}

	/** What the bottom buttons do, without the popup that needs the whole game. */
	private ConfigSession session() {
		return screen.session();
	}
}
