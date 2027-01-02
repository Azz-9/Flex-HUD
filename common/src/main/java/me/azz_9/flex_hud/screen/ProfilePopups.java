package me.azz_9.flex_hud.screen;

import com.demonwav.mcdev.annotations.Translatable;

import net.minecraft.network.chat.Component;

import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.util.List;

import me.azz_9.flex_hud.client.gui.Colors;
import me.azz_9.flex_hud.client.profiles.Profile;
import me.azz_9.flex_hud.client.profiles.Profiles;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexElement;
import me.azz_9.flex_lib.client.component.FlexPopup;
import me.azz_9.flex_lib.client.component.button.FlexButton;
import me.azz_9.flex_lib.client.component.input.TextInput;
import me.azz_9.flex_lib.client.config.gui.Clicks;
import me.azz_9.flex_lib.client.config.gui.UnsavedChangesDialog;
import me.azz_9.flex_lib.client.event.input.InputEvent;
import me.azz_9.flex_lib.client.event.keyboard.KeyDownEvent;
import me.azz_9.flex_lib.client.style.Sides;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.Border;
import me.azz_9.flex_lib.client.style.property.Display;
import me.azz_9.flex_lib.client.style.property.FlexDirection;
import me.azz_9.flex_lib.client.style.property.LineStyle;
import me.azz_9.flex_lib.client.style.property.WhiteSpace;

/** What the buttons of {@link ProfilesScreen} ask before they do something. */
final class ProfilePopups {

	private static final int WIDTH = 200;
	private static final int PADDING = 6;
	private static final int MAX_NAME_LENGTH = 32;

	/** What to do with the name the player chose. */
	@FunctionalInterface
	interface NameAction {
		void accept(String name) throws IOException;
	}

	private ProfilePopups() {
	}

	/**
	 * Asks for the name of a profile.
	 *
	 * @param confirmKey the text of the button that confirms
	 * @param renamed    the profile that has the name for now, or null for a new one
	 */
	static void openName(ProfilesScreen screen, FlexElement anchor, @Translatable String confirmKey, String name, @Nullable Profile renamed, NameAction action) {
		TextInput input = new TextInput();
		input.setMaxLength(MAX_NAME_LENGTH);
		input.setValue(name.substring(0, Math.min(name.length(), MAX_NAME_LENGTH)));
		input.setHint("flex_hud.profiles_screen.name");
		input.setNarrationLabel("flex_hud.profiles_screen.name");
		input.declaredStyle()
			.set(StyleProperties.WIDTH, Length.percent(100))
			.set(StyleProperties.FLEX_SHRINK, 0f);

		Div problem = new Div();
		problem.addText("flex_hud.profiles_screen.name.already_used");
		problem.declaredStyle()
			.set(StyleProperties.WHITE_SPACE, WhiteSpace.WRAP)
			.set(StyleProperties.MINECRAFT_COLOR, Colors.RED);

		FlexButton confirm = createButton(confirmKey);
		FlexButton cancel = createButton("gui.cancel");
		Div content = createContent(input, problem, ModulePanel.createButtonRow(List.of(confirm, cancel)));

		Runnable check = () -> {
			boolean taken = Profiles.isNameTaken(input.value(), renamed);
			problem.declaredStyle().set(StyleProperties.DISPLAY, taken ? Display.BLOCK : Display.NONE);
			confirm.setDisabled(taken || input.value().isBlank());
		};
		input.events().addEventListener(InputEvent.class, event -> check.run());
		check.run();

		FlexPopup popup = FlexPopup.builder(anchor, content).open();
		Runnable apply = () -> {
			if (confirm.isDisabled()) return;
			popup.close();
			screen.run(() -> action.accept(input.value()));
		};
		Clicks.onPress(confirm, apply);
		Clicks.onPress(cancel, popup::close);
		input.events().addEventListener(KeyDownEvent.class, event -> {
			if (!event.isConfirmation()) return;
			event.preventDefault();
			apply.run();
		});
		screen.requestFocus(input);
		input.selectAll();
	}

	static void openDelete(ProfilesScreen screen, FlexElement anchor, Profile profile) {
		Div message = new Div();
		message.addTextLiteral(Component.translatable("flex_hud.profiles_screen.delete.confirmation", profile.name()).getString());
		message.declaredStyle()
			.set(StyleProperties.WHITE_SPACE, WhiteSpace.WRAP)
			.set(StyleProperties.MINECRAFT_COLOR, Colors.WHITE);

		FlexButton confirm = createButton("flex_hud.profiles_screen.delete");
		FlexButton cancel = createButton("gui.cancel");
		FlexPopup popup = FlexPopup.builder(anchor, createContent(message, ModulePanel.createButtonRow(List.of(confirm, cancel)))).open();
		Clicks.onPress(confirm, () -> {
			popup.close();
			screen.run(() -> Profiles.delete(profile));
		});
		Clicks.onPress(cancel, popup::close);
	}

	private static FlexButton createButton(@Translatable String key) {
		FlexButton button = new FlexButton();
		button.addText(key);
		return button;
	}

	private static Div createContent(FlexElement... parts) {
		Div content = new Div();
		content.declaredStyle()
			.set(StyleProperties.DISPLAY, Display.FLEX)
			.set(StyleProperties.FLEX_DIRECTION, FlexDirection.COLUMN)
			.set(StyleProperties.ROW_GAP, Length.px(PADDING))
			.set(StyleProperties.WIDTH, Length.px(WIDTH))
			.set(StyleProperties.PADDING, Sides.of(Length.px(PADDING)))
			.set(StyleProperties.BACKGROUND_COLOR, UnsavedChangesDialog.POPUP_COLOR)
			.set(StyleProperties.BORDER, Sides.of(Border.of(Length.px(1), LineStyle.SOLID, UnsavedChangesDialog.BORDER_COLOR)));
		content.addAll(parts);
		return content;
	}
}
