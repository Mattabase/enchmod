package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public class BubbleTrailHandler {

    public static void tickBubbleTrail(ServerLevel level, Projectile projectile) {
        if (projectile instanceof AbstractArrow arrow && arrow.inGround) return;
        if (!projectile.hasData(ModAttachmentTypes.COMMON_PROJECTILE_DATA)) return;

        var data = projectile.getData(ModAttachmentTypes.COMMON_PROJECTILE_DATA);
        var bubbleData = data.bubbleTrailData;
        if (bubbleData == null) {
            return;
        }
        if (bubbleData.spawnedBubbles < bubbleData.limit) {
            var lastPos = new Vec3(projectile.xOld, projectile.yOld, projectile.zOld);
            var currentPos = projectile.position();
            double movedDistance = currentPos.distanceTo(lastPos);
            bubbleData.coveredDistance += movedDistance;
            double threshold = (bubbleData.spawnedBubbles + 0.25f) * bubbleData.interval;
            if (bubbleData.coveredDistance > threshold) {
                var velocity = projectile.getDeltaMovement();
                var position = currentPos.add(velocity);
                BubbleArrowsHandler.createBubble()
                        .figureOutInfinity(level, projectile.getWeaponItem())
                        .setOwner(projectile.getOwner())
                        .setAspectBearer(projectile)
                        .noUpwardsVelocity()
                        .setDelay(2)
                        .spawnBubble(level, position, velocity.scale(-0.1f), bubbleData.damage, bubbleData.lifetime);
                bubbleData.spawnedBubbles++;
            }
        }
    }
}
