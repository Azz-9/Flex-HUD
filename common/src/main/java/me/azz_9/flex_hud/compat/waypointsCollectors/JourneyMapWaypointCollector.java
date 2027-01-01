package me.azz_9.flex_hud.compat.waypointsCollectors;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;

import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.List;

import journeymap.api.v2.client.IClientAPI;
import journeymap.api.v2.common.waypoint.Waypoint;
import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.client.tickables.Tickable;
import me.azz_9.flex_hud.module.hud.strip.Compass;
import me.azz_9.flex_lib.platform.FlexMods;

public class JourneyMapWaypointCollector extends Collector<Compass.JourneyMapWaypoint> implements Tickable {

	private final List<Compass.JourneyMapWaypoint> waypoints = new ArrayList<>();

	@Override
	public void init() {
		try {
			available = JourneyMapIntegration.getAPI() != null;
		} catch (Throwable t) {
			available = false;
		}
	}

	@Override
	public void initCompassList() {
		Modules.getInstance().compass.setJourneyMapWaypoints(getWaypoints());
	}

	@Override
	public void updateWaypoints() {
		if (!available) return;

		waypoints.clear();

		if (MINECRAFT.level == null) return;

		try {
			IClientAPI api = JourneyMapIntegration.getAPI();
			if (api == null) return;

			String dimension = MINECRAFT.level.dimension().identifier().toString();
			List<? extends Waypoint> all = api.getAllWaypoints();
			for (Waypoint wp : all) {
				if (!wp.isEnabled() || !wp.getDimensions().contains(dimension)) continue;

				BlockPos pos = wp.getBlockPos();
				waypoints.add(new Compass.JourneyMapWaypoint(
						pos.getX() + 0.5,
						pos.getZ() + 0.5,
						wp.getColor(),
						wp.getIconIdentifier(),
						wp.getIconTextureWidth(),
						wp.getIconTextureHeight()
				));
			}
		} catch (Throwable ignored) {
		}
	}

	@Override
	public void onJoinWorld() {
		super.onJoinWorld();
		init();
	}

	@Override
	public void onLeaveWorld() {
		super.onLeaveWorld();
		available = false;
	}

	public List<Compass.JourneyMapWaypoint> getWaypoints() {
		return waypoints;
	}

	@Override
	public boolean shouldTick() {
		return FlexMods.isJourneyMapLoaded() &&
				Modules.getInstance().compass.needsJourneyMapWaypoints();
	}
}
