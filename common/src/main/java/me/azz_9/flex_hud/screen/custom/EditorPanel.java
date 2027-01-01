package me.azz_9.flex_hud.screen.custom;

import net.minecraft.network.chat.Component;

import org.jspecify.annotations.Nullable;

import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexElement;
import me.azz_9.flex_lib.client.component.FlexNode;
import me.azz_9.flex_lib.client.event.keyboard.KeyDownEvent;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.JustifyContent;
import me.azz_9.flex_lib.client.style.property.WhiteSpace;

/** A popup that changes a part of the content, once the player is done with it. */
abstract class EditorPanel extends Div {

	private final Div buttons;
	private @Nullable Div error;

	/** @param onDelete null when the part is not in the content yet */
	EditorPanel(Component title, @Nullable Runnable onDelete, Runnable onCancel) {
		EditorTheme.applyPanel(this);

		buttons = EditorTheme.row();
		buttons.declaredStyle().set(StyleProperties.JUSTIFY_CONTENT, JustifyContent.END);
		if (onDelete != null)
			buttons.add(new EditorButton("flex_hud.create_module_screen.editor.delete_modifier", onDelete));
		buttons.addAll(
			new EditorButton("flex_hud.create_module_screen.editor.apply", this::confirm),
			new EditorButton("flex_hud.global.config.cancel", onCancel)
		);
		addAll(EditorTheme.label(title), buttons);

		events().addEventListener(KeyDownEvent.class, event -> {
			// with the Tab key, the player went to a button to press it
			if (!event.isConfirmation() || event.target() instanceof EditorButton button && button.isFocusVisible())
				return;
			event.preventDefault();
			confirm();
		});
	}

	/** Above the buttons. */
	final void addContent(FlexNode... parts) {
		for (FlexNode part : parts) add(children().indexOf(buttons), part);
	}

	/** What gets the keyboard when the popup opens. */
	abstract FlexElement firstField();

	/** Changes the content, or returns the translation key of what prevents it. */
	abstract @Nullable String apply();

	private void confirm() {
		String problem = apply();
		if (error != null) remove(error);
		error = null;
		if (problem == null) return;

		error = EditorTheme.label(Component.translatable(problem));
		error.declaredStyle()
			.set(StyleProperties.COLOR, EditorTheme.ERROR_COLOR)
			.set(StyleProperties.WHITE_SPACE, WhiteSpace.WRAP)
			// it does not make the popup wider
			.set(StyleProperties.WIDTH, Length.px(contentBox().width()));
		addContent(error);
	}
}
