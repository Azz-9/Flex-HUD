package me.azz_9.flex_hud.module.hud.item;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ResourcePackTest {

	@ParameterizedTest
	@CsvSource({
			"vanilla, true, true",
			"file/Faithful 32x.zip, false, true",
			"programmer_art, false, true",
			// the resources of the mods: together on Fabric, one by one on NeoForge
			"fabric, true, false",
			"mod_resources, true, false",
			"mod/neoforge, false, false",
			"mod/flex_hud, false, false",
			// the packs that a mod offers, on both
			"a_mod:dark_gui, false, true",
			"mod/a_mod:resourcepacks/dark_gui, false, true"
	})
	void theResourcesOfTheModsAreNotAPackOfThePlayer(String id, boolean required, boolean chosen) {
		assertEquals(chosen, ResourcePack.isChosen(id, required));
	}
}
