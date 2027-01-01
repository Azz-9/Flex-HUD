package me.azz_9.flex_hud.module.hud;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.CENTER;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.END;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.START;

import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.stream.IntStream;

import me.azz_9.flex_hud.client.config.FlexHudConfig;
import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorMode;
import me.azz_9.flex_hud.client.modules.hud.DisplayMode;
import me.azz_9.flex_hud.screen.ModuleConfigScreen;
import me.azz_9.flex_hud.testing.FakeMinecraft;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexElement;
import me.azz_9.flex_lib.client.component.FlexNode;
import me.azz_9.flex_lib.client.config.ConfigOption;
import me.azz_9.flex_lib.client.geometry.Box;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.property.Display;
import me.azz_9.flex_lib.config.ConfigEntry;

/** Where the modules made of icons and items put them, in the layout editor, in a window of 640x360. */
class ItemModulesTest {

	private static final HudContext PREVIEW = new HudContext(true);

	private FakeMinecraft game;
	private HudModule module;

	/** The world gives their components to the items. */
	@BeforeAll
	static void createItems() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		for (Item item : List.of(Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS, Items.BOW, Items.SHIELD)) {
			item.builtInRegistryHolder().bindComponents(DataComponentMap.builder()
					.set(DataComponents.MAX_STACK_SIZE, 1).set(DataComponents.MAX_DAMAGE, 300).set(DataComponents.DAMAGE, 0).build());
		}
		for (Item item : List.of(Items.ARROW, Items.SPECTRAL_ARROW, Items.TIPPED_ARROW, Items.DIAMOND_BLOCK)) {
			item.builtInRegistryHolder().bindComponents(DataComponentMap.builder().set(DataComponents.MAX_STACK_SIZE, 64).build());
		}
	}

	@BeforeEach
	void enterWorld() {
		game = FakeMinecraft.install(640, 360);
		game.enterWorld();
	}

	@AfterEach
	void restore() {
		game.leaveWorld();
		FlexHudConfig.FILE.group(module.getID()).entries().values().forEach(ConfigEntry::resetToDefault);
	}

	private void show(String id) {
		Modules.getInstance(false);
		module = (HudModule) Modules.getConfigurableModules().stream().filter(other -> other.getID().equals(id)).findFirst().orElseThrow();
		show();
	}

	/** Twice, as some modules depend on where they were in the frame before. */
	private void show() {
		for (int i = 0; i < 2; i++) {
			module.prepare(PREVIEW);
			module.usedBoxes().forEach(box -> box.layout(640, 360));
		}
	}

	@SuppressWarnings("unchecked")
	private <T> void set(String option, T value) {
		((ConfigEntry<T>) FlexHudConfig.FILE.group(module.getID()).entries().get(option)).setValue(value);
		show();
	}

	private String size() {
		return module.box().getWidth() + "x" + module.box().getHeight();
	}

	/** The corner of what is in the box at {@code path}, the position of each element among its siblings that are shown. */
	private String corner(int... path) {
		FlexNode node = module.box().content();
		for (int index : path) {
			node = ((Div) node).children().stream()
					.filter(child -> !(child instanceof FlexElement element) || element.computedStyle().get(StyleProperties.DISPLAY) != Display.NONE)
					.toList().get(index);
		}
		Box box = node.borderBox();
		return box.roundedX() + "," + box.roundedY();
	}

	@Test
	void theTextOfTheHeldItemIsBesideIt() {
		show("held_item");
		assertEquals("54x16", size());
		assertEquals("0,0", corner(0, 0));
		assertEquals("18,4", corner(0, 1));
	}

	@Test
	void theHeldItemIsAtTheEdgeOfTheWindow() {
		show("held_item");
		module.box().setPlacement(HudPlacement.at(0, 0, END, START));
		show();
		assertEquals("38,0", corner(0, 0));
		assertEquals("0,4", corner(0, 1));
	}

	@Test
	void thereAreNoItemsOutsideOfAWorld() {
		game.leaveWorld();
		show("held_item");
		assertEquals("flex_hud.held_item".length() * 6 + "x16", size());

		show("armor_status");
		// the longest name, and seven lines
		assertEquals("flex_hud.armor_status.piece.chestplate".length() * 6 + "x118", size());

		show("inventory_display");
		assertEquals("164x56", size());
		assertEquals("4,24", corner(0, 0, 0));
	}

	@Test
	void theInventoryHasThreeRowsOfNineSlots() {
		show("inventory_display");
		assertEquals("164x56", size());
		IntStream.range(0, 27).forEach(i -> assertEquals((2 + i % 9 * 18) + "," + (2 + i / 9 * 18), corner(0, i)));
	}

	@Test
	void theWeatherIsAnIcon() {
		show("weather_display");
		assertEquals("16x16", size());
	}

	@Test
	void theKeysDoNotMoveWhenTheButtonsOfTheMouseAreHidden() {
		show("key_strokes");
		assertEquals("70x82", size());
		assertEquals("24,1", corner(0, 0));
		assertEquals("1,24", corner(0, 1, 0));
		assertEquals("24,24", corner(0, 1, 1));
		assertEquals("47,24", corner(0, 1, 2));
		assertEquals("1,47", corner(0, 2));
		assertEquals("1,59", corner(0, 3, 0));
		assertEquals("36,59", corner(0, 3, 1));

		set("displayCps", false);
		assertEquals("70x82", size());
		assertEquals("24,1", corner(0, 0));
	}

	/** Two effects, "Speed 2" and "Fire Resistance 1": 42 and 102 pixels. */
	@ParameterizedTest
	@CsvSource(delimiter = ';', value = {
			"RIGHT; RIGHT; 122x44; 104,0; 60,0",
			"LEFT; RIGHT; 122x44; 44,0; 0,0",
			"LEFT; LEFT; 122x44; 0,0; 20,0",
			"RIGHT; TOP; 102x84; 84,0; 60,20",
			"LEFT; BOTTOM; 102x84; 0,21; 0,0"
	})
	void theEffectsAreAligned(String alignment, String iconPlacement, String size, String icon, String texts) {
		// the durations blink with the time of the world
		game.leaveWorld();
		show("potion_effect");
		setByName("alignment", alignment);
		setByName("iconPlacement", iconPlacement);
		assertEquals(size, size());
		assertEquals(icon, corner(0, 0));
		assertEquals(texts, corner(0, 1));
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private void setByName(String option, String name) {
		ConfigEntry entry = FlexHudConfig.FILE.group(module.getID()).entries().get(option);
		set(option, Enum.valueOf((Class) ((Enum) entry.defaultValue()).getDeclaringClass(), name));
	}

	@Test
	void theArmorIsInOneColumn() {
		show("armor_status");
		// "100%" is the widest text
		assertEquals("41x118", size());
		assertEquals(1, module.getMovableBoxes().size());
		for (int i = 0; i < 7; i++) assertEquals("0," + i * 17, corner(i));
		assertEquals("0,0", corner(0, 0));
		assertEquals("17,4", corner(0, 1));
	}

	@Test
	void theItemsOfTheArmorAreOnTheSideOfTheWindow() {
		show("armor_status");
		module.box().setPlacement(HudPlacement.at(0, 0, END, START));
		show();
		assertEquals("25,0", corner(0, 0));
		assertEquals("0,4", corner(0, 1));
		// the last line is shorter: "64"
		assertEquals("12,102", corner(6));
	}

	@Test
	void theArmorCanBeInOneRow() {
		show("armor_status");
		set("displayMode", DisplayMode.HORIZONTAL);
		// without a gap after the last item
		assertEquals(6 * (41 + 4) + 29 + "x16", size());
		set("separateArrowTypes", true);
		assertEquals(6 * (41 + 4) + 2 * (29 + 4) + 29 + "x16", size());
	}

	@Test
	void eachPieceOfArmorCanHaveItsBox() {
		show("armor_status");
		set("moveEachPiecesIndependently", true);
		assertEquals(7, module.getMovableBoxes().size());
		assertEquals("41x16", size());
		assertEquals(29, module.boxes().get(6).getWidth());

		set("showHelmet", false);
		set("separateArrowTypes", true);
		assertEquals(module.boxes().subList(1, 9), module.getMovableBoxes());

		set("moveEachPiecesIndependently", false);
		assertEquals(List.of(module.box()), module.getMovableBoxes());
		assertEquals("41x" + (8 * 17 - 1), size());
	}

	/** In the release 1.4, the sides were compared with the size of the window in pixels of the screen. */
	@Test
	void eachPieceOfArmorFollowsItsOwnSideOfTheWindow() {
		show("armor_status");
		set("moveEachPiecesIndependently", true);
		module.boxes().get(1).setPlacement(HudPlacement.at(-10, 0, END, START));
		show();
		assertEquals(0, itemX(0));
		assertEquals(25, itemX(1));
	}

	private int itemX(int box) {
		Div line = (Div) module.boxes().get(box).content().children().getFirst();
		return ((FlexElement) line.children().getFirst()).borderBox().roundedX();
	}

	/** The names of the release 1.4: the files of the players have them. */
	@Test
	void theBoxesOfTheArmorAreNumberedInTheConfig() {
		show("armor_status");
		var entries = FlexHudConfig.FILE.group("armor_status").entries();
		for (int i = 0; i < 9; i++) {
			assertEquals(-30.0 + 17 * i, entries.get("offsetY-" + i).value());
			assertEquals(CENTER, entries.get("anchorY-" + i).value());
			assertEquals(1f, entries.get("scale-" + i).value());
		}
	}

	@Test
	void theAnchorModeIsThatOfAllTheBoxes() {
		show("armor_status");
		set("moveEachPiecesIndependently", true);
		int x = module.boxes().get(3).getRoundedX();
		ModuleConfigScreen screen = (ModuleConfigScreen) module.getConfigScreen(null);
		screen.init(640, 360);
		screen.session().options().stream().filter(option -> option.labelKey().endsWith("anchor_mode_x")).findFirst()
				.ifPresent(option -> setWorking(option, AnchorMode.END));
		assertEquals(END, module.boxes().get(3).getAnchorX());
		assertEquals(x, module.boxes().get(3).getRoundedX());

		screen.session().revert();
		assertEquals(HudPlacement.at(2, 21, START, CENTER), module.boxes().get(3).placement());
	}

	@SuppressWarnings("unchecked")
	private static void setWorking(ConfigOption<?> option, AnchorMode mode) {
		((ConfigOption<AnchorMode>) option).setWorkingValue(mode);
	}
}
