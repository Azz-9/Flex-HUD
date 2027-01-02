package me.azz_9.flex_hud.screen;

import static me.azz_9.flex_hud.Constants.MOD_ID;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import org.jspecify.annotations.Nullable;

import java.net.URI;

import me.azz_9.flex_hud.client.Keybinds;
import me.azz_9.flex_hud.client.config.FlexHudConfig;
import me.azz_9.flex_hud.client.gui.Colors;
import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.client.profiles.Profiles;
import me.azz_9.flex_hud.screen.layout.EditLayoutScreen;
import me.azz_9.flex_hud.utils.UpdateChecker;
import me.azz_9.flex_lib.client.animation.Ease;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexElement;
import me.azz_9.flex_lib.client.component.button.FlexButton;
import me.azz_9.flex_lib.client.component.image.SpriteImg;
import me.azz_9.flex_lib.client.config.gui.Clicks;
import me.azz_9.flex_lib.client.screen.FlexScreen;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.Transition;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.AlignItems;
import me.azz_9.flex_lib.client.style.property.Display;
import me.azz_9.flex_lib.client.style.property.FontStyle;
import me.azz_9.flex_lib.client.style.property.JustifyContent;
import me.azz_9.flex_lib.client.style.property.Position;
import me.azz_9.flex_lib.client.style.property.TextAlign;
import me.azz_9.flex_lib.client.style.property.Transform;

/** The menu of the mod: to turn it off, to go to the modules, to the profiles or to the layout editor. */
public final class OptionsScreen extends FlexScreen {

	private static final Identifier ENABLED_SPRITE = sprite("options_screen/enabled");
	private static final Identifier DISABLED_SPRITE = sprite("options_screen/disabled");
	private static final Identifier EDIT_LAYOUT_SPRITE = sprite("options_screen/edit_layout");
	private static final Identifier LOGO = sprite("logo_without_bg");

	private static final int MAIN_BUTTON_WIDTH = 120;
	private static final int BUTTON_GAP = 10;
	private static final int LOGO_SIZE = 64;
	private static final int LOGO_GAP = 9;
	private static final int WARNING_GAP = 40;
	private static final int UPDATE_GAP = 55;

	private static final long OPENING_DURATION = 500;
	/** How much the logo goes up while the menu opens. */
	private static final int LOGO_RISE = 16;

	private @Nullable Menu menu;

	public OptionsScreen() {
		this(null);
	}

	public OptionsScreen(@Nullable Screen parent) {
		super(Component.translatable("flex_hud.options_screen"), parent);
	}

