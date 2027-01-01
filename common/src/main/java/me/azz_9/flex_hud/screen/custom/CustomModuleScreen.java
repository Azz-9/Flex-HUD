package me.azz_9.flex_hud.screen.custom;

import com.demonwav.mcdev.annotations.Translatable;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import org.jspecify.annotations.Nullable;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

import me.azz_9.flex_hud.client.config.FlexHudConfig;
import me.azz_9.flex_hud.client.gui.Colors;
import me.azz_9.flex_hud.client.modules.customModules.CustomModule;
import me.azz_9.flex_hud.client.modules.customModules.CustomModuleFiles;
import me.azz_9.flex_hud.client.modules.customModules.CustomModuleRegistry;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexElement;
import me.azz_9.flex_lib.client.component.button.FlexButton;
import me.azz_9.flex_lib.client.component.input.TextInput;
import me.azz_9.flex_lib.client.config.ConfigSession;
import me.azz_9.flex_lib.client.config.TrackableChanges;
import me.azz_9.flex_lib.client.config.gui.Clicks;
import me.azz_9.flex_lib.client.config.gui.SavableScreen;
import me.azz_9.flex_lib.client.event.input.InputEvent;
import me.azz_9.flex_lib.client.style.Sides;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Dimension;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.AlignItems;
import me.azz_9.flex_lib.client.style.property.Display;
import me.azz_9.flex_lib.client.style.property.FlexDirection;
import me.azz_9.flex_lib.client.style.property.FontStyle;
import me.azz_9.flex_lib.client.style.property.Overflow;

/** Where the player makes a module, or changes one of theirs: its name, and its content with variables. */
public final class CustomModuleScreen extends SavableScreen {

	private static final int GAP = 20;
	private static final int LINE_HEIGHT = 21;
	private static final int TOP = 20;
	private static final int CONDITION_GAP = 8;
	private static final int CONDITION_PADDING = 6;
	private static final int CONDITION_HEIGHT = 19;
	private static final int MAX_CONTENT_LENGTH = 200;

	/** Null for a new one, until it is saved. */
	private @Nullable CustomModule module;

	// made once: they keep what was typed
	private final TextInput name = new TextInput();
	private final Div nameFeedback = new Div();
	private final ContentField content;
	private final ModulePreview preview;
	private final VariablesPanel variables;

	/** @param module the one to change, or null to make one */
	public CustomModuleScreen(@Nullable Screen parent, @Nullable CustomModule module) {
		super(Component.translatable("flex_hud.configuration_screen.create_module"), parent, new ConfigSession(FlexHudConfig.FILE));
		this.module = module;
		String savedName = module == null ? "" : module.getName().getString();
		String savedText = module == null ? "" : module.getText();

		name.setValue(savedName);
		name.setNarrationLabel("flex_hud.create_module_screen.module_name");
		name.events().addEventListener(InputEvent.class, event -> onNameChanged());
		applyFieldSize(name);

		content = new ContentField(this, savedText, MAX_CONTENT_LENGTH);
		content.setHint("flex_hud.create_module_screen.module_content.placeholder");
		content.setNarrationLabel("flex_hud.create_module_screen.module_content");
		applyFieldSize(content);

		preview = new ModulePreview(savedText);
		content.setOnChange(() -> {
			preview.show(content.text());
			session().notifyChanged();
		});
		variables = new VariablesPanel(content::insertVariable);

		nameFeedback.declaredStyle()
			.set(StyleProperties.HEIGHT, Length.px(GAP))
			.set(StyleProperties.DISPLAY, Display.FLEX)
			.set(StyleProperties.ALIGN_ITEMS, AlignItems.CENTER)
			.set(StyleProperties.OVERFLOW_X, Overflow.AUTO_CONTENT_MINECRAFT_SCROLL)
			.set(StyleProperties.FONT_STYLE, FontStyle.ITALIC)
			.set(StyleProperties.MINECRAFT_COLOR, Colors.RED);

		session()
			.track(new TrackedText(savedName, name::value, this::restoreName, () -> nameProblem() == null && !name.value().isBlank()))
			.track(new TrackedText(savedText, content::text, content::setText, () -> !content.text().isEmpty()));
	}

	private static void applyFieldSize(FlexElement field) {
		field.declaredStyle()
			.set(StyleProperties.WIDTH, Length.percent(100))
			.set(StyleProperties.HEIGHT, Length.px(LINE_HEIGHT))
			.set(StyleProperties.FLEX_SHRINK, 0f);
	}

	// the parts of the screen

