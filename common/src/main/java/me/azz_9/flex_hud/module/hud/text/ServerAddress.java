package me.azz_9.flex_hud.module.hud.text;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.azz_9.flex_hud.Constants.MOD_ID;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.START;

import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.resources.Identifier;

import org.jspecify.annotations.Nullable;

import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.TextHudModule;
import me.azz_9.flex_hud.utils.FaviconUtils;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexText;
import me.azz_9.flex_lib.client.component.image.TextureImg;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.Display;
import me.azz_9.flex_lib.config.ConfigEntry;

/** The address of the server, after its icon. */
public final class ServerAddress extends TextHudModule {

	private static final int ICON_SIZE = 14;
	private static final int ICON_GAP = 2;

	private static final Identifier PREVIEW_ICON = Identifier.fromNamespaceAndPath(MOD_ID, "textures/gui/sprites/hud/hypixel_logo.png");
	private static final Identifier UNKNOWN_ICON = Identifier.withDefaultNamespace("textures/misc/unknown_server.png");

	private final ConfigEntry<Boolean> hideWhenOffline = config().boolEntry("hideWhenOffline", true);
	private final ConfigEntry<Boolean> showServerIcon = config().boolEntry("showServerIcon", true);

	private final TextureImg icon = new TextureImg(UNKNOWN_ICON);
	private final Div address = new Div();
	private final FlexText addressText = address.addTextLiteral("");
	private String shownAddress = "";

	public ServerAddress() {
		super("server_address", HudPlacement.at(200, 2, START, START));

		icon.declaredStyle()
				.set(StyleProperties.WIDTH, Length.px(ICON_SIZE))
				.set(StyleProperties.HEIGHT, Length.px(ICON_SIZE))
				.set(StyleProperties.MARGIN_RIGHT, Length.px(ICON_GAP));
		box().content().declaredStyle().set(StyleProperties.DISPLAY, Display.FLEX);
		box().content().addAll(icon, address);
	}

	@Override
	protected boolean isShown(HudContext context) {
		return super.isShown(context) && (context.preview() || MINECRAFT.getCurrentServer() != null || !hideWhenOffline.value());
	}

	@Override
	protected void updateContent(HudContext context) {
		ServerData server = MINECRAFT.getCurrentServer();
		if (context.preview()) {
			show("play.hypixel.net", PREVIEW_ICON);
		} else if (server != null) {
			Identifier favicon = FaviconUtils.getCurrentServerFavicon();
			show(server.ip, favicon == null ? UNKNOWN_ICON : favicon);
		} else {
			show(translate("flex_hud.server_address.hud.offline"), null);
		}
	}

	/** @param texture null when there is no server that could have an icon */
	void show(String newAddress, @Nullable Identifier texture) {
		boolean withIcon = false;
		if (texture != null && showServerIcon.value()) {
			icon.setTexture(texture);
			withIcon = true;
		}
		icon.declaredStyle().set(StyleProperties.DISPLAY, withIcon ? Display.BLOCK : Display.NONE);
		address.declaredStyle().set(StyleProperties.MARGIN_TOP, Length.px(withIcon ? (ICON_SIZE - MINECRAFT.font.lineHeight) / 2 : 0));

		if (newAddress.equals(shownAddress)) return;
		shownAddress = newAddress;
		addressText.setTextLiteral(newAddress);
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		super.addOptions(options);
		options.add(BooleanOption.builder(hideWhenOffline).label(label("hide_when_offline")));
		options.add(BooleanOption.builder(showServerIcon).label(label("show_server_icon")));
	}
}
