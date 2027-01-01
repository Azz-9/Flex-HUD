package me.azz_9.flex_hud.module.hud.item;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.azz_9.flex_hud.Constants.MOD_ID;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.END;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.START;

import com.mojang.blaze3d.platform.NativeImage;

import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackMetadataResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.util.ARGB;

import org.jspecify.annotations.Nullable;

import java.io.InputStream;
import java.util.List;

import me.azz_9.flex_hud.FlexHudLogger;
import me.azz_9.flex_hud.client.modules.TickableModule;
import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.TextHudModule;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.image.TextureImg;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.Display;
import me.azz_9.flex_lib.client.style.property.FlexDirection;
import me.azz_9.flex_lib.client.style.property.JustifyContent;
import me.azz_9.flex_lib.config.ConfigEntry;

/** The resource pack above all the others: its icon, its name and its description. */
public final class ResourcePack extends TextHudModule implements TickableModule {

	// must not be the id used by PackSelectionScreen, which releases its icons when it is closed or reloaded
	private static final Identifier ICON_LOCATION = Identifier.fromNamespaceAndPath(MOD_ID, "resource_pack_icon");

	private static final int ICON_SIZE = 32;
	private static final int GAP = 2;
	private static final int MAX_TEXT_WIDTH = 124;
	private static final int MAX_DESCRIPTION_LINES = 2;
	private static final float DESCRIPTION_BRIGHTNESS = 0.8f;

	private final ConfigEntry<Boolean> showDescription = config().boolEntry("showDescription", true);

	private final TextureImg icon = new TextureImg(PackSelectionScreen.DEFAULT_ICON.location());
	private final StyledText title = new StyledText(MAX_TEXT_WIDTH, 1);
	private final StyledText description = new StyledText(MAX_TEXT_WIDTH, MAX_DESCRIPTION_LINES);
	private final Div texts = new Div();

	private @Nullable Pack shownPack;
	private @Nullable TextureResources iconTexture;

	public ResourcePack() {
		super("resource_pack", HudPlacement.at(0, 100, END, START));

		icon.declaredStyle()
				.set(StyleProperties.WIDTH, Length.px(ICON_SIZE))
				.set(StyleProperties.HEIGHT, Length.px(ICON_SIZE))
				.set(StyleProperties.FLEX_SHRINK, 0f);
		texts.declaredStyle()
				.set(StyleProperties.DISPLAY, Display.FLEX)
				.set(StyleProperties.FLEX_DIRECTION, FlexDirection.COLUMN)
				.set(StyleProperties.FLEX_SHRINK, 0f)
				.set(StyleProperties.ROW_GAP, Length.px(GAP));
		texts.addAll(title, description);
		box().content().declaredStyle()
				.set(StyleProperties.DISPLAY, Display.FLEX)
				.set(StyleProperties.COLUMN_GAP, Length.px(GAP));
		box().content().addAll(icon, texts);
	}

	@Override
	public void tick() {
		Pack topPack = null;
		for (Pack pack : MINECRAFT.getResourcePackRepository().getSelectedPacks()) {
			if (isChosen(pack.getId(), pack.isRequired())) topPack = pack;
		}
		if (topPack == shownPack) return;
		shownPack = topPack;
		if (topPack == null) return;

		icon.setTexture(loadIcon(topPack));
		title.setText(topPack.getTitle());
		description.setText(topPack.getDescription());
	}

	/** Whether the player can have put this pack there. The one of the game is shown when there is no other. */
	static boolean isChosen(String id, boolean required) {
		if (id.equals("vanilla")) return true;
		// "mod/<id>" holds the resources of NeoForge or of a mod, "mod/<id>:<path>" is a pack that a mod offers
		return !required && (!id.startsWith("mod/") || id.contains(":"));
	}

	private Identifier loadIcon(Pack pack) {
		releaseIcon();

		try (PackMetadataResources resources = pack.openMetadata()) {
			IoSupplier<InputStream> resource = resources.getRootResource("pack.png");
			if (resource != null) {
				try (InputStream stream = resource.get(); NativeImage image = NativeImage.read(stream)) {
					iconTexture = TextureResources.from2dImage(ICON_LOCATION::toString, image);
					MINECRAFT.getTextureManager().registerProvider(ICON_LOCATION, new ExternalTextureProvider(iconTexture));
					return ICON_LOCATION;
				}
			}
		} catch (Exception e) {
			FlexHudLogger.warn("Failed to load icon from pack {}", pack.getId(), e);
		}
		return PackSelectionScreen.DEFAULT_ICON.location();
	}

	private void releaseIcon() {
		if (iconTexture == null) return;
		MINECRAFT.getTextureManager().release(ICON_LOCATION);
		iconTexture.close();
		iconTexture = null;
	}

	@Override
	protected boolean isShown(HudContext context) {
		return super.isShown(context) && shownPack != null;
	}

	@Override
	protected void update(HudContext context) {
		boolean withDescription = showDescription.value();
		description.declaredStyle().set(StyleProperties.DISPLAY, withDescription ? Display.BLOCK : Display.NONE);
		texts.declaredStyle()
				.set(StyleProperties.JUSTIFY_CONTENT, withDescription ? JustifyContent.START : JustifyContent.CENTER)
				.set(StyleProperties.MARGIN_TOP, Length.px(withDescription ? GAP : 0));

		int color = textColor(context);
		title.setColor(color, hasShadow());
		description.setColor(ARGB.setBrightness(color, DESCRIPTION_BRIGHTNESS), hasShadow());
	}

	@Override
	public List<String> getKeywords() {
		List<String> keywords = super.getKeywords();
		keywords.add("texture pack");
		return keywords;
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		super.addOptions(options);
		options.add(BooleanOption.builder(showDescription).label(label("show_description")));
	}
}
