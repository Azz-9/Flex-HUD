package me.azz_9.flex_hud.screen;

import static me.azz_9.flex_hud.Constants.MOD_ID;

import com.demonwav.mcdev.annotations.Translatable;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import org.jspecify.annotations.Nullable;

import java.io.IOException;

import me.azz_9.flex_hud.FlexHudLogger;
import me.azz_9.flex_hud.client.gui.Colors;
import me.azz_9.flex_hud.client.profiles.Profile;
import me.azz_9.flex_hud.client.profiles.Profiles;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.button.FlexButton;
import me.azz_9.flex_lib.client.config.gui.Clicks;
import me.azz_9.flex_lib.client.screen.FlexScreen;
import me.azz_9.flex_lib.client.style.Sides;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.Display;
import me.azz_9.flex_lib.client.style.property.FlexDirection;
import me.azz_9.flex_lib.client.style.property.Overflow;
import me.azz_9.flex_lib.client.style.property.TextAlign;
import me.azz_9.flex_lib.client.style.property.WhiteSpace;

/** The profiles, to use another one, and to make, rename and delete them. The game is visible behind, with the HUD of the active one. */
public final class ProfilesScreen extends FlexScreen {

	private static final ResourceLocation RENAME_SPRITE = sprite("edit");
	private static final ResourceLocation DUPLICATE_SPRITE = sprite("duplicate");
	private static final ResourceLocation DELETE_SPRITE = sprite("delete");
	private static final int GAP = 4;

	/** Something that changes the files of the profiles. */
	@FunctionalInterface
	interface Operation {
		void run() throws IOException;
	}

	private final Div list = new Div();
	private final Div error = new Div();

	public ProfilesScreen(@Nullable Screen parent) {
		super(Component.translatable("flex_hud.profiles_screen"), parent);
		list.declaredStyle()
			.set(StyleProperties.DISPLAY, Display.FLEX)
			.set(StyleProperties.FLEX_DIRECTION, FlexDirection.COLUMN)
			.set(StyleProperties.ROW_GAP, Length.px(GAP))
			.set(StyleProperties.PADDING, Sides.of(Length.px(ModulePanel.SPACING)))
			.set(StyleProperties.MIN_HEIGHT, Length.zero())
			.set(StyleProperties.OVERFLOW_Y, Overflow.AUTO);
		error.addText("flex_hud.profiles_screen.error");
		error.declaredStyle()
			.set(StyleProperties.DISPLAY, Display.NONE)
			.set(StyleProperties.FLEX_SHRINK, 0f)
			.set(StyleProperties.MAX_WIDTH, Length.px(ModulePanel.MIN_WIDTH))
			.set(StyleProperties.WHITE_SPACE, WhiteSpace.WRAP)
			.set(StyleProperties.TEXT_ALIGN, TextAlign.CENTER)
			.set(StyleProperties.MINECRAFT_COLOR, Colors.RED)
			.set(StyleProperties.PADDING, Sides.of(Length.zero(), Length.px(ModulePanel.SPACING), Length.px(ModulePanel.SPACING), Length.px(ModulePanel.SPACING)));
	}

	private static ResourceLocation sprite(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, "icon/" + path);
	}

	@Override
	protected void onInit() {
		FlexButton create = new FlexButton();
		create.addText("flex_hud.profiles_screen.create");
		// once the button is released: it takes the keyboard when it is pressed, and the popup would not have it
		Clicks.onClick(create, () -> ProfilePopups.openName(this, create, "flex_hud.profiles_screen.create", "", null, Profiles::create));

		FlexButton done = new FlexButton();
		done.addText("gui.done");
		Clicks.onPress(done, this::onClose);

		ModulePanel panel = new ModulePanel();
		panel.addHeader(title);
		panel.addAll(list, error);
		panel.addFooter(create, done);
		panel.addTo(root());
		showProfiles();
	}

	private void showProfiles() {
		list.removeAll();
		for (Profile profile : Profiles.all()) list.add(createRow(profile));
	}

	private Div createRow(Profile profile) {
		boolean active = profile == Profiles.active();

		FlexButton name = new FlexButton();
		name.addTextLiteral(profile.name());
		name.setTooltip(active ? "flex_hud.profiles_screen.active" : "flex_hud.profiles_screen.activate");
		name.declaredStyle()
			.set(StyleProperties.FLEX_GROW, 1f)
			.set(StyleProperties.WIDTH, Length.zero());
		if (active) name.declaredStyle().set(StyleProperties.MINECRAFT_COLOR, Colors.GREEN);
		Clicks.onPress(name, () -> run(() -> Profiles.activate(profile)));

		IconButton rename = createButton(RENAME_SPRITE, "flex_hud.profiles_screen.rename");
		Clicks.onClick(rename, () -> ProfilePopups.openName(
			this, rename, "flex_hud.profiles_screen.rename", profile.name(), profile, newName -> Profiles.rename(profile, newName)
		));

		IconButton duplicate = createButton(DUPLICATE_SPRITE, "flex_hud.profiles_screen.duplicate");
		Clicks.onClick(duplicate, () -> ProfilePopups.openName(
			this, duplicate, "flex_hud.profiles_screen.duplicate",
			Component.translatable("flex_hud.profiles_screen.name.copy", profile.name()).getString(), null,
			newName -> Profiles.duplicate(profile, newName)
		));

		IconButton delete = createButton(DELETE_SPRITE, "flex_hud.profiles_screen.delete");
		delete.setDisabled(Profiles.all().size() == 1);
		Clicks.onClick(delete, () -> ProfilePopups.openDelete(this, delete, profile));

		Div row = new Div();
		row.declaredStyle()
			.set(StyleProperties.DISPLAY, Display.FLEX)
			.set(StyleProperties.FLEX_SHRINK, 0f)
			.set(StyleProperties.COLUMN_GAP, Length.px(GAP));
		row.addAll(name, rename, duplicate, delete);
		return row;
	}

	private static IconButton createButton(ResourceLocation sprite, @Translatable String tooltipKey) {
		IconButton button = new IconButton(sprite);
		button.setTooltip(tooltipKey);
		return button;
	}

	/** Shows what has changed, or that it failed. */
	void run(Operation operation) {
		boolean failed = false;
		try {
			operation.run();
		} catch (IOException e) {
			FlexHudLogger.error("Failed to change the profiles: {}", e.toString());
			failed = true;
		}
		error.declaredStyle().set(StyleProperties.DISPLAY, failed ? Display.BLOCK : Display.NONE);
		showProfiles();
	}

	/** Neither blur nor darkening over the game. */
	@Override
	public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
		if (minecraft.level == null) super.renderBackground(graphics, mouseX, mouseY, delta);
	}
}
