package me.Azz_9.flex_hud.compat.waypointsCollectors;

import org.jspecify.annotations.Nullable;

import journeymap.api.v2.client.IClientAPI;
import journeymap.api.v2.client.IClientPlugin;
import journeymap.api.v2.common.JourneyMapPlugin;
import me.Azz_9.flex_hud.Constants;

@JourneyMapPlugin(apiVersion = "2.0.0")
public class JourneyMapIntegration implements IClientPlugin {

	private static @Nullable IClientAPI api;

	@Override
	public String getModId() {
		return Constants.MOD_ID;
	}

	@Override
	public void initialize(IClientAPI clientAPI) {
		api = clientAPI;
	}

	public static @Nullable IClientAPI getAPI() {
		return api;
	}
}
