package me.azz_9.flex_hud.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import org.jspecify.annotations.Nullable;

import java.util.Locale;
import java.util.stream.IntStream;

import me.azz_9.flex_hud.client.config.Configurable;
import me.azz_9.flex_hud.client.config.FlexHudConfig;
import me.azz_9.flex_hud.client.gui.Colors;
import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.client.modules.customModules.CustomModule;
import me.azz_9.flex_hud.client.modules.customModules.CustomModuleFiles;
import me.azz_9.flex_hud.client.modules.customModules.CustomModuleRegistry;
import me.azz_9.flex_hud.screen.custom.CustomModuleScreen;
import me.azz_9.flex_lib.client.FlexColors;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.button.FlexButton;
import me.azz_9.flex_lib.client.component.button.FlexCycleButton;
import me.azz_9.flex_lib.client.component.input.TextInput;
import me.azz_9.flex_lib.client.config.gui.Clicks;
import me.azz_9.flex_lib.client.event.input.InputEvent;
import me.azz_9.flex_lib.client.screen.FlexScreen;
import me.azz_9.flex_lib.client.style.Sides;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.grid.Track;
import me.azz_9.flex_lib.client.style.grid.TrackList;
import me.azz_9.flex_lib.client.style.grid.TrackSize;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.AlignContent;
import me.azz_9.flex_lib.client.style.property.AlignSelf;
import me.azz_9.flex_lib.client.style.property.Border;
import me.azz_9.flex_lib.client.style.property.Display;
import me.azz_9.flex_lib.client.style.property.FlexDirection;
import me.azz_9.flex_lib.client.style.property.JustifyContent;
import me.azz_9.flex_lib.client.style.property.LineStyle;
import me.azz_9.flex_lib.client.style.property.Overflow;
import me.azz_9.flex_lib.client.style.property.ScrollBehavior;
import me.azz_9.flex_lib.client.style.property.ScrollbarGutter;
import me.azz_9.flex_lib.client.style.property.ScrollbarWidth;
import me.azz_9.flex_lib.client.style.property.TextAlign;

/** All the modules, to open their options, and to make new ones. */
public final class ModulesListScreen extends FlexScreen {

	private static final int TITLE_TOP = 7;
	private static final int TITLE_HEIGHT = 13;
	private static final int BAR_MARGIN = 5;
	private static final int BAR_BOTTOM = 8;
	private static final int BAR_BUTTON_WIDTH = 100;
	private static final int SEARCH_WIDTH = 200;
	private static final int DONE_WIDTH = 160;
	private static final int DONE_TOP = 5;
	private static final int DONE_BOTTOM = 7;

	private static final int CELL_WIDTH = 140;
	private static final int COLUMN_GAP = 10;
	private static final int ROW_GAP = 5;
	private static final int LIST_TOP = 2;
	private static final int LIST_BOTTOM = 7;
	private static final int SCROLLBAR_GAP = 8;
	/** What the columns leave on the sides, where the scrollbar is. */
	private static final int LIST_MARGIN = 30;

	// the lists of the game, whose textures are plain
	private static final int LIST_BACKGROUND = 0x70000000;
	private static final int SEPARATOR_LIGHT = 0x33ffffff;
	private static final int SEPARATOR_DARK = 0xbf000000;

	// made once: what was searched and where the list was are still there when the player comes back from a module
	private final Div bar = new Div();
	private final TextInput search = new TextInput();
	private final Div list = new Div();
	private @Nullable FlexCycleButton<Integer> columnsButton;

	public ModulesListScreen(@Nullable Screen parent) {
		super(Component.translatable("flex_hud.configuration_screen"), parent);
		fillBar();
		setUpList();
	}

	@Override
	protected void onInit() {
		root().declaredStyle()
			.set(StyleProperties.DISPLAY, Display.FLEX)
			.set(StyleProperties.FLEX_DIRECTION, FlexDirection.COLUMN);
		root().addAll(
			createTitle(), bar,
			createSeparator(SEPARATOR_LIGHT), createSeparator(SEPARATOR_DARK),
			list,
			createSeparator(SEPARATOR_DARK), createSeparator(SEPARATOR_LIGHT),
			createDoneButton()
		);
		showColumns();
		showModules();
	}

