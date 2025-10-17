package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import team.lodestar.enchmod.common.data.attachment.ArrowProjectileData;
import team.lodestar.enchmod.common.entity.InfinityArrow;
import team.lodestar.enchmod.common.entity.RippedSoul;
import team.lodestar.enchmod.common.entity.SoftAndWetBubble;
import team.lodestar.enchmod.common.network.effects.GrowthParticleEffect;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.lodestone.helpers.RandomHelper;

import java.awt.*;

public class BubbleArrowsHandler {

    public static void tickBubbleArrows(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof AbstractArrow arrow)) return;
        if (!(arrow.level() instanceof ServerLevel level)) return;
        if (!arrow.inGround) return;
        if (!arrow.hasData(ModAttachmentTypes.PROJECTILE_DATA)) return;

        trySpawnBubble(level, arrow, false);
    }

    public static void trySpawnBubble(ServerLevel level, AbstractArrow arrow, boolean forceSpawn) {
        var data = arrow.getData(ModAttachmentTypes.PROJECTILE_DATA);
        float bubbleDamage = data.bubbleDamage.getValue();
        float bubbleCount = data.bubbleCount.getValue();
        float bubbleLifetime = data.bubbleLifetime.getValue();
        if (bubbleDamage <= 0 || bubbleCount <= 0 || bubbleLifetime <= 0) return;

        int counter = data.bubbleCounter;
        if (counter < bubbleCount) {
            if (forceSpawn || data.bubbleTimer++ >= 8) {
                data.bubbleTimer = 0;
                data.incrementBubbleCounter();
                spawnBubble(level, arrow, bubbleDamage, bubbleLifetime);
            }
        }
    }

    public static void spawnBubble(ServerLevel level, AbstractArrow arrow, float bubbleDamage, float bubbleLifetime) {
        var direction = arrow.getLookAngle();
        var bubblePosition = arrow.position().add(0, 0.25f, 0).subtract(direction.scale(0.75f));
        var bubbleVelocity = direction.scale(-0.2f);
        float speed = RandomHelper.randomBetween(level.getRandom(), 1f, 2f);
        var spawnDelay = RandomHelper.randomBetween(level.getRandom(), 4, 16);
        int lifetime = Mth.floor(20 * bubbleLifetime * RandomHelper.randomBetween(level.getRandom(), 0.8f, 1.2f));
        boolean isInfinity = arrow instanceof InfinityArrow;
        var bubble = new SoftAndWetBubble(level, bubblePosition, bubbleVelocity, arrow.getOwner(), speed, bubbleDamage, lifetime, spawnDelay, isInfinity, false);
        bubble.setDeltaMovement(
                RandomHelper.randomBetween(level.random, -0.1f, 0.1f),
                RandomHelper.randomBetween(level.random, 0.2f, 0.4f),
                RandomHelper.randomBetween(level.random, -0.1f, 0.1f)
        );
        level.addFreshEntity(bubble);
        bubble.hurtMarked = true;
    }
}