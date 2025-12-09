package team.lodestar.enchmod.core.handlers;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import team.lodestar.enchmod.common.network.effects.PetrifyingGazeParticleEffect;
import team.lodestar.enchmod.registry.ModAttributeTypes;
import team.lodestar.enchmod.registry.ModMobEffectTypes;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.lodestone.systems.easing.Easing;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;

import java.awt.*;
import java.util.*;
import java.util.List;

public class PetrifyingGazeHandler {

    public static void handleGaze(EntityTickEvent event) {
        var entity = event.getEntity();
        if (entity.level() instanceof ServerLevel level) {
            if (entity instanceof LivingEntity theLooker) {
                double gaze = theLooker.getAttributeValue(ModAttributeTypes.PETRIFICATION_SLOWDOWN);
                if (gaze > 0.1f) {
                    float distance = 10;
                    if (theLooker.getUseItem().is(Items.SPYGLASS))
                        distance *= 10;
                    var hitResult = raycastForEntity(level, theLooker, distance, true);
                    if (hitResult instanceof EntityHitResult entityHit) {
                        if (entityHit.getEntity() instanceof LivingEntity target && target != theLooker) {
                            int amplifier = Mth.floor(gaze * 4 - 1);
                            int duration = Mth.floor(gaze * 20);
                            boolean hasEffect = target.hasEffect(ModMobEffectTypes.PETRIFYING_GAZE);
                            if (!hasEffect || level.getGameTime() % 24L == 0) {
                                spawnParticle(level, theLooker, target, gaze, hasEffect);
                            }
                            target.addEffect(new MobEffectInstance(ModMobEffectTypes.PETRIFYING_GAZE, duration, amplifier));
                        }
                    }
                }
            }
        }
    }

    public static void spawnParticle(ServerLevel level, LivingEntity theLooker, LivingEntity target, double gaze, boolean hasEffect) {
        int lifetime = Mth.floor(8 * gaze);
        float alpha = hasEffect ? 0.7f : 0.85f;
        float scale = hasEffect ? 0.5f : 1.0f;
        Vec3 direction = theLooker.getEyePosition().subtract(target.getEyePosition()).normalize();
        var offset = direction.scale(0.5f);
        var velocity = direction.scale(-0.025f);
        ModParticleEffectTypes.PETRIFYING_PULSE.createEffect(target)
                .at(target.getEyePosition().add(offset))
                .color(ColorParticleData.create(new Color(18, 22, 44), new Color(1, 4, 8)).setEasing(Easing.SINE_OUT))
                .customData(new PetrifyingGazeParticleEffect.PulseParticleEffectData(velocity, alpha, scale, lifetime))
                .spawn(level);
    }


    public static HitResult raycastForEntity(Level level, Entity originEntity, float distance, boolean checkForBlocks) {
        Vec3 start = originEntity.getEyePosition();
        Vec3 end = originEntity.getLookAngle().normalize().scale(distance).add(start);

        return entityRaycast(level, originEntity, start, end, checkForBlocks);
    }

    public static HitResult entityRaycast(Level level, Entity originEntity, Vec3 start, Vec3 end, boolean checkForBlocks) {
        BlockHitResult blockHitResult = null;
        if (checkForBlocks) {
            blockHitResult = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, originEntity));
            end = blockHitResult.getLocation();
        }
        AABB range = originEntity.getBoundingBox().expandTowards(end.subtract(start));

        AbstractQueue<HitResult> hits = new PriorityQueue<>(Comparator.comparingDouble(o -> o.getLocation().distanceToSqr(start)));
        List<? extends Entity> entities = level.getEntities(originEntity, range, e -> e.isPickable() && e.isAlive());
        for (Entity target : entities) {
            HitResult hit = checkEntityEyeIntersecting(target, start, end);
            if (hit.getType() != HitResult.Type.MISS) {
                hits.add(hit);
            }
        }

        if (!hits.isEmpty()) {
            return hits.poll();
        } else if (checkForBlocks) {
            return blockHitResult;
        }
        return BlockHitResult.miss(end, Direction.UP, BlockPos.containing(end));
    }

    public static HitResult checkEntityEyeIntersecting(Entity entity, Vec3 start, Vec3 end) {
        Vec3 eyePos = entity.getEyePosition();
        AABB eyeBB = AABB.ofSize(eyePos, 1.5, 1.5, 1.5);
        Vec3 hitPos = eyeBB.clip(start, end).orElse(null);
        if (hitPos != null)
            return new EntityHitResult(entity, hitPos);
        else
            return BlockHitResult.miss(end, Direction.UP, BlockPos.containing(end));

    }
}