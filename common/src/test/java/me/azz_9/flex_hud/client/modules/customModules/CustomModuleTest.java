package me.azz_9.flex_hud.client.modules.customModules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import me.azz_9.flex_hud.client.config.FlexHudConfig;
import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.client.modules.customModules.modifiers.Modifiers;
import me.azz_9.flex_hud.client.tickables.ChromaColorTickable;
import me.azz_9.flex_hud.module.hud.HudBox;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.screen.ModuleConfigScreen;
import me.azz_9.flex_hud.testing.FakeMinecraft;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexNode;
import me.azz_9.flex_lib.client.style.StyleProperties;

class CustomModuleTest {

	private static final HudContext IN_GAME = new HudContext(false);
	private static final int WHITE = 0xffffffff;
	private static final int GREEN = 0xff55ff55;

	private CustomModule module;

	@BeforeAll
	static void loadTheSyntax() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		Modifiers.init();
	}

	@BeforeEach
	void openAWindow() {
		FakeMinecraft.install(640, 360);
		Modules.getInstance(false);
	}

	@AfterEach
	void deleteTheModule() {
		CustomModuleRegistry.unregister(module);
		assertFalse(FlexHudConfig.FILE.groups().containsKey(module.getID()));
	}

	private List<FlexNode> show(String text) {
		if (module == null) {
			module = CustomModule.fromText("Test", text);
			CustomModuleRegistry.register(module);
		} else {
			CustomModuleRegistry.update(module, "Test", text);
		}
		return parts();
	}

	private HudBox box() {
		return (HudBox) module.getMovableBoxes().getFirst();
	}

	private List<FlexNode> parts() {
		module.updateContent(IN_GAME);
		box().layout(640, 360);
		return box().content().children();
	}

	private static String textOf(FlexNode part) {
		return ((Div) part).child(0).toString();
	}

	private static int colorOf(FlexNode part) {
		return part.usedStyle().get(StyleProperties.COLOR);
	}

	@Test
	void eachPartHasItsColor() {
		List<FlexNode> parts = show("a&greenbc&greend");

		assertEquals(List.of("a", "bc", "d"), parts.stream().map(CustomModuleTest::textOf).toList());
		assertEquals(List.of(WHITE, GREEN, WHITE), parts.stream().map(CustomModuleTest::colorOf).toList());
		assertEquals(4 * FakeMinecraft.CHAR_WIDTH, box().getWidth());
		assertEquals(9, box().getHeight());
	}

	@Test
	void theStylesAreFormattingCodes() {
		List<FlexNode> parts = show("&bold&underline&strikethrough&obfuscateda");

		assertEquals(List.of("§l§n§m§ka"), parts.stream().map(CustomModuleTest::textOf).toList());
	}

	@Test
	void thePartsAreKeptWhenTheTextChanges() {
		FlexNode first = show("a&greenb").getFirst();

		assertSame(first, show("c").getFirst());
		assertEquals(1, box().content().children().size());
		assertEquals("c", textOf(first));
		assertEquals(3, show("&greend&greene&greenf").size());
	}

	@Test
	void theChromaHasTheColorOfTheMoment() {
		show("&chromaa");
		new ChromaColorTickable().tick(FakeMinecraft.install(640, 360));

		assertEquals(ChromaColorTickable.getColor(), colorOf(parts().getFirst()));
	}

	@Test
	void itsScreenHasTheOptionsOfTheTexts() {
		show("a");
		assertTrue(module.isEnabled());

		ModuleConfigScreen screen = (ModuleConfigScreen) module.getConfigScreen(null);
		assertEquals("flex_hud.global.config.enabled", screen.session().options().getFirst().labelKey());
		assertEquals(9, screen.session().options().size());
	}
}
