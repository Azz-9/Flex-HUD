package me.Azz_9.flex_hud.utils;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import net.minecraft.SharedConstants;

import org.jetbrains.annotations.NotNull;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Arrays;
import java.util.Locale;

import me.Azz_9.flex_hud.FlexHudLogger;
import me.Azz_9.flex_hud.platform.Services;

/**
 * Asks Modrinth whether a newer version of the mod exists for the current loader and Minecraft version.
 */
public final class UpdateChecker {
	private static final String PROJECT_ID = "sJd4aIJv";
	public static final URI MOD_PAGE = URI.create("https://modrinth.com/mod/" + PROJECT_ID + "/versions");

	// never closed: HttpClient#close() blocks until pending requests complete
	private static final HttpClient CLIENT = HttpClient.newHttpClient();

	private static volatile boolean updateAvailable = false;

	private UpdateChecker() {
	}

	public static boolean isUpdateAvailable() {
		return updateAvailable;
	}

	/**
	 * Runs the check in the background. Any failure (offline, API error...) is only logged.
	 */
	public static void checkForUpdate() {
		String currentVersion = Services.PLATFORM.getModVersion();
		String loader = Services.PLATFORM.getPlatformName().toLowerCase(Locale.ROOT);
		String gameVersion = SharedConstants.getCurrentVersion().getId();

		HttpRequest request = HttpRequest.newBuilder(URI.create(
						"https://api.modrinth.com/v2/project/" + PROJECT_ID + "/version"
								+ "?loaders=" + toQueryArray(loader)
								+ "&game_versions=" + toQueryArray(gameVersion)))
				.header("User-Agent", "Azz-9/Flex-HUD/" + currentVersion)
				.timeout(Duration.ofSeconds(10))
				.build();

		CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString())
				.thenAccept(response -> {
					if (response.statusCode() != 200) {
						FlexHudLogger.info("Update check failed with HTTP status {}", response.statusCode());
						return;
					}
					for (JsonElement version : JsonParser.parseString(response.body()).getAsJsonArray()) {
						String versionNumber = version.getAsJsonObject().get("version_number").getAsString();
						if (isNewer(versionNumber, currentVersion)) {
							updateAvailable = true;
							FlexHudLogger.info("A new version of Flex HUD is available: {}", versionNumber);
							return;
						}
					}
				})
				.exceptionally(throwable -> {
					FlexHudLogger.info("Update check failed: {}", throwable.toString());
					return null;
				});
	}

	private static String toQueryArray(@NotNull String value) {
		return URLEncoder.encode("[\"" + value + "\"]", StandardCharsets.UTF_8);
	}

	/**
	 * Compares the mod version part of strings like "1.2.2-26.3" (the part after the dash is the Minecraft version).
	 */
	private static boolean isNewer(@NotNull String candidate, @NotNull String current) {
		try {
			return Arrays.compare(parse(candidate), parse(current)) > 0;
		} catch (NumberFormatException e) {
			return false;
		}
	}

	private static int[] parse(@NotNull String version) {
		return Arrays.stream(version.split("-", 2)[0].split("\\."))
				.mapToInt(Integer::parseInt)
				.toArray();
	}
}