	/** The columns that fit are not the same. */
	@Override
	public void resize(Minecraft minecraft, int width, int height) {
		super.resize(minecraft, width, height);
		showColumns();
	}

	@Override
	public void onClose() {
		CustomModuleFiles.save();
		FlexHudConfig.save();
		super.onClose();
	}

	// the parts of the screen

	private Div createTitle() {
		Div line = new Div();
		line.addTextLiteral(title.getString());
		line.declaredStyle()
			.set(StyleProperties.MARGIN_TOP, Length.px(TITLE_TOP))
			.set(StyleProperties.HEIGHT, Length.px(TITLE_HEIGHT))
			.set(StyleProperties.FLEX_SHRINK, 0f)
			.set(StyleProperties.TEXT_ALIGN, TextAlign.CENTER)
			.set(StyleProperties.MINECRAFT_COLOR, Colors.WHITE);
		return line;
	}

	private void fillBar() {
		FlexButton createButton = new FlexButton();
		createButton.addText("flex_hud.configuration_screen.create_module");
		createButton.declaredStyle().set(StyleProperties.WIDTH, Length.px(BAR_BUTTON_WIDTH));
		Clicks.onPress(createButton, () -> minecraft.setScreen(new CustomModuleScreen(this, null)));

		search.setHint("flex_hud.configuration_screen.searchbar_placeholder");
		search.declaredStyle().set(StyleProperties.WIDTH, Length.px(SEARCH_WIDTH));
		search.events().addEventListener(InputEvent.class, event -> showModules());

		bar.declaredStyle()
			.set(StyleProperties.DISPLAY, Display.FLEX)
			.set(StyleProperties.JUSTIFY_CONTENT, JustifyContent.CENTER)
			.set(StyleProperties.FLEX_SHRINK, 0f)
			.set(StyleProperties.PADDING, Sides.of(Length.zero(), Length.px(BAR_MARGIN)))
			.set(StyleProperties.MARGIN_BOTTOM, Length.px(BAR_BOTTOM));
		bar.addAll(createButton, createBarGap(), search, createBarGap());
	}

	/** Takes some of the width of a large window, and gives it back first when there is not enough for the rest. */
	private static Div createBarGap() {
		Div gap = new Div();
		gap.declaredStyle()
			.set(StyleProperties.MARGIN_LEFT, Length.px(BAR_MARGIN))
			.set(StyleProperties.FLEX_BASIS, Length.vw(5))
			.set(StyleProperties.FLEX_SHRINK, 1000f);
		return gap;
	}

	private static Div createSeparator(int color) {
		Div line = new Div();
		line.declaredStyle()
			.set(StyleProperties.HEIGHT, Length.px(1))
			.set(StyleProperties.FLEX_SHRINK, 0f)
			.set(StyleProperties.BACKGROUND_COLOR, color);
		return line;
	}

	private void setUpList() {
		list.declaredStyle()
			.set(StyleProperties.DISPLAY, Display.GRID)
			.set(StyleProperties.JUSTIFY_CONTENT, JustifyContent.CENTER)
			.set(StyleProperties.ALIGN_CONTENT, AlignContent.START)
			.set(StyleProperties.COLUMN_GAP, Length.px(COLUMN_GAP))
			.set(StyleProperties.ROW_GAP, Length.px(ROW_GAP))
			.set(StyleProperties.PADDING, Sides.of(Length.px(LIST_TOP), Length.zero(), Length.px(LIST_BOTTOM), Length.zero()))
			.set(StyleProperties.FLEX_GROW, 1f)
			.set(StyleProperties.FLEX_BASIS, Length.zero())
			.set(StyleProperties.MIN_HEIGHT, Length.zero())
			.set(StyleProperties.OVERFLOW_Y, Overflow.AUTO)
			.set(StyleProperties.SCROLL_BEHAVIOR, ScrollBehavior.SMOOTH)
			.set(StyleProperties.SCROLLBAR_GUTTER, ScrollbarGutter.STABLE_BOTH_EDGES)
			.set(StyleProperties.BACKGROUND_COLOR, LIST_BACKGROUND);
	}