	@Override
	protected void onInitContent(Div parent) {
		Div fields = new Div();
		fields.declaredStyle()
			.set(StyleProperties.DISPLAY, Display.FLEX)
			.set(StyleProperties.FLEX_DIRECTION, FlexDirection.COLUMN)
			.set(StyleProperties.FLEX_GROW, 1f)
			.set(StyleProperties.MIN_WIDTH, Length.zero())
			.set(StyleProperties.PADDING, Sides.of(Length.vh(TOP), Length.px(GAP), Length.zero(), Length.px(GAP)));
		Div previewLine = createLine("flex_hud.create_module_screen.preview");
		previewLine.declaredStyle().set(StyleProperties.MARGIN_TOP, Length.px(GAP));
		fields.addAll(
			createLine("flex_hud.create_module_screen.module_name"), name, nameFeedback,
			createContentLine(), content,
			previewLine, preview
		);

		Div columns = new Div();
		columns.declaredStyle()
			.set(StyleProperties.DISPLAY, Display.FLEX)
			.set(StyleProperties.FLEX_GROW, 1f)
			.set(StyleProperties.FLEX_BASIS, Length.zero())
			.set(StyleProperties.MIN_HEIGHT, Length.zero());
		columns.addAll(variables, fields);
		parent.add(columns);
	}

	private static Div createLine(@Translatable String label) {
		Div line = new Div();
		line.addText(label);
		line.declaredStyle()
			.set(StyleProperties.DISPLAY, Display.FLEX)
			.set(StyleProperties.ALIGN_ITEMS, AlignItems.CENTER)
			.set(StyleProperties.HEIGHT, Length.px(LINE_HEIGHT))
			.set(StyleProperties.FLEX_SHRINK, 0f)
			.set(StyleProperties.COLUMN_GAP, Length.px(CONDITION_GAP))
			.set(StyleProperties.MINECRAFT_COLOR, Colors.WHITE);
		return line;
	}

	private Div createContentLine() {
		FlexButton condition = new FlexButton();
		condition.addText("flex_hud.create_module_screen.editor.add_condition");
		condition.declaredStyle()
			.set(StyleProperties.WIDTH, Dimension.auto())
			.set(StyleProperties.HEIGHT, Length.px(CONDITION_HEIGHT))
			.set(StyleProperties.PADDING, Sides.of(Length.zero(), Length.px(CONDITION_PADDING)));
		Clicks.onPress(condition, content::insertCondition);
		// it goes in place of the selection, and its popup gets the keyboard
		EditorTheme.keepFocus(condition);

		Div line = createLine("flex_hud.create_module_screen.module_content");
		line.add(condition);
		return line;
	}

	// the name

	private void onNameChanged() {
		showNameProblem();
		session().notifyChanged();
	}

	private void restoreName(String savedName) {
		name.setValue(savedName);
		showNameProblem();
	}

	private void showNameProblem() {
		nameFeedback.removeAll();
		String problem = nameProblem();
		if (problem != null) nameFeedback.addText(problem);
	}

	/** The translation key of what is wrong with the name, or null. */
	private @Nullable String nameProblem() {
		String newName = name.value();
		// one that the mod accepted before is kept
		if (module != null && newName.equals(module.getName().getString())) return null;
		String id = CustomModuleRegistry.nameToId(newName.strip());
		if (CustomModuleRegistry.isRegistered(id) && (module == null || !id.equals(module.getID()))) {
			return "flex_hud.create_module_screen.module_name.name_already_used";
		}
		return CustomModuleRegistry.isValidName(newName) ? null : "flex_hud.create_module_screen.module_name.forbidden_character";
	}

	// what the player does

	@Override
	protected void onSave() {
		String newName = name.value().strip();
		if (module == null) {
			CustomModule made = CustomModule.fromText(newName, content.text());
			CustomModuleRegistry.register(made);
			// the screen stays open when a file cannot be written: then the player changes this one
			module = made;
		} else {
			CustomModuleRegistry.update(module, newName, content.text());
		}
		CustomModuleFiles.save();
		// with the options of the module
		super.onSave();
	}

	/** What asks to confirm is under the popups. */
	@Override
	public void onClose() {
		content.closePopup();
		super.onClose();
	}

	@Override
	public void removed() {
		super.removed();
		preview.close();
	}

	@Override
	public boolean isInputCaptured() {
		FlexElement focused = focusedElement();
		return focused instanceof ContentField || focused instanceof TextInput || super.isInputCaptured();
	}

	/** To call when the language or the resource packs changed: the variables are made again. */
	public void onVariablesReloaded() {
		content.reload();
		variables.reload();
		preview.reload();
	}

	/** One of the two texts that are saved with the module. */
	private static final class TrackedText implements TrackableChanges {
		private String saved;
		private final Supplier<String> current;
		private final Consumer<String> restore;
		private final BooleanSupplier valid;

		private TrackedText(String saved, Supplier<String> current, Consumer<String> restore, BooleanSupplier valid) {
			this.saved = saved;
			this.current = current;
			this.restore = restore;
			this.valid = valid;
		}

		@Override
		public boolean hasChanged() {
			return !current.get().equals(saved);
		}

		@Override
		public void revertChanges() {
			restore.accept(saved);
		}

		/** The screen has just given the two to the module. */
		@Override
		public void commitChanges() {
			saved = current.get();
		}

		@Override
		public boolean isValid() {
			return valid.getAsBoolean();
		}
	}
}
