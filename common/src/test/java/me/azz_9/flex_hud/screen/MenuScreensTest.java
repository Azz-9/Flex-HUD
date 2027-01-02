package me.azz_9.flex_hud.screen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.SharedConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.server.Bootstrap;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import me.azz_9.flex_hud.client.Keybinds;
import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.client.modules.customModules.CustomModule;
import me.azz_9.flex_hud.client.modules.customModules.CustomModuleRegistry;
import me.azz_9.flex_hud.testing.FakeMinecraft;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexElement;
import me.azz_9.flex_lib.client.component.FlexNode;
import me.azz_9.flex_lib.client.component.ScreenGeometry;
import me.azz_9.flex_lib.client.component.button.FlexButton;
import me.azz_9.flex_lib.client.component.button.FlexCycleButton;
import me.azz_9.flex_lib.client.component.input.TextInput;
import me.azz_9.flex_lib.client.geometry.Rect;
import me.azz_9.flex_lib.client.screen.FlexScreen;
import me.azz_9.flex_lib.client.style.StyleProperties;

class MenuScreensTest {

	private static final int WIDTH = 640;
	private static final int HEIGHT = 360;
	/** The smallest window of the game. */
	private static final int SMALL_WIDTH = 320;
	private static final int SMALL_HEIGHT = 240;

	private ModulesListScreen list;

	/** The sound of the buttons is in a registry. */
	@BeforeAll
	static void loadRegistries() throws ReflectiveOperationException {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		// only a loader can register it
		Field openMenu = Keybinds.class.getDeclaredField("openMenu");
		openMenu.setAccessible(true);
		openMenu.set(null, new KeyMapping("flex_hud.controls.open_menu", InputConstants.KEY_RSHIFT, KeyMapping.Category.MISC));
	}

	@BeforeEach
	void openList() {
		FakeMinecraft.install(WIDTH, HEIGHT);
		Modules.getInstance(false);
		list = new ModulesListScreen(null);
		list.init(Minecraft.getInstance(), WIDTH, HEIGHT);
	}

	@AfterEach
	void restoreTheModules() {
		List.copyOf(Modules.getCustomModules()).forEach(CustomModuleRegistry::unregister);
		Modules.getInstance().numberOfColumns.resetToDefault();
		Modules.getInstance().isEnabled.resetToDefault();
	}

	private static <T extends FlexElement> List<T> all(Class<T> type, Div parent) {
		List<T> found = new ArrayList<>();
		for (FlexNode child : parent.children()) {
			if (type.isInstance(child)) found.add(type.cast(child));
			if (child instanceof Div div) found.addAll(all(type, div));
		}
		return found;
	}

	private List<ModuleCell> cells() {
		return all(ModuleCell.class, list.root());
	}

	private static Rect bounds(FlexElement element) {
		return Objects.requireNonNull(ScreenGeometry.boundsOnScreen(element));
	}

	private long shownColumns() {
		return cells().stream().map(cell -> bounds(cell).left()).distinct().count();
	}

