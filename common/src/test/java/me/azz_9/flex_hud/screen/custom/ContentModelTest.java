package me.azz_9.flex_hud.screen.custom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

import me.azz_9.flex_hud.client.modules.customModules.Variables;
import me.azz_9.flex_hud.client.modules.customModules.modifiers.Modifiers;
import me.azz_9.flex_hud.screen.custom.ContentModel.ColorLayer;
import me.azz_9.flex_hud.screen.custom.ContentModel.ColorSummary;
import me.azz_9.flex_hud.screen.custom.ContentModel.ConditionElement;
import me.azz_9.flex_hud.screen.custom.ContentModel.GradientColorLayer;
import me.azz_9.flex_hud.screen.custom.ContentModel.InlineElement;
import me.azz_9.flex_hud.screen.custom.ContentModel.StaticColorLayer;
import me.azz_9.flex_hud.screen.custom.ContentModel.StyleFlag;
import me.azz_9.flex_hud.screen.custom.ContentModel.StyleState;
import me.azz_9.flex_hud.screen.custom.ContentModel.TextElement;
import me.azz_9.flex_hud.screen.custom.ContentModel.TriState;
import me.azz_9.flex_hud.screen.custom.ContentModel.VariableElement;
import me.azz_9.flex_hud.testing.FakeMinecraft;

class ContentModelTest {

	@BeforeAll
	static void loadTheSyntax() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		FakeMinecraft.install(640, 360);
		Modifiers.init();
		Variables.init();
	}

	/** Each element with its style, to compare two models: the gradients are only equal to themselves. */
	private static List<String> describe(ContentModel model) {
		List<String> description = new ArrayList<>();
		for (InlineElement element : model.elements()) {
			String content = switch (element) {
				case TextElement text -> text.text();
				case VariableElement variable -> variable.key() + variable.modifiers().stream().map(Modifiers::formatRaw).toList();
				case ConditionElement condition -> condition.condition().format() + describe(condition.content());
			};
			StyleState style = element.style();
			List<String> colors = style.colorLayers().stream().map(ContentModelTest::describe).toList();
			description.add(content + " " + style.booleanState() + colors);
		}
		return description;
	}

	private static String describe(ColorLayer layer) {
		return layer instanceof GradientColorLayer gradient ? gradient.startColor() + ">" + gradient.endColor() : layer.toString();
	}

	private static void assertKept(ContentModel model) {
		String text = model.serialize();
		ContentModel read = ContentModel.parse(text);
		assertEquals(describe(model), describe(read), text);
		assertEquals(text, read.serialize());
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"plain text",
			"&boldbold&bold text",
			"{player.x:round.1} / {player.y}",
			"{player.name:replace.\\..a:upper}",
			"&#ff0000red&#ff0000 and [#ff0000:#00ff00,a [#0000ff:#00ffff,b] c]",
			"&chroma{client.fps}&chroma",
			"{if:player.health<5&&player.food>3|&#ff0000low: {player.health}&#ff0000}",
			"{player.x:if_gt.0.a\\.b}",
			"\\{not a variable\\} \\[ \\] \\& \\\\"
	})
	void aTextIsWrittenAsItWasRead(String text) {
		assertEquals(text, ContentModel.parse(text).serialize());
	}

	@Test
	void whatIsNotKnownIsText() {
		ContentModel model = ContentModel.parse("{nothing}");
		assertEquals(9, model.size());
		assertEquals("{nothing}", model.visibleText());
		assertKept(model);
	}

	@Test
	void theNameOfAStyleDoesNotTakeTheLettersThatFollow() {
		for (StyleFlag flag : StyleFlag.values()) {
			for (char letter = 'a'; letter <= 'z'; letter++) {
				ContentModel model = ContentModel.parse(letter + "0_");
				model.setStyleFlag(0, 1, flag, true);
				assertKept(model);
				model.setStyleFlag(0, 3, flag, true);
				assertKept(model);
			}
		}
	}

	@Test
	void anyContentIsKept() {
		Random random = new Random(7);
		for (int i = 0; i < 2000; i++) assertKept(randomModel(random, 0));
	}

	private static ContentModel randomModel(Random random, int depth) {
		ContentModel model = ContentModel.empty();
		int size = 1 + random.nextInt(8);
		String characters = "adlrst 0_#{}[]&\\|:.,é";
		for (int i = 0; i < size; i++) {
			int kind = random.nextInt(8);
			if (kind == 0) {
				model.insertModel(model.size(), ContentModel.parse(List.of("{player.x}", "{player.x:round.2:abs}", "{player.name:replace.\\..a}").get(random.nextInt(3))));
			} else if (kind == 1 && depth < 2) {
				ContentModel condition = ContentModel.parse("{if:player.health>1||player.name=[a|b\\]]|x}");
				ConditionElement element = assertInstanceOf(ConditionElement.class, condition.get(0));
				model.insertCondition(model.size(), element.condition(), randomModel(random, depth + 1), StyleState.EMPTY);
			} else {
				model.insertText(model.size(), String.valueOf(characters.charAt(random.nextInt(characters.length()))), StyleState.EMPTY);
			}
		}
		for (int i = random.nextInt(4); i > 0; i--) {
			int start = random.nextInt(model.size());
			int end = start + 1 + random.nextInt(model.size() - start);
			if (random.nextBoolean()) {
				model.setStyleFlag(start, end, StyleFlag.values()[random.nextInt(5)], random.nextBoolean());
			} else {
				model.replaceColorLayers(start, end, switch (random.nextInt(4)) {
					case 0 -> List.of();
					case 1 -> List.of(ContentModel.ChromaColorLayer.INSTANCE);
					case 2 -> List.of(new StaticColorLayer(random.nextInt(2) * 0xff));
					default -> List.of(new GradientColorLayer(0xff0000, random.nextInt(2) * 0xff));
				});
			}
		}
		return model;
	}

	@Test
	void anEmojiIsOneElement() {
		assertEquals(3, ContentModel.parse("a😀b").size());
	}

	@Test
	void aVariableIsReadBeforeItIsUsed() {
		// nothing shows it, so nothing keeps its value up to date
		assertInstanceOf(ConditionElement.class, ContentModel.parse("{if:time.hour_12>3|a}").get(0));
		assertInstanceOf(ConditionElement.class, ContentModel.parse("{if:player.direction=[a]|a}").get(0));
	}

	@Test
	void theSelectionIsSummarized() {
		ContentModel model = ContentModel.parse("&boldab&bold&#ff0000c&#ff0000d");

		assertEquals(TriState.ON, model.summarize(0, 2).bold());
		assertEquals(TriState.MIXED, model.summarize(1, 3).bold());
		assertEquals(TriState.OFF, model.summarize(2, 4).bold());
		assertEquals(ColorSummary.none(), model.summarize(0, 2).colorSummary());
		assertEquals(ColorSummary.staticColor(0xff0000), model.summarize(2, 3).colorSummary());
		assertEquals(ColorSummary.mixed(), model.summarize(2, 4).colorSummary());
	}

	@Test
	void aCopyDoesNotFollowItsModel() {
		ContentModel model = ContentModel.parse("{player.x}b");
		ContentModel copy = model.copy();

		model.setStyleFlag(0, 2, StyleFlag.BOLD, true);
		model.updateVariableModifiers(0, List.of(Objects.requireNonNull(Modifiers.get("abs"))));

		assertEquals("{player.x}b", copy.serialize());
		assertEquals("&bold{player.x:abs}b", model.serialize());
	}
}
