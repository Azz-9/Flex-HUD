package me.azz_9.flex_hud.screen.custom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.SharedConstants;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.server.Bootstrap;
import net.minecraft.util.FormattedCharSequence;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.client.modules.customModules.CustomModule;
import me.azz_9.flex_hud.client.modules.customModules.CustomModuleRegistry;
import me.azz_9.flex_hud.client.modules.customModules.Variables;
import me.azz_9.flex_hud.client.modules.customModules.modifiers.Modifiers;
import me.azz_9.flex_hud.screen.custom.ContentLayout.Target;
import me.azz_9.flex_hud.testing.FakeMinecraft;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexClickableDiv;
import me.azz_9.flex_lib.client.component.FlexElement;
import me.azz_9.flex_lib.client.component.FlexNode;
import me.azz_9.flex_lib.client.component.FlexPopup;
import me.azz_9.flex_lib.client.component.ScreenGeometry;
import me.azz_9.flex_lib.client.component.input.FlexColorPicker;
import me.azz_9.flex_lib.client.component.input.TextInput;
import me.azz_9.flex_lib.client.geometry.Rect;

/** In a window of 640x360, where a letter is 6 pixels wide. */
class CustomModuleScreenTest {

	private static final int LETTER = FakeMinecraft.CHAR_WIDTH;

	private static Language languageOfTheGame;

	private CustomModule module;
	private CustomModuleScreen screen;
	private FakeMinecraft game;

	@BeforeAll
	static void loadTheSyntax() throws IOException {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		FakeMinecraft.install(640, 360);
		Modifiers.init();
		Variables.init();
		Modules.getInstance(false);
		// the chips are as wide as in the game
		languageOfTheGame = Language.getInstance();
		Language.inject(new English());
	}

	@AfterAll
	static void restoreTheLanguage() {
		Language.inject(languageOfTheGame);
	}

	private static final class English extends Language {
		private final Map<String, String> texts = new HashMap<>();

		private English() throws IOException {
			try (InputStream file = CustomModuleScreenTest.class.getResourceAsStream("/assets/flex_hud/lang/en_us.json")) {
				Language.loadFromJson(Objects.requireNonNull(file), texts::put);
			}
		}

		@Override
		public String getOrDefault(String key, String defaultValue) {
			return texts.getOrDefault(key, defaultValue);
		}

		@Override
		public boolean has(String key) {
			return texts.containsKey(key);
		}

		@Override
		public boolean isDefaultRightToLeft() {
			return false;
		}

		@Override
		public FormattedCharSequence getVisualOrder(FormattedText text) {
			return languageOfTheGame.getVisualOrder(text);
		}
	}

	private void open(String text) {
		game = FakeMinecraft.install(640, 360);
		module = CustomModule.fromText("Mine", text);
		CustomModuleRegistry.register(module);
		open(new CustomModuleScreen(null, module));
	}

	private void open(CustomModuleScreen opened) {
		screen = opened;
		screen.init(640, 360);
		frame();
	}

	@AfterEach
	void close() {
		screen.removed();
		List.copyOf(Modules.getCustomModules()).forEach(CustomModuleRegistry::unregister);
	}

	private void frame() {
		screen.root().updateFrame();
		screen.root().updateFrame();
	}

	// what is on the screen

	private static <T> List<T> all(Div parent, Class<T> type) {
		List<T> found = new ArrayList<>();
		for (FlexNode child : parent.children()) {
			// a popup that fades out is already gone for the player
			if (child instanceof FlexPopup popup && !popup.isOpen()) continue;
			if (type.isInstance(child)) found.add(type.cast(child));
			if (child instanceof Div div) found.addAll(all(div, type));
		}
		return found;
	}

	private <T> T only(Class<T> type) {
		List<T> found = all(screen.root(), type);
		assertEquals(1, found.size(), type.getSimpleName());
		return found.getFirst();
	}

	private ContentField content() {
		return all(screen.root(), ContentField.class).getFirst();
	}

	private TextInput name() {
		return all(screen.root(), TextInput.class).stream().filter(input -> input.maxLength() == 32 && input.value().startsWith("M")).findFirst().orElseThrow();
	}

