package me.azz_9.flex_hud.screen.custom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import me.azz_9.flex_hud.client.modules.customModules.Variable;
import me.azz_9.flex_hud.client.modules.customModules.Variables;
import me.azz_9.flex_hud.client.modules.customModules.modifiers.Modifiers;
import me.azz_9.flex_hud.client.modules.customModules.text.CustomCondition;
import me.azz_9.flex_hud.screen.custom.ContentEdit.Range;
import me.azz_9.flex_hud.screen.custom.ContentModel.ConditionElement;
import me.azz_9.flex_hud.screen.custom.ContentModel.StaticColorLayer;
import me.azz_9.flex_hud.screen.custom.ContentModel.StyleFlag;
import me.azz_9.flex_hud.testing.FakeMinecraft;

class ContentEditTest {

	@BeforeAll
	static void loadTheSyntax() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		FakeMinecraft.install(640, 360);
		Modifiers.init();
		Variables.init();
	}

	private static ContentEdit edit(String text, int anchor, int caret) {
		ContentEdit edit = new ContentEdit(text);
		edit.select(anchor, caret);
		return edit;
	}

	@Test
	void aVariableIsOneStep() {
		ContentEdit edit = new ContentEdit("a {player.x:round.1}b");
		assertEquals(4, edit.caret());

		edit.moveBy(-1, false);
		edit.moveBy(-1, false);
		assertEquals(2, edit.caret());
		assertTrue(edit.insert("!"));
		assertEquals("a !{player.x:round.1}b", edit.text());

		assertTrue(edit.delete(1, false));
		assertEquals("a !b", edit.text());
		assertTrue(edit.delete(-1, false));
		assertEquals("a b", edit.text());
	}

	/** The 1.4 wrote "&underline": what it saved gets longer as soon as it is changed. */
	@Test
	void aTextThatIsAlreadyTooLongCanBeShortened() {
		String saved = "&underlineab&underline cd";
		ContentEdit edit = new ContentEdit(saved);
		edit.setMaxLength(saved.length());

		assertFalse(edit.insert("x"));
		assertTrue(edit.delete(-1, false));
		assertEquals("&underlinedab&underlined c", edit.text());
		assertFalse(edit.insert("xy"));
		assertTrue(edit.delete(-1, false));
		assertEquals("&underlinedab&underlined ", edit.text());
	}

	@Test
	void nothingIsDeletedAtTheEnds() {
		assertFalse(edit("ab", 0, 0).delete(-1, false));
		assertFalse(edit("ab", 2, 2).delete(1, false));
		assertFalse(edit("ab", 2, 2).insert(""));
	}

	@Test
	void theArrowsLeaveTheSelectionByItsSides() {
		ContentEdit edit = edit("abcdef", 4, 2);
		edit.moveBy(1, false);
		assertEquals(4, edit.caret());
		assertTrue(edit.selection().isEmpty());

		edit.moveBy(-1, true);
		edit.moveBy(-1, true);
		assertEquals(new Range(2, 4), edit.selection());
		edit.moveBy(-1, false);
		assertEquals(2, edit.caret());
	}

	@Test
	void theWordsAreSeparatedBySpaces() {
		ContentEdit edit = edit("one  {player.x}% two", 0, 0);
		edit.moveByWord(1, false);
		assertEquals(5, edit.caret());
		edit.moveByWord(1, false);
		assertEquals(8, edit.caret());
		edit.moveByWord(-1, false);
		assertEquals(5, edit.caret());

		edit.selectWord(5);
		assertEquals("{player.x}%", edit.selectedText());
		edit.selectWord(3);
		assertEquals(" ", edit.selectedText());
		// after the end
		edit.selectWord(40);
		assertEquals("two", edit.selectedText());

		assertTrue(edit("one two", 7, 7).delete(-1, true));
		ContentEdit deleted = edit("one two", 7, 7);
		deleted.delete(-1, true);
		assertEquals("one ", deleted.text());
	}

	@Test
	void whatIsTypedHasTheStyleOfWhatIsThere() {
		ContentEdit edit = edit("&boldab&bold c", 1, 1);
		edit.insert("x{player.x}");
		assertEquals("&boldax{player.x}b&bold c", edit.text());
	}

	@Test
	void whatIsPastedReplacesTheSelection() {
		ContentEdit edit = edit("abc", 0, 2);
		assertTrue(edit.insert("&#ff0000x\n&#ff0000y"));
		assertEquals("&#ff0000x&#ff0000yc", edit.text());
		assertEquals(2, edit.caret());
	}

	@Test
	void aTextThatIsTooLongIsRefused() {
		ContentEdit edit = edit("abcd", 1, 2);
		edit.setMaxLength(5);

		assertFalse(edit.insert("xyz"));
		assertFalse(edit.toggle(StyleFlag.BOLD));
		assertEquals("abcd", edit.text());
		assertEquals(new Range(1, 2), edit.selection());
		assertTrue(edit.insert("xy"));
		assertEquals("axycd", edit.text());
	}

	@Test
	void aFieldOfVariablesRefusesTheRest() {
		ContentEdit edit = new ContentEdit("");
		edit.acceptOnlyVariables();
		assertFalse(edit.insert("a"));
		assertFalse(edit.insert("{player.x}a"));
		assertTrue(edit.insert("{player.x}"));
		assertEquals("{player.x}", edit.text());
	}

	@Test
	void theStyleOfTheSelectionIsToggled() {
		ContentEdit edit = edit("&boldab&boldcd", 1, 3);
		// one of the two has it: both get it
		edit.toggle(StyleFlag.BOLD);
		assertEquals("&boldabc&boldd", edit.text());
		edit.toggle(StyleFlag.BOLD);
		assertEquals("&bolda&boldbcd", edit.text());
		assertEquals(new Range(1, 3), edit.selection());

		edit.color(edit.selection(), List.of(new StaticColorLayer(0xff)));
		assertEquals("&bolda&#0000ff&boldbc&bold&#0000ff&boldd", edit.text());
		edit.color(edit.selection(), List.of());
		assertEquals("&bolda&boldbcd", edit.text());
	}

	@Test
	void aConditionIsInsertedThenChanged() {
		ContentEdit edit = edit("abc", 1, 2);
		Variable<?> health = assertVariable("player.health");
		assertTrue(edit.insertCondition(CustomCondition.defaultCondition(health)));
		assertEquals("a{if:player.health>0|}c", edit.text());
		assertEquals(2, edit.caret());

		ConditionElement condition = (ConditionElement) edit.model().get(1);
		edit.setCondition(1, condition.condition(), ContentModel.parse("&boldx"));
		assertEquals("a{if:player.health>0|&boldx}c", edit.text());
	}

	private static Variable<?> assertVariable(String key) {
		Variable<?> variable = Variables.get(key);
		assertNotNull(variable);
		return variable;
	}
}
