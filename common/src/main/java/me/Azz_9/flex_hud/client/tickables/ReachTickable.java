package me.Azz_9.flex_hud.client.tickables;

import static me.Azz_9.flex_hud.CommonClass.MINECRAFT;

import com.mojang.datafixers.util.Either;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.PiercingWeapon;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Collection;

public class ReachTickable implements Tickable {
	private static double reach = 0.0;
	private static long lastHitTime = -1;

	static {
		TickRegistry.register(new ReachTickable());
	}

	public static void calculateReach(Player playerAttacking, Entity entityAttacked) {
		if (entityAttacked instanceof LivingEntity &&
				MINECRAFT.hitResult != null && MINECRAFT.hitResult.getType() == HitResult.Type.ENTITY &&
				MINECRAFT.getCameraEntity() != null) {

			Vec3 lerpedPos = MINECRAFT.getCameraEntity().getPosition(1);
			float eyeHeight = MINECRAFT.getCameraEntity().getEyeHeight(playerAttacking.getPose());
			Vec3 cameraPos = new Vec3(lerpedPos.x(), lerpedPos.y() + eyeHeight, lerpedPos.z());

			reach = MINECRAFT.hitResult.getLocation().distanceTo(cameraPos);

			lastHitTime = System.currentTimeMillis();
		}
	}

	/**
	 * Spear attacks (jab and charge) are resolved server-side: the client never calls
	 * MultiPlayerGameMode#attack nor knows the target, so we replay the server's hit scan locally
	 * (same method as PiercingWeapon#attack / KineticWeapon#damageEntities) and keep the closest living entity.
	 */
	public static void calculateSpearReach(Player player, ItemStack weapon) {
		EntityHitResult closest = null;
		double closestDistance = Double.MAX_VALUE;
		Vec3 eyePos = player.getEyePosition();

		Either<BlockHitResult, Collection<EntityHitResult>> result = ProjectileUtil.getHitEntitiesAlong(
				player,
				player.getAttackRangeWith(weapon),
				e -> PiercingWeapon.canHitEntity(player, e),
				ClipContext.Block.COLLIDER
		);
		if (result.right().isEmpty()) {
			return;
		}

		for (EntityHitResult hit : result.right().get()) {
			if (!(hit.getEntity() instanceof LivingEntity)) {
				continue;
			}
			double distance = eyePos.distanceToSqr(hit.getLocation());
			if (distance < closestDistance) {
				closestDistance = distance;
				closest = hit;
			}
		}

		if (closest != null) {
			reach = Math.sqrt(closestDistance);
			lastHitTime = System.currentTimeMillis();
		}
	}

	@Override
	public void tick(Minecraft minecraft) {
		if (lastHitTime == -1 || System.currentTimeMillis() - lastHitTime > 5000) {
			reach = 0.0; // reset the reach 5s after the last hit
		}
	}

	public static double getReach() {
		return reach;
	}
}
