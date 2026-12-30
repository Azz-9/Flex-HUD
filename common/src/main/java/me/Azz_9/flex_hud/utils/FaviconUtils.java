package me.Azz_9.flex_hud.utils;

import static me.Azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.Azz_9.flex_hud.Constants.MOD_ID;

import com.mojang.blaze3d.platform.NativeImage;

import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;

import org.jspecify.annotations.Nullable;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import me.Azz_9.flex_hud.FlexHudLogger;

public class FaviconUtils {
	private static @Nullable Identifier currentServerFavicon = null;

	public static void registerServerIcon(byte @Nullable [] faviconBytes) {
		TextureResources texture = createTextureFromBytes(faviconBytes);
		if (texture == null) {
			currentServerFavicon = null;
			return;
		}

		currentServerFavicon = Identifier.fromNamespaceAndPath(MOD_ID, "server_icon");
		MINECRAFT.getTextureManager().registerProvider(currentServerFavicon, new ExternalTextureProvider(texture));
	}

	public static @Nullable TextureResources createTextureFromBytes(byte @Nullable [] favicon) {
		if (favicon == null) return null;

		try {
			InputStream stream = new ByteArrayInputStream(favicon);
			NativeImage image = NativeImage.read(stream);
			return TextureResources.from2dImage(() -> "server_icon", image);
		} catch (Exception e) {
			FlexHudLogger.warn("Failed to load server favicon: {}", e.getMessage());
			return null;
		}
	}

	public static @Nullable Identifier getCurrentServerFavicon() {
		return currentServerFavicon;
	}
}
