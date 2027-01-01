package me.azz_9.flex_hud.module.hud;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

import me.azz_9.flex_hud.CommonClass;
import me.azz_9.flex_hud.client.config.FlexHudConfig;
import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.module.Module;
import me.azz_9.flex_hud.screen.ModuleConfigScreen;
import me.azz_9.flex_hud.testing.FakeMinecraft;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexNode;
import me.azz_9.flex_lib.client.component.FlexText;
import me.azz_9.flex_lib.client.config.ConfigOption;

/** What all the modules have in common. There is no language in the tests: the texts are the translation keys. */
class HudModulesTest {

	private static final HudContext PREVIEW = new HudContext(true);
	/** The options that no screen ever showed. */
	private static final Set<String> ONLY_IN_THE_FILE = Set.of("titles.color", "titles.chroma_color");

	/** The sound of the buttons is in a registry. */
	@BeforeAll
	static void loadRegistries() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@BeforeEach
	void editTheLayout() {
		FakeMinecraft.install(640, 360);
		CommonClass.isEditingLayout = true;
	}

	@AfterEach
	void stopEditingTheLayout() {
		CommonClass.isEditingLayout = false;
	}

	private static Stream<Module> modules() {
		Modules.getInstance(false);
		return Modules.getConfigurableModules().stream().filter(Module.class::isInstance).map(Module.class::cast);
	}

	private static HudModule module(String id) {
		return (HudModule) modules().filter(module -> module.getID().equals(id)).findFirst().orElseThrow();
	}

	private static String textOf(Div parent) {
		StringBuilder text = new StringBuilder();
		for (FlexNode child : parent.children()) {
			if (child instanceof FlexText) text.append(child);
			else if (child instanceof Div div) text.append(textOf(div));
		}
		return text.toString();
	}

	@ParameterizedTest
	@CsvSource({
			"fps, 100 FPS",
			"ping, 20 ms",
			"server_address, play.hypixel.net",
			"memory_usage, Mem: 50%",
			"cpu_usage, CPU: 50%",
			"gpu_usage, GPU: 50%",
			"day_counter, flex_hud.day_counter.hud.prefix 5",
			"light_level, flex_hud.light_level: 7",
			"cps, 0 | 0 CPS",
			"biome_display, Biome: plains",
			"nether_coordinates, Nether: 1 -6",
			"entity_count, flex_hud.entity_count.text.entities",
			"toggle_sprint, Sprinting (Toggled)",
			"toggle_sneak, Sneaking (Toggled)",
			"full_inventory_indicator, flex_hud.full_inventory_indicator.label"
	})
	void theLayoutEditorShowsAnExample(String id, String expected) {
		HudModule module = module(id);
		module.prepare(PREVIEW);
		module.box().layout(640, 360);

		assertEquals(expected, textOf(module.box().content()));
		int iconWidth = id.equals("server_address") ? 16 : 0;
		assertEquals(expected.length() * FakeMinecraft.CHAR_WIDTH + iconWidth, module.box().getWidth());
		assertEquals(iconWidth == 0 ? 9 : 14, module.box().getHeight());
	}

	@ParameterizedTest
	@MethodSource("modules")
	void theConfigScreenShowsEveryOptionOfTheModule(Module module) {
		ModuleConfigScreen screen = (ModuleConfigScreen) module.getConfigScreen(null);
		screen.init(640, 360);
		screen.root().updateFrame();

		List<ConfigOption<?>> options = screen.session().options();
		// the place of the box is chosen in the layout editor
		long inConfig = FlexHudConfig.FILE.group(module.getID()).entries().keySet().stream()
				.filter(key -> !key.matches("(offsetX|offsetY|anchorX|anchorY|scale)(-\\d)?"))
				.filter(key -> !ONLY_IN_THE_FILE.contains(module.getID() + "." + key))
				.count();
		assertEquals(inConfig, options.size());
	}

	@ParameterizedTest
	@ValueSource(strings = {"en_us", "fr_fr"})
	void theOptionsAreTranslated(String language) throws IOException {
		JsonObject translations = translations(language);
		assertAll(modules().flatMap(module -> {
			ModuleConfigScreen screen = (ModuleConfigScreen) module.getConfigScreen(null);
			return Stream.concat(Stream.of("flex_hud." + module.getID()), screen.session().options().stream().map(ConfigOption::labelKey));
		}).map(key -> () -> assertTrue(translations.has(key), key)));
	}

	private static JsonObject translations(String language) throws IOException {
		String path = "/assets/flex_hud/lang/" + language + ".json";
		try (InputStream stream = Objects.requireNonNull(HudModulesTest.class.getResourceAsStream(path), path);
				Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
			return JsonParser.parseReader(reader).getAsJsonObject();
		}
	}
}
