package me.Azz_9.flex_hud;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;

import net.minecraft.DetectedVersion;
import net.minecraft.server.packs.PackType;
import net.minecraft.util.InclusiveRange;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

/** {@code pack.mcmeta} has to follow the version of Minecraft, see {@code resource_pack_format_max} in gradle.properties. */
class PackMetadataTest {

	@Test
	void theResourcesAreForThisVersionOfMinecraft() throws IOException {
		JsonObject pack;
		try (Reader reader = new InputStreamReader(PackMetadataTest.class.getResourceAsStream("/pack.mcmeta"), StandardCharsets.UTF_8)) {
			pack = JsonParser.parseReader(reader).getAsJsonObject().getAsJsonObject("pack");
		}

		InclusiveRange<Integer> formats = InclusiveRange.INT.parse(JsonOps.INSTANCE, pack.get("supported_formats")).getOrThrow();

		assertEquals(Constants.MOD_NAME, pack.get("description").getAsString());
		int format = DetectedVersion.BUILT_IN.getPackVersion(PackType.CLIENT_RESOURCES);
		assertEquals(format, pack.get("pack_format").getAsInt());
		assertEquals(format, formats.maxInclusive());
	}
}