	private FlexButton createDoneButton() {
		FlexButton button = new FlexButton();
		button.addText("gui.done");
		button.declaredStyle()
			.set(StyleProperties.WIDTH, Length.px(DONE_WIDTH))
			.set(StyleProperties.FLEX_SHRINK, 0f)
			.set(StyleProperties.ALIGN_SELF, AlignSelf.CENTER)
			.set(StyleProperties.MARGIN, Sides.of(Length.px(DONE_TOP), Length.zero(), Length.px(DONE_BOTTOM), Length.zero()));
		Clicks.onPress(button, this::onClose);
		return button;
	}

	// the columns

	private int maxColumns() {
		int fitting = (width - LIST_MARGIN) / (CELL_WIDTH + COLUMN_GAP);
		return Math.max(1, Math.min(fitting, Modules.getConfigurableModules().size()));
	}

	/** Offers the columns that fit in the window. The choice of the player is kept, for when they fit again. */
	private void showColumns() {
		Integer[] choices = IntStream.rangeClosed(1, maxColumns()).boxed().toArray(Integer[]::new);
		int columns = Math.clamp(Modules.getInstance().numberOfColumns.value(), 1, choices.length);

		if (columnsButton != null) bar.remove(columnsButton);
		columnsButton = new FlexCycleButton<>("flex_hud.configuration_screen.columns", columns, choices, String::valueOf, this::chooseColumns);
		columnsButton.declaredStyle().set(StyleProperties.WIDTH, Length.px(BAR_BUTTON_WIDTH));
		bar.add(columnsButton);
		layOutColumns(columns);
	}

	private void chooseColumns(int columns) {
		Modules.getInstance().numberOfColumns.setValue(columns);
		layOutColumns(columns);
	}

	/**
	 * The scrollbar is next to the columns. What is on the sides is a border that is not seen, rather than a narrower
	 * list: the wheel works there too.
	 */
	private void layOutColumns(int columns) {
		int columnsWidth = columns * (CELL_WIDTH + COLUMN_GAP) - COLUMN_GAP;
		int sides = width - columnsWidth - 2 * (SCROLLBAR_GAP + (int) ScrollbarWidth.AUTO.size());
		int left = sides / 2;
		list.declaredStyle()
			.set(StyleProperties.GRID_TEMPLATE_COLUMNS, TrackList.of(Track.repeat(columns, TrackSize.px(CELL_WIDTH))))
			.set(StyleProperties.BORDER_LEFT, Border.of(Length.px(left), LineStyle.SOLID, FlexColors.TRANSPARENT))
			.set(StyleProperties.BORDER_RIGHT, Border.of(Length.px(sides - left), LineStyle.SOLID, FlexColors.TRANSPARENT));
	}

	// the modules

	/** Those that match what is searched. */
	private void showModules() {
		String query = search.value().toLowerCase(Locale.ROOT).strip();
		list.removeAll();
		for (Configurable module : Modules.getConfigurableModules()) {
			ModuleCell cell = createCell(module);
			if (cell.matches(query)) list.add(cell);
		}
	}

	private ModuleCell createCell(Configurable module) {
		ModuleCell cell = new ModuleCell(module, () -> minecraft.setScreen(module.getConfigScreen(this)));
		if (module instanceof CustomModule customModule) {
			cell.addEditButton(() -> minecraft.setScreen(new CustomModuleScreen(this, customModule)));
			cell.addDeleteButton(() -> delete(customModule));
		}
		return cell;
	}

	private void delete(CustomModule module) {
		CustomModuleRegistry.unregister(module);
		// one module less may be one column less
		showColumns();
		showModules();
	}
}
