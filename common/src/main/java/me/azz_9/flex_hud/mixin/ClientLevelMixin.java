package me.azz_9.flex_hud.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.WritableLevelData;

import org.spongepowered.asm.mixin.Mixin;

import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.module.other.WeatherChanger;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin extends Level {

	protected ClientLevelMixin(WritableLevelData levelData, ResourceKey<Level> dimension, RegistryAccess registryAccess, Holder<DimensionType> dimensionTypeRegistration, boolean isClientSide, boolean isDebug, long biomeZoomSeed, int maxChainedNeighborUpdates) {
		super(levelData, dimension, registryAccess, dimensionTypeRegistration, isClientSide, isDebug, biomeZoomSeed, maxChainedNeighborUpdates);
	}

	@Override
	public float getRainLevel(float delta) {
		WeatherChanger weatherChanger = Modules.getInstance().weatherChanger;
		return weatherChanger.isActive() ? weatherChanger.rainLevel() : super.getRainLevel(delta);
	}

	@Override
	public float getThunderLevel(float delta) {
		WeatherChanger weatherChanger = Modules.getInstance().weatherChanger;
		return weatherChanger.isActive() ? weatherChanger.thunderLevel() : super.getThunderLevel(delta);
	}
}