	private static void press(FlexScreen screen, FlexElement element) {
		Rect rect = bounds(element);
		MouseButtonEvent event = new MouseButtonEvent((rect.left() + rect.right()) / 2, (rect.top() + rect.bottom()) / 2, new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0));
		screen.mouseMoved(event.x(), event.y());
		screen.mouseClicked(event, false);
		screen.mouseReleased(event);
	}

	private void search(String text) {
		press(list, all(TextInput.class, list.root()).getFirst());
		text.chars().forEach(character -> list.charTyped(new CharacterEvent(character, 0)));
	}

	private Div scrolledDiv() {
		return Objects.requireNonNull(cells().getFirst().parent());
	}

	// the list

	@Test
	void everyModuleIsInTheList() {
		assertEquals(Modules.getConfigurableModules().size(), cells().size());
		assertEquals(Modules.getInstance().numberOfColumns.value().longValue(), shownColumns());
	}

	@Test
	void theSearchKeepsTheModulesThatMatch() {
		search("TNT_");
		assertEquals(1, cells().size());

		search("nothing");
		assertTrue(cells().isEmpty());
	}

	@Test
	void theButtonChangesTheNumberOfColumns() {
		press(list, all(FlexCycleButton.class, list.root()).getFirst());
		list.root().updateLayout();

		assertEquals(3, Modules.getInstance().numberOfColumns.value());
		assertEquals(3, shownColumns());
	}

	/** The choice comes back with the width of the window. */
	@Test
	void onlyTheColumnsThatFitAreShown() {
		Modules.getInstance().numberOfColumns.setValue(4);

		list.resize(Minecraft.getInstance(), SMALL_WIDTH, SMALL_HEIGHT);
		list.root().updateLayout();
		assertEquals(1, shownColumns());
		assertEquals(4, Modules.getInstance().numberOfColumns.value());

		list.resize(Minecraft.getInstance(), WIDTH, HEIGHT);
		list.root().updateLayout();
		assertEquals(4, shownColumns());
	}

	@Test
	void nothingIsOutOfTheSmallestWindow() {
		list.resize(Minecraft.getInstance(), SMALL_WIDTH, SMALL_HEIGHT);
		list.root().updateLayout();

		List<FlexElement> bar = new ArrayList<>(all(TextInput.class, list.root()));
		all(FlexButton.class, list.root()).stream().filter(button -> bounds(button).top() < 50).forEach(bar::add);
		assertEquals(3, bar.size());
		for (FlexElement element : bar) {
			assertTrue(bounds(element).left() >= 0 && bounds(element).right() <= SMALL_WIDTH, () -> bounds(element).toString());
		}
	}

	@Test
	void theWheelScrollsTheListFromTheSidesOfTheWindow() {
		for (int x : new int[]{2, WIDTH - 2}) {
			double before = scrolledDiv().scrollState().targetScrollY();
			list.mouseMoved(x, HEIGHT / 2.0);
			list.mouseScrolled(x, HEIGHT / 2.0, 0, -1);
			assertTrue(scrolledDiv().scrollState().targetScrollY() > before);
		}
	}

	/** The game builds the screen again when the player comes back to it. */
	@Test
	void theListIsWhereItWasAfterTheScreenOfAModule() {
		search("c");
		int found = cells().size();
		scrolledDiv().scrollState().scrollToInstant(0, 120);

		list.removed();
		list.init(Minecraft.getInstance(), WIDTH, HEIGHT);

		assertEquals(found, cells().size());
		assertEquals(120, scrolledDiv().scrollState().scrollY());
	}

	@Test
	void onlyTheModulesOfThePlayerCanBeDeleted() {
		int buttons = all(FlexButton.class, list.root()).size();
		int modules = cells().size();
		CustomModuleRegistry.register(CustomModule.fromText("Mine", "X"));
		list.init(Minecraft.getInstance(), WIDTH, HEIGHT);
		// its name, to edit it and to delete it
		assertEquals(buttons + 3, all(FlexButton.class, list.root()).size());

		scrolledDiv().scrollState().scrollToInstant(0, Double.MAX_VALUE);
		list.root().updateLayout();
		press(list, all(IconButton.class, cells().getLast()).getLast());

		assertEquals(modules, cells().size());
		assertTrue(Modules.getCustomModules().isEmpty());
		assertFalse(CustomModuleRegistry.isRegistered(CustomModuleRegistry.nameToId("Mine")));
	}

	// the menu

	@Test
	void theFirstButtonTurnsTheModOffThenOn() {
		OptionsScreen menu = new OptionsScreen();
		menu.init(Minecraft.getInstance(), WIDTH, HEIGHT);
		// it appears little by little from the first frame, and there is none here
		((Div) menu.root().child(0)).declaredStyle().transition().set(StyleProperties.OPACITY, 1f);
		menu.root().updateLayout();
		IconButton button = all(IconButton.class, menu.root()).getFirst();

		press(menu, button);
		assertFalse(Modules.getInstance().isEnabled.value());

		press(menu, button);
		assertTrue(Modules.getInstance().isEnabled.value());
	}

	@Test
	void theMenuIsWholeInTheSmallestWindow() {
		Modules.getInstance().isEnabled.setValue(false);
		OptionsScreen menu = new OptionsScreen();
		menu.init(Minecraft.getInstance(), SMALL_WIDTH, SMALL_HEIGHT);
		menu.root().updateLayout();

		List<FlexButton> buttons = all(FlexButton.class, menu.root());
		// to turn the mod off, the modules, the layout, the profiles, and the update that is hidden
		assertEquals(5, buttons.size());
		for (FlexButton button : buttons) {
			Rect rect = bounds(button);
			assertTrue(rect.left() >= 0 && rect.right() <= SMALL_WIDTH && rect.top() >= 0 && rect.bottom() <= SMALL_HEIGHT, rect::toString);
			for (FlexButton other : buttons) {
				if (other == button) continue;
				Rect otherRect = bounds(other);
				assertTrue(rect.right() <= otherRect.left() || otherRect.right() <= rect.left()
					|| rect.bottom() <= otherRect.top() || otherRect.bottom() <= rect.top(), () -> rect + " " + otherRect);
			}
		}
	}
}
