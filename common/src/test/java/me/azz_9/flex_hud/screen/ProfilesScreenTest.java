package me.azz_9.flex_hud.screen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.server.Bootstrap;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.client.modules.customModules.CustomModuleFiles;
import me.azz_9.flex_hud.client.profiles.Profile;
import me.azz_9.flex_hud.client.profiles.Profiles;
import me.azz_9.flex_hud.testing.FakeFlexPlatform;
import me.azz_9.flex_hud.testing.FakeMinecraft;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexElement;
import me.azz_9.flex_lib.client.component.FlexNode;
import me.azz_9.flex_lib.client.component.FlexPopup;
import me.azz_9.flex_lib.client.component.ScreenGeometry;
import me.azz_9.flex_lib.client.component.button.FlexButton;
import me.azz_9.flex_lib.client.component.input.TextInput;
import me.azz_9.flex_lib.client.geometry.Rect;

class ProfilesScreenTest {

	// the buttons of a profile
	private static final int USE = 0;
	private static final int RENAME = 1;
	private static final int DUPLICATE = 2;
	private static final int DELETE = 3;
	private static final int BUTTONS = 4;

	/** The smallest window of the game. */
	private static final int WIDTH = 320;
	private static final int HEIGHT = 240;

	private ProfilesScreen screen;

	/** The sound of the buttons is in a registry. */
	@BeforeAll
	static void loadRegistries() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@BeforeEach
	void openScreen() throws IOException {
		FakeMinecraft.install(WIDTH, HEIGHT);
		Modules.getInstance(false);
		deleteConfigDirectory();
		Profiles.load();
		CustomModuleFiles.load(Profiles.active().customModulesDirectory());
		screen = new ProfilesScreen(null);
		screen.init(Minecraft.getInstance(), WIDTH, HEIGHT);
	}

	@AfterEach
	void forgetTheProfiles() throws IOException {
		deleteConfigDirectory();
		Profiles.load();
		deleteConfigDirectory();
	}

	private static void deleteConfigDirectory() throws IOException {
		if (!Files.exists(FakeFlexPlatform.CONFIG_DIRECTORY)) return;
		try (Stream<Path> files = Files.walk(FakeFlexPlatform.CONFIG_DIRECTORY)) {
			for (Path file : files.sorted(Comparator.reverseOrder()).toList()) Files.delete(file);
		}
	}

	private static <T extends FlexElement> List<T> all(Class<T> type, Div parent) {
		List<T> found = new ArrayList<>();
		for (FlexNode child : parent.children()) {
			if (type.isInstance(child)) found.add(type.cast(child));
			if (child instanceof Div div) found.addAll(all(type, div));
		}
		return found;
	}

	private FlexButton button(int profile, int button) {
		return all(FlexButton.class, screen.root()).get(profile * BUTTONS + button);
	}

	private FlexButton createButton() {
		return button(Profiles.all().size(), 0);
	}

	private @Nullable FlexPopup popup() {
		return FlexPopup.topmost(screen.root());
	}

	private <T extends FlexElement> T inPopup(Class<T> type) {
		return all(type, Objects.requireNonNull(popup())).getFirst();
	}

	private static Rect bounds(FlexElement element) {
		return Objects.requireNonNull(ScreenGeometry.boundsOnScreen(element));
	}

	private void press(FlexElement element) {
		screen.root().updateLayout();
		Rect rect = bounds(element);
		MouseButtonEvent event = new MouseButtonEvent((rect.left() + rect.right()) / 2, (rect.top() + rect.bottom()) / 2, new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0));
		screen.mouseMoved(event.x(), event.y());
		screen.mouseClicked(event, false);
		screen.mouseReleased(event);
		screen.root().updateLayout();
	}

	private void type(String text) {
		text.chars().forEach(character -> screen.charTyped(new CharacterEvent(character, 0)));
	}

	private static List<String> names() {
		return Profiles.all().stream().map(Profile::name).toList();
	}

	@Test
	void aProfileIsMadeThenUsed() {
		press(createButton());
		// the field has the keyboard
		type("PvP");
		press(inPopup(FlexButton.class));

		assertNull(popup());
		assertEquals(List.of("Default", "PvP"), names());
		assertEquals("Default", Profiles.active().name());

		press(button(1, USE));
		assertEquals("PvP", Profiles.active().name());
	}

	@Test
	void aNameAlreadyUsedCannotBeChosen() {
		press(createButton());
		assertTrue(inPopup(FlexButton.class).isDisabled());
		type("default");
		assertTrue(inPopup(FlexButton.class).isDisabled());

		screen.keyPressed(new KeyEvent(InputConstants.KEY_RETURN, 0, 0));
		assertNotNull(popup());
		type("2");
		assertFalse(inPopup(FlexButton.class).isDisabled());
		screen.keyPressed(new KeyEvent(InputConstants.KEY_RETURN, 0, 0));

		assertNull(popup());
		assertEquals(List.of("Default", "default2"), names());
	}

	/** What is typed replaces the name. */
	@Test
	void aProfileIsRenamed() {
		press(button(0, RENAME));
		assertEquals("Default", inPopup(TextInput.class).value());
		assertFalse(inPopup(FlexButton.class).isDisabled());
		type("Survival");
		press(inPopup(FlexButton.class));

		assertEquals(List.of("Survival"), names());
	}

	@Test
	void aProfileIsCopiedThenDeleted() {
		assertTrue(button(0, DELETE).isDisabled());
		press(button(0, DUPLICATE));
		type("Copy");
		press(inPopup(FlexButton.class));
		assertEquals(List.of("Copy", "Default"), names());

		// nothing is deleted before it is confirmed
		press(button(1, DELETE));
		screen.keyPressed(new KeyEvent(InputConstants.KEY_ESCAPE, 0, 0));
		assertNull(popup());
		assertEquals(2, names().size());

		press(button(1, DELETE));
		press(inPopup(FlexButton.class));
		assertEquals(List.of("Copy"), names());
		assertEquals("Copy", Profiles.active().name());
		assertTrue(button(0, DELETE).isDisabled());
	}

	@Test
	void theButtonsStayInTheWindowWithManyProfiles() throws IOException {
		for (int i = 0; i < 20; i++) Profiles.create("Profile with quite a long name " + i);
		screen.init(Minecraft.getInstance(), WIDTH, HEIGHT);
		screen.root().updateLayout();

		Rect create = bounds(createButton());
		assertTrue(create.top() >= 0 && create.bottom() <= HEIGHT, create::toString);
		Rect delete = bounds(button(0, DELETE));
		assertTrue(delete.right() <= WIDTH, delete::toString);

		press(createButton());
		Rect name = bounds(inPopup(TextInput.class));
		assertTrue(name.top() >= 0 && name.bottom() <= HEIGHT, name::toString);
	}
}
