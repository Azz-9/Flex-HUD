package me.Azz_9.flex_hud.utils;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.SharedConstants;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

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
	private static final @NotNull String PROJECT_SLUG = "flexhud";
	private static final @NotNull String MOD_PAGE = "https://modrinth.com/mod/" + PROJECT_SLUG;

	// never closed: HttpClient#close() blocks until pending requests complete
	private static final @NotNull HttpClient CLIENT = HttpClient.newHttpClient();

	// null until a newer version has been found
	@SuppressWarnings("java:S3077")
	private static volatile @Nullable URI latestVersionPage = null;
	// not persisted: the update is offered again on the next launch if the mod is still outdated
	private static boolean updateDismissed = false;

	private UpdateChecker() {
	}

	public static boolean isUpdateAvailable() {
		return latestVersionPage != null;
	}

	public static boolean isUpdateDismissed() {
		return updateDismissed;
	}

	public static void dismissUpdate() {
		updateDismissed = true;
	}

	/**
	 * Page of the latest version on Modrinth, or null if no update is available.
	 */
	public static @Nullable URI getLatestVersionPage() {
		return latestVersionPage;
	}

	/**
	 * Runs the check in the background. Any failure (offline, API error...) is only logged.
	 */
	public static void checkForUpdate() {
		String currentVersion = Services.PLATFORM.getModVersion();
		String loader = Services.PLATFORM.getPlatformName().toLowerCase(Locale.ROOT);
		String gameVersion = SharedConstants.getCurrentVersion().getId();

		HttpRequest request = HttpRequest.newBuilder(URI.create(
						"https://api.modrinth.com/v2/project/" + PROJECT_SLUG + "/version"
								+ "?loaders=" + toQueryArray(loader)
								+ "&game_versions=" + toQueryArray(gameVersion)))
				.header("User-Agent", "Azz-9/Flex-HUD/" + currentVersion)
				.timeout(Duration.ofSeconds(10))
				.build();

		CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString())
				.thenAccept(response -> {
					if (response.statusCode() != 200) {
						FlexHudLogger.warn("Update check failed with HTTP status {}", response.statusCode());
						return;
					}
					String latestVersion = currentVersion;
					String latestVersionId = null;
					for (JsonElement element : JsonParser.parseString(response.body()).getAsJsonArray()) {
						JsonObject version = element.getAsJsonObject();
						String versionNumber = version.get("version_number").getAsString();
						if (isNewer(versionNumber, latestVersion)) {
							latestVersion = versionNumber;
							latestVersionId = version.get("id").getAsString();
						}
					}
					if (latestVersionId != null) {
						// the id is used because a version number can be shared between loaders
						latestVersionPage = URI.create(MOD_PAGE + "/version/" + latestVersionId);
						FlexHudLogger.info("A new version of Flex HUD is available: {}", latestVersion);
					}
				})
				.exceptionally(throwable -> {
					FlexHudLogger.info("Update check failed: {}", throwable.toString());
					return null;
				});
	}

	private static @NotNull String toQueryArray(@NotNull String value) {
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
