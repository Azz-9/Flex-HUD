package me.Azz_9.flex_hud.client.tickables;

import static me.Azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.Azz_9.flex_hud.Constants.MOD_ID;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.TraderLlama;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import me.Azz_9.flex_hud.client.gui.render.QuadBatch;
import me.Azz_9.flex_hud.client.modules.Modules;
import me.Azz_9.flex_hud.client.modules.hud.custom.Compass;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;

public class LivingEntitiesTickable implements Tickable {
	private static final List<EntityTexture> tamedEntitiesTextures = new ArrayList<>();
	private static final List<EntityTexture> mobEntitiesTextures = new ArrayList<>();
	private static final List<EntityTexture> petsEntitiesTextures = new ArrayList<>();
	private static final Int2ObjectMap<CachedMob> cachedMobs = new Int2ObjectOpenHashMap<>();
	private static final int REFRESH_INTERVAL_TICKS = 20;
	private static int tickCount;

	static {
		TickRegistry.register(new LivingEntitiesTickable());
	}

	@Override
	public boolean shouldTick() {
		Compass compass = Modules.getInstance().compass;
		return compass.showMobs.getValue() || compass.showTamedEntitiesPoint.getValue();
	}

	static ResourceLocation spriteResource(@NotNull ResourceLocation sprite) {
		return ResourceLocation.fromNamespaceAndPath(
				sprite.getNamespace(),
				"textures/gui/sprites/" + sprite.getPath() + ".png"
		);
	}

	static boolean spriteDoesNotExist(@NotNull ResourceLocation sprite) {
		TextureAtlas atlas = QuadBatch.guiAtlas();
		return atlas.getSprite(sprite) == atlas.getSprite(MissingTextureAtlasSprite.getLocation());
	}

	static ResourceLocation spriteFromEntityTexture(@NotNull ResourceLocation texture) {
		String path = texture.getPath();
		String entityTexturesPrefix = "textures/entity/";

		if (path.startsWith(entityTexturesPrefix)) {
			path = path.substring(entityTexturesPrefix.length());
		}
		if (path.endsWith(".png")) {
			path = path.substring(0, path.length() - ".png".length());
		}

		return ResourceLocation.fromNamespaceAndPath(
				MOD_ID,
				"hud/living_entities/" + texture.getNamespace() + "/" + path
		);
	}

	@Override
	public void tick(Minecraft minecraft) {
		LocalPlayer player = MINECRAFT.player;
		if (player == null || MINECRAFT.level == null) return;

		tickCount++;

		tamedEntitiesTextures.clear();
		mobEntitiesTextures.clear();
		petsEntitiesTextures.clear();

		Vec3 eyePosition = player.getEyePosition(0);

		for (Entity entity : MINECRAFT.level.entitiesForRendering()) {
			if (entity instanceof Mob mob) {
				if (!mob.shouldRender(eyePosition.x(), eyePosition.y(), eyePosition.z())) {
					continue;
				}

				// the player is riding it
				if (player.isPassenger() && mob.hasIndirectPassenger(player)) {
					continue;
				}

				CachedMob cached = resolve(mob, player);
				cached.lastSeenTick = tickCount;

				// if the texture is not found, skip this entity
				if (cached.texture == null) {
					continue;
				}

				mobEntitiesTextures.add(cached.texture);
				if (cached.tamed) tamedEntitiesTextures.add(cached.texture);
				if (cached.pet) petsEntitiesTextures.add(cached.texture);
			}
		}

		cachedMobs.values().removeIf(cached -> cached.lastSeenTick != tickCount);
	}

	/**
	 * Finding the head of a mob is expensive, so it is only done once in a while for each of them.
	 * The mobs are spread over the ticks to avoid resolving them all at the same time.
	 */
	private static CachedMob resolve(Mob mob, LocalPlayer player) {
		CachedMob cached = cachedMobs.get(mob.getId());

		if (cached != null && cached.mob == mob && Math.floorMod(tickCount + mob.getId(), REFRESH_INTERVAL_TICKS) != 0) {
			return cached;
		}

		if (cached == null || cached.mob != mob) {
			cached = new CachedMob(mob);
			cachedMobs.put(mob.getId(), cached);
		}

		ResourceLocation sprite = getMobHeadTexture(mob);
		if (sprite != null && spriteDoesNotExist(sprite)) {
			sprite = null;
		}

		if (sprite == null) {
			cached.texture = null;
		} else if (cached.texture == null || !cached.texture.texture().equals(sprite)) {
			cached.texture = new EntityTexture(sprite, mob);
		}

		cached.tamed = mob instanceof AbstractHorse horseEntity && horseEntity.isTamed() ||
				mob instanceof TamableAnimal tameable
						&& tameable.getOwner() != null
						&& tameable.getOwner().getUUID().equals(player.getUUID());

		cached.pet = cached.tamed && (mob instanceof Wolf || mob instanceof Cat || mob instanceof Parrot);

		return cached;
	}

	/**
	 * Forgets everything read from the resource packs.
	 */
	public static void clearCache() {
		cachedMobs.clear();
		tamedEntitiesTextures.clear();
		mobEntitiesTextures.clear();
		petsEntitiesTextures.clear();
	}

	@Nullable
	static ResourceLocation getMobHeadTexture(Mob mob) {
		ResourceLocation id = null;
		switch (mob) {
			case EnderDragon ignored ->
					id = ResourceLocation.fromNamespaceAndPath(MOD_ID, "hud/living_entities/minecraft/enderdragon/dragon");
			case SnowGolem snowGolemEntity -> {
				String path = "hud/living_entities/minecraft/snow_golem/snow_golem";
				if (!snowGolemEntity.hasPumpkin())
					path += "_pumpkinless";

				id = ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
			}
			case TraderLlama traderLlamaEntity -> {
				String path = "hud/living_entities/minecraft/llama/trader/llama_" + traderLlamaEntity.getVariant().getSerializedName();

				if (traderLlamaEntity.isBaby())
					path += "_baby";

				id = ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
			}
			default -> {
				EntityRenderer<? super LivingEntity, ?> renderer = MINECRAFT.getEntityRenderDispatcher().getRenderer(mob);

				if (renderer instanceof LivingEntityRenderer<?, ?, ?> livingRenderer) {

					try {
						@SuppressWarnings("unchecked")
						LivingEntityRenderer<LivingEntity, LivingEntityRenderState, ?> casted = (LivingEntityRenderer<LivingEntity, LivingEntityRenderState, ?>) livingRenderer;

						LivingEntityRenderState state = casted.createRenderState(mob, 0);

						ResourceLocation minecraft_id = casted.getTextureLocation(state);
						id = spriteFromEntityTexture(minecraft_id);

					} catch (Exception exception) {
						if (Boolean.getBoolean(LivingEntityHeadClientAudit.SYSTEM_PROPERTY)) {
							throw new IllegalStateException(
									"Could not resolve the head texture for " + mob.getType(),
									exception
							);
						}
					}
				}
			}
		}

		return id;
	}

	public static List<EntityTexture> getTamedEntities() {
		return tamedEntitiesTextures;
	}

	public static List<EntityTexture> getMobEntities() {
		return mobEntitiesTextures;
	}

	public static List<EntityTexture> getPetsEntities() {
		return petsEntitiesTextures;
	}

	public record EntityTexture(ResourceLocation texture, LivingEntity entity) {
	}

	private static final class CachedMob {
		private final Mob mob;
		private @Nullable EntityTexture texture;
		private boolean tamed;
		private boolean pet;
		private int lastSeenTick;

		private CachedMob(Mob mob) {
			this.mob = mob;
		}
	}
}