	private EditorButton button(String label) {
		return all(screen.root(), EditorButton.class).stream()
				.filter(button -> button.accessibleName().getString().equals(label))
				.findFirst().orElseThrow(() -> new AssertionError("no button " + label));
	}

	private FlexElement variable(String key) {
		String variableName = Variables.getAllVariables().get(key).getName().getString();
		return all(only(VariablesPanel.class), FlexClickableDiv.class).stream()
				.filter(entry -> entry.accessibleName().getString().equals(variableName))
				.findFirst().orElseThrow();
	}

	// what the player does

	private void press(double x, double y, boolean twice) {
		MouseButtonEvent event = new MouseButtonEvent(x, y, new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0));
		screen.mouseMoved(x, y);
		screen.mouseClicked(event, false);
		screen.mouseReleased(event);
		if (twice) {
			screen.mouseClicked(event, true);
			screen.mouseReleased(event);
		}
		frame();
	}

	private void press(FlexElement element) {
		Rect bounds = ScreenGeometry.boundsOnScreen(element);
		press((bounds.left() + bounds.right()) / 2, (bounds.top() + bounds.bottom()) / 2, false);
	}

	private void press(String label) {
		press(button(label));
	}

	/** At some pixels from the start of the text. */
	private void pressContent(double x, boolean twice) {
		Rect bounds = ScreenGeometry.boundsOnScreen(content());
		press(bounds.left() + 4 + x, (bounds.top() + bounds.bottom()) / 2, twice);
	}

	/** The chip that is the first thing of the content: on its name, one of its modifiers or its button. */
	private void pressChip(Target target, int modifier) {
		ContentLayout layout = new ContentLayout(content().model(), game.font);
		ContentLayout.Piece chip = layout.pieces().getFirst();
		pressContent(switch (target) {
			case ELEMENT -> 3;
			case MODIFIER -> chip.modifiers().get(modifier).x() + 2;
			case ADD_MODIFIER -> chip.add() + 2;
		}, false);
	}

	private void type(String text) {
		text.codePoints().forEach(codepoint -> screen.charTyped(new CharacterEvent(codepoint)));
		frame();
	}

	private void key(int key, int keycode, boolean control) {
		game.holdKeys(false, control);
		screen.keyPressed(new KeyEvent(key, keycode, control ? InputConstants.MOD_CONTROL : 0, false));
		game.holdKeys(false, false);
		frame();
	}

	private void selectAll() {
		key(InputConstants.KEY_A, InputConstants.KEYCODE_A, true);
	}

	private void escape() {
		key(InputConstants.KEY_ESCAPE, InputConstants.KEY_ESCAPE, false);
	}

	private void enter() {
		key(InputConstants.KEY_RETURN, InputConstants.KEYCODE_RETURN, false);
	}

	private void erase() {
		key(InputConstants.KEY_BACKSPACE, InputConstants.KEYCODE_BACKSPACE, false);
	}

	// the field

	@Test
	void theTextIsTypedWhereThePlayerClicks() {
		open("abcd");
		pressContent(2 * LETTER + 1, false);
		type("x{");
		assertEquals("abx\\{cd", content().text());
		erase();
		erase();
		assertEquals("abcd", content().text());
		assertTrue(screen.isInputCaptured());
	}

	@Test
	void aVariableOfTheListGoesAtTheCaret() {
		open("ab cd");
		pressContent(2 * LETTER + 1, false);
		press(variable("player.x"));
		type("!");
		assertEquals("ab{player.x}! cd", content().text());

		// the keyboard is in the name, which is not where the variables go
		press(name());
		press(variable("player.y"));
		assertEquals("ab{player.x}!{player.y} cd", content().text());
		assertSame(name(), screen.focusedElement());
	}

	@Test
	void whatIsCopiedKeepsItsStyle() {
		open("&bolda{player.x:round.1}&bold");
		press(content());
		selectAll();
		key(InputConstants.KEY_C, InputConstants.KEYCODE_C, true);
		key(InputConstants.KEY_END, InputConstants.KEYCODE_END, false);
		key(InputConstants.KEY_V, InputConstants.KEYCODE_V, true);
		assertEquals("&bolda{player.x:round.1}a{player.x:round.1}", content().text());
	}

	// the styles

	@Test
	void theToolbarChangesTheSelection() {
		open("ab cd");
		assertTrue(all(screen.root(), StyleToolbar.class).isEmpty());
		pressContent(1, true);
		press("B");
		assertEquals("&boldab&bold cd", content().text());
		press("B");
		assertEquals("ab cd", content().text());

		type("x");
		assertEquals("x cd", content().text());
		assertTrue(all(screen.root(), StyleToolbar.class).isEmpty());
	}

	@Test
	void theToolbarLeavesWithTheKeyboard() {
		open("ab cd");
		pressContent(1, true);
		press(name());
		assertTrue(all(screen.root(), StyleToolbar.class).isEmpty());
	}

	@Test
	void theColorIsTheOneOfThePicker() {
		open("ab");
		pressContent(1, true);
		press("Col");
		FlexColorPicker picker = only(FlexColorPicker.class);
		press(picker);
		assertEquals("&" + hex(picker) + "ab", content().text().substring(0, 10));

		press("Chroma");
		assertEquals("&chromaab&chroma", content().text());
		assertTrue(all(screen.root(), FlexPopup.class).isEmpty());
		assertSame(content(), screen.focusedElement());

		press("Col");
		press("No color");
		assertEquals("ab", content().text());
	}

	private static String hex(FlexColorPicker picker) {
		return String.format("#%06x", picker.color() & 0xffffff);
	}

	@Test
	void eachEndOfTheGradientHasItsColor() {
		open("ab");
		pressContent(1, true);
		press("Grad");
		String before = content().text();
		assertTrue(before.contains("#ffffff") && before.contains("#55ffff"), before);

		press("End");
		press(only(FlexColorPicker.class));
		String after = content().text();
		assertTrue(after.contains("#ffffff") && after.contains(hex(only(FlexColorPicker.class))), after);
		assertFalse(after.contains("#55ffff"), after);
	}

	@Test
	void theButtonsAboveThePickerAreAsWideAsIt() {
		open("ab");
		for (String toolbarButton : List.of("Col", "Grad")) {
			pressContent(1, true);
			press(toolbarButton);
			List<EditorButton> buttons = all(only(ColorPanel.class), EditorButton.class);
			Rect picker = ScreenGeometry.boundsOnScreen(only(FlexColorPicker.class));
			assertEquals(picker.left(), ScreenGeometry.boundsOnScreen(buttons.getFirst()).left(), 0.01, toolbarButton);
			assertEquals(picker.right(), ScreenGeometry.boundsOnScreen(buttons.getLast()).right(), 0.01, toolbarButton);
			escape();
		}
	}

	@Test
	void theButtonsOfTheConditionsAreInColumns() {
		open("{if:player.health>5|ok}");
		pressChip(Target.ELEMENT, 0);
		press("Add clause");
		List<EditorButton> removeButtons = all(only(ConditionEditor.class), EditorButton.class).stream()
				.filter(button -> button.accessibleName().getString().equals("x")).toList();
		assertEquals(2, removeButtons.size());
		Rect first = ScreenGeometry.boundsOnScreen(removeButtons.getFirst());
		Rect last = ScreenGeometry.boundsOnScreen(removeButtons.getLast());
		assertEquals(first.left(), last.left(), 0.01);
		assertEquals(first.right(), last.right(), 0.01);
	}

	@Test
	void aPressOutOfThePopupKeepsTheSelection() {
		open("ab cd");
		pressContent(1, true);
		press("Col");
		press(5, 355, false);
		assertTrue(all(screen.root(), FlexPopup.class).isEmpty());
		press("I");
		assertEquals("&italicab&italic cd", content().text());
	}

	// the modifiers

	@Test
	void aModifierIsAddedThenChangedThenDeleted() {
		open("{player.health}");
		pressChip(Target.ADD_MODIFIER, 0);
		type("round");
		press(all(only(ModifierPicker.class), EditorButton.class).getFirst());
		assertEquals("{player.health}", content().text());

		ModifierEditor editor = only(ModifierEditor.class);
		assertSame(editor.firstField(), screen.focusedElement());
		selectAll();
		type("2");
		enter();
		assertEquals("{player.health:round.2}", content().text());
		assertSame(content(), screen.focusedElement());

		pressChip(Target.MODIFIER, 0);
		selectAll();
		type("x1");
		press("Apply");
		assertEquals("{player.health:round.1}", content().text());

		pressChip(Target.MODIFIER, 0);
		press("Delete");
		assertEquals("{player.health}", content().text());
		assertTrue(all(screen.root(), FlexPopup.class).isEmpty());
	}

	@Test
	void escapeOnlyClosesThePopup() {
		open("{player.health}");
		pressChip(Target.ADD_MODIFIER, 0);
		escape();
		assertTrue(all(screen.root(), FlexPopup.class).isEmpty());
		assertSame(content(), screen.focusedElement());
		assertEquals("{player.health}", content().text());
	}

	// the conditions

	@Test
	void aConditionIsMadeInItsPopup() {
		open("ab");
		key(InputConstants.KEY_TAB, InputConstants.KEYCODE_TAB, false);
		content().insertCondition();
		frame();
		assertEquals("ab{if:player.health>0|}", content().text());

		// the keyboard is in the variable of the first line: the one of the list takes its place
		press(variable("player.name"));
		ConditionEditor editor = only(ConditionEditor.class);
		TextInput threshold = all(editor, TextInput.class).getFirst();
		press(threshold);
		selectAll();
		type("Bob");
		ContentField shown = all(editor, ContentField.class).getLast();
		press(shown);
		type("yes ");
		press(variable("player.x"));
		assertEquals("ab{if:player.health>0|}", content().text());
		press("Apply");
		assertEquals("ab{if:player.name=[Bob]|yes {player.x}}", content().text());
	}

	@Test
	void aClauseCanBeAddedAndRemoved() {
		open("{if:player.health>5|ok}");
		pressChip(Target.ELEMENT, 0);
		press("Add clause");
		press(all(only(ConditionEditor.class), EditorButton.class).stream().filter(button -> button.accessibleName().getString().equals("AND")).toList().getLast());
		enter();
		assertEquals("{if:player.health>5||player.health>0|ok}", content().text());

		pressChip(Target.ELEMENT, 0);
		press("x");
		enter();
		assertEquals("{if:player.health>0|ok}", content().text());
	}

	@Test
	void aWrongConditionStaysOpen() {
		open("{if:player.health>5|ok}");
		pressChip(Target.ELEMENT, 0);
		erase();
		enter();
		only(ConditionEditor.class);
		assertEquals("{if:player.health>5|ok}", content().text());
	}

	@Test
	void theContentNeverGetsTooLong() {
		open("{if:player.health>5|ok}");
		pressChip(Target.ELEMENT, 0);
		ContentField shown = all(only(ConditionEditor.class), ContentField.class).getLast();
		press(shown);
		type("x".repeat(190));
		enter();
		only(ConditionEditor.class);
		assertEquals("{if:player.health>5|ok}", content().text());
	}

	/** The content can be reached with Tab: the popup would change what is now at the place of its condition. */
	@Test
	void theConditionIsNotChangedOnceTheContentHasTheKeyboard() {
		open("{if:player.health>5|ok}");
		pressChip(Target.ELEMENT, 0);
		press(name());
		only(ConditionEditor.class);

		screen.requestFocus(content());
		frame();
		assertTrue(all(screen.root(), FlexPopup.class).isEmpty());
		assertSame(content(), screen.focusedElement());

		key(InputConstants.KEY_HOME, InputConstants.KEYCODE_HOME, false);
		type("x");
		assertEquals("x{if:player.health>5|ok}", content().text());
	}

	@Test
	void theValueIsKeptWhileTheVariableIsReplaced() {
		open("{if:player.name=[Bob]|ok}");
		pressChip(Target.ELEMENT, 0);
		erase();
		press(variable("player.direction"));
		enter();
		assertEquals("{if:player.direction=[Bob]|ok}", content().text());
	}

	@Test
	void aTextIsNotComparedWithANumber() {
		open("{if:player.name=[Bob]|ok}");
		pressChip(Target.ELEMENT, 0);
		press(variable("player.health"));
		enter();
		assertEquals("{if:player.health=0|ok}", content().text());
	}

	@Test
	void aLongNumberIsKept() {
		open("{if:player.health>12345678901.12345678|ok}");
		pressChip(Target.ELEMENT, 0);
		enter();
		assertEquals("{if:player.health>12345678901.12345678|ok}", content().text());
	}

	/** The variables keep their width: there is none left for the content. */
	@Test
	void aNarrowWindowDoesNotStopTheGame() {
		game = FakeMinecraft.install(150, 360);
		screen = new CustomModuleScreen(null, null);
		screen.init(150, 360);
		frame();
		content().setText("a long content");
		frame();
		assertEquals(0, content().contentBox().roundedWidth());
	}

	// the module

	@Test
	void theNamesOfTheOthersAreRefused() {
		open("ab");
		CustomModuleRegistry.register(CustomModule.fromText("Mx", ""));
		press(name());
		selectAll();
		type("MX");
		assertFalse(screen.session().canSave());
		type("/");
		assertFalse(screen.session().canSave());
		erase();
		erase();
		type("y");
		assertTrue(screen.session().canSave());
	}

	@Test
	void anEmptyModuleIsNotSaved() {
		open("ab");
		press(content());
		selectAll();
		erase();
		assertEquals("", content().text());
		assertFalse(screen.session().canSave());
	}

	@Test
	void theModuleIsChangedOnceSaved() {
		open("ab");
		press(content());
		type("c");
		assertEquals("ab", module.getText());
		screen.onSave();
		assertTrue(module.getText().contains("c"));
	}

	@Test
	void aNewModuleIsAddedOnceSaved() {
		game = FakeMinecraft.install(640, 360);
		open(new CustomModuleScreen(null, null));
		assertFalse(screen.session().hasChanges());
		press(all(screen.root(), TextInput.class).getLast());
		type("New one");
		press(content());
		type("hi");
		assertTrue(screen.session().canSave());
		screen.onSave();
		CustomModule made = Modules.getCustomModules().getFirst();
		assertEquals("New one", made.getName().getString());
		assertEquals("hi", made.getText());
	}

	/** The screen stays open when a file cannot be written. */
	@Test
	void aNewModuleCanBeSavedAgain() {
		game = FakeMinecraft.install(640, 360);
		open(new CustomModuleScreen(null, null));
		press(all(screen.root(), TextInput.class).getLast());
		type("New one");
		press(content());
		type("hi");
		screen.onSave();

		assertFalse(screen.session().hasChanges());
		assertTrue(screen.session().isValid());
		type("!");
		assertTrue(screen.session().canSave());
		screen.onSave();
		assertEquals(1, Modules.getCustomModules().size());
		assertEquals("hi!", Modules.getCustomModules().getFirst().getText());

		type("?");
		screen.session().revert();
		assertEquals("hi!", content().text());
	}

	/** Those of the preview are kept up to date as long as it is there. */
	@Test
	void theVariablesAreLeftWithTheScreen() {
		open("ab");
		press(content());
		press(variable("player.yaw"));
		assertTrue(Variables.isUsed("player.yaw"));
		screen.removed();
		assertFalse(Variables.isUsed("player.yaw"));
	}

	@Test
	void whatIsTypedIsKeptWhenTheVariablesAreMadeAgain() {
		open("ab");
		pressContent(LETTER + 1, false);
		type("x");
		Variables.init();
		screen.onVariablesReloaded();
		frame();
		assertEquals("axb", content().text());
		press(variable("player.yaw"));
		assertEquals("ax{player.yaw}b", content().text());
		assertSame(Variables.get("player.yaw"), ((ContentModel.VariableElement) content().model().get(2)).variable());
		assertTrue(Variables.isUsed("player.yaw"));
	}

	@Test
	void theVariablesCanBeSearched() {
		open("ab");
		VariablesPanel panel = only(VariablesPanel.class);
		int count = all(panel, FlexClickableDiv.class).size();
		press(all(panel, TextInput.class).getFirst());
		type("player.h");
		int found = all(panel, FlexClickableDiv.class).size();
		assertTrue(0 < found && found < count, found + " of " + count);
	}
}