	private static Identifier sprite(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, "icon/" + path);
	}

	@Override
	protected void onInit() {
		root().declaredStyle()
			.set(StyleProperties.DISPLAY, Display.FLEX)
			.set(StyleProperties.ALIGN_ITEMS, AlignItems.CENTER)
			.set(StyleProperties.JUSTIFY_CONTENT, JustifyContent.CENTER);
		menu = root().add(new Menu());
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		if (menu != null) {
			menu.open();
			// the check may finish while the screen is already open
			menu.showUpdate(UpdateChecker.isUpdateAvailable() && !UpdateChecker.isUpdateDismissed());
		}
		super.extractRenderState(graphics, mouseX, mouseY, delta);
	}

	private void openModules() {
		minecraft.gui.setScreen(new ModulesListScreen(this));
	}

	private void openProfiles() {
		minecraft.gui.setScreen(new ProfilesScreen(this));
	}

	private void openLayoutEditor() {
		minecraft.gui.setScreen(new EditLayoutScreen(this));
	}

	private void openUpdate() {
		URI page = UpdateChecker.getLatestVersionPage();
		if (page == null) return;
		UpdateChecker.dismissUpdate();
		ConfirmLinkScreen.confirmLinkNow(this, page);
	}

	/** The key that opens the menu closes it too. */
	@Override
	public boolean keyPressed(KeyEvent event) {
		if (Keybinds.openMenu().matches(event)) {
			onClose();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (Keybinds.openMenu().matchesMouse(event)) {
			onClose();
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public void onClose() {
		FlexHudConfig.save();
		super.onClose();
	}

	/** A row of buttons, and what is above and below it. */
	private final class Menu extends Div {

		private final SpriteImg logo = new SpriteImg(LOGO);
		private final IconButton enableButton = new IconButton(ENABLED_SPRITE);
		private final Div disabledWarning = new Div();
		private final FlexButton updateButton = new FlexButton();

		private Menu() {
			declaredStyle()
				.set(StyleProperties.POSITION, Position.RELATIVE)
				.set(StyleProperties.DISPLAY, Display.FLEX)
				.set(StyleProperties.COLUMN_GAP, Length.px(BUTTON_GAP))
				.set(StyleProperties.OPACITY, 0f)
				.transition(new Transition<>(StyleProperties.OPACITY, OPENING_DURATION, Ease.EASE_OUT_QUAD));

			logo.declaredStyle()
				.set(StyleProperties.POSITION, Position.ABSOLUTE)
				.set(StyleProperties.BOTTOM, Length.px(IconButton.SIZE + LOGO_GAP))
				.set(StyleProperties.LEFT, Length.percent(50))
				.set(StyleProperties.MARGIN_LEFT, Length.px(-LOGO_SIZE / 2f))
				.set(StyleProperties.WIDTH, Length.px(LOGO_SIZE))
				.set(StyleProperties.HEIGHT, Length.px(LOGO_SIZE))
				.set(StyleProperties.TRANSFORM, Transform.builder().translateY(Length.px(LOGO_RISE)).build())
				.transition(new Transition<>(StyleProperties.TRANSFORM, OPENING_DURATION, Ease.EASE_OUT_QUAD));

			Clicks.onPress(enableButton, this::toggleMod);

			FlexButton modulesButton = new FlexButton();
			modulesButton.addText("flex_hud.options_screen.modules");
			modulesButton.declaredStyle().set(StyleProperties.WIDTH, Length.px(MAIN_BUTTON_WIDTH));
			Clicks.onPress(modulesButton, OptionsScreen.this::openModules);

			IconButton layoutButton = new IconButton(EDIT_LAYOUT_SPRITE);
			layoutButton.setNarrationLabel("flex_hud.edit_layout_screen");
			Clicks.onPress(layoutButton, OptionsScreen.this::openLayoutEditor);

			FlexButton profilesButton = new FlexButton();
			profilesButton.addTextLiteral(Component.translatable("flex_hud.options_screen.profile", Profiles.active().name()).getString());
			profilesButton.setDisabled(!Profiles.areAvailable());
			placeBelow(profilesButton, BUTTON_GAP);
			Clicks.onPress(profilesButton, OptionsScreen.this::openProfiles);

			disabledWarning.addText("flex_hud.options_screen.mod_is_disabled_warning");
			disabledWarning.declaredStyle()
				.set(StyleProperties.MINECRAFT_COLOR, Colors.RED)
				.set(StyleProperties.FONT_STYLE, FontStyle.ITALIC)
				.set(StyleProperties.TEXT_ALIGN, TextAlign.CENTER);
			placeBelow(disabledWarning, WARNING_GAP);

			updateButton.addText("flex_hud.options_screen.update");
			placeBelow(updateButton, UPDATE_GAP);
			updateButton.declaredStyle()
				.set(StyleProperties.LEFT, Length.px(IconButton.SIZE + BUTTON_GAP))
				.set(StyleProperties.WIDTH, Length.px(MAIN_BUTTON_WIDTH));
			Clicks.onPress(updateButton, OptionsScreen.this::openUpdate);

			addAll(logo, enableButton, modulesButton, layoutButton, profilesButton, disabledWarning, updateButton);
			showUpdate(false);
			showState();
		}

		private static void placeBelow(FlexElement element, int gap) {
			element.declaredStyle()
				.set(StyleProperties.POSITION, Position.ABSOLUTE)
				.set(StyleProperties.TOP, Length.px(IconButton.SIZE + gap))
				.set(StyleProperties.LEFT, Length.zero())
				.set(StyleProperties.WIDTH, Length.percent(100));
		}

		/** To be called once the menu has been laid out: a transition needs a state to start from. */
		private void open() {
			declaredStyle().set(StyleProperties.OPACITY, 1f);
			logo.declaredStyle().set(StyleProperties.TRANSFORM, Transform.empty());
		}

		private void showUpdate(boolean shown) {
			updateButton.declaredStyle().set(StyleProperties.VISIBLE, shown);
		}

		private void toggleMod() {
			Modules.getInstance().isEnabled.setValue(!Modules.getInstance().isEnabled.value());
			showState();
		}

		private void showState() {
			boolean enabled = Modules.getInstance().isEnabled.value();
			enableButton.setSprite(enabled ? ENABLED_SPRITE : DISABLED_SPRITE);
			enableButton.setTooltip(enabled ? "flex_hud.options_screen.disable.tooltip" : "flex_hud.options_screen.enable.tooltip");
			disabledWarning.declaredStyle().set(StyleProperties.VISIBLE, !enabled);
		}
	}
}
