package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import team.lodestar.enchmod.common.network.effects.GrowthParticleEffect;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.enchmod.registry.ModSoundEvents;

import java.awt.*;

public class BubbleTrailHandler {

    public static void tickBubbleTrail(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Projectile projectile)) return;
        if (!(projectile.level() instanceof ServerLevel level)) return;
        if (projectile instanceof AbstractArrow arrow && arrow.inGround) return;
        if (!projectile.hasData(ModAttachmentTypes.COMMON_PROJECTILE_DATA)) return;

        var data = projectile.getData(ModAttachmentTypes.COMMON_PROJECTILE_DATA);
        float bubbleInterval = data.bubbleTrailInterval.getValue();
        float bubbleDamage = data.bubbleTrailBubbleDamage.getValue();
        int bubbleDuration = Mth.floor(data.bubbleTrailBubbleDuration.getValue());
        int bubbleLimit = Mth.floor(data.bubbleTrailBubbleLimit.getValue());
        if (bubbleDamage <= 0 || bubbleDuration <= 0 || bubbleInterval <= 0 || bubbleLimit <= 0) return;

        int counter = data.bubbleTrailCounter;
        if (counter < bubbleLimit) {
            var lastPos = new Vec3(projectile.xOld, projectile.yOld, projectile.zOld);
            var currentPos = projectile.position();
            double movedDistance = currentPos.distanceTo(lastPos);
            data.bubbleTrailDistance += movedDistance;
            double threshold = (counter + 0.5f) * bubbleInterval;
            if (data.bubbleTrailDistance > threshold) {
                Vec3 position = currentPos.add(projectile.getDeltaMovement()).add(0, projectile.getBbHeight()/2f, 0);
                BubbleArrowsHandler.createBubble()
                        .setOwner(projectile.getOwner())
                        .figureOutInfinity(level, projectile.getWeaponItem())
                        .spawnBubble(level, position, Vec3.ZERO, bubbleDamage, bubbleDuration);
                data.increaseBubbleTrailCounter();
            }
        }
    }
}
