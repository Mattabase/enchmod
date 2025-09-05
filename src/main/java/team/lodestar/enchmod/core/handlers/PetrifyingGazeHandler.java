package team.lodestar.enchmod.core.handlers;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.joml.Vector2f;
import org.joml.Vector3f;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.registry.ModAttributeTypes;
import team.lodestar.enchmod.registry.ModMobEffectTypes;

import javax.annotation.Nullable;
import java.util.*;

public class PetrifyingGazeHandler {
    public static void handleGaze(EntityTickEvent event) {
        Entity entity = event.getEntity();
        if (entity instanceof LivingEntity lv) {
            double gaze = lv.getAttributeValue(ModAttributeTypes.PETRIFYING_GAZE);
            if (gaze > 0) {
                //EnchMod.LOGGER.info("Petrifying Gaze active for entity: {}", entity.getName().getString());
//                HitResult hitResult = rayCastForEntity(lv, 10);
//                if (hitResult instanceof EntityHitResult entityHit) {
//                    Entity target = entityHit.getEntity();
//                    if (target instanceof LivingEntity livingTarget && livingTarget != lv) {
//                        EnchMod.LOGGER.info("Petrifying gaze hit entity: {}", target.getName().getString());
//                        livingTarget.addEffect(new MobEffectInstance(MobEffects.GLOWING, 10, 1));
//                    }
//                }

                HitResult hitResult = raycastForEntity(lv.level(), lv, 10, true);
                if (hitResult instanceof EntityHitResult entityHit) {
                    Entity target = entityHit.getEntity();
                    if (target instanceof LivingEntity livingTarget && livingTarget != lv) {
                        EnchMod.LOGGER.info("Petrifying gaze hit entity: {}", target.getName().getString());
                        livingTarget.addEffect(new MobEffectInstance(MobEffects.GLOWING, 10, 1));
                        livingTarget.addEffect(new MobEffectInstance(ModMobEffectTypes.PETRIFYING_GAZE, 10, 1));
                        // Optionally, you can apply more effects or logic here
                    }
                }
            }
        }
    }

    private static HitResult rayCastForEntity(LivingEntity user, double distance) {
        Vec3 startPos = user.getEyePosition();
        Vec3 endPos = user.getViewVector(1.0F).normalize().scale(distance).add(startPos);
        ClipContext context = new ClipContext(
                startPos,
                endPos,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                user
        );
        BlockHitResult result = user.level().clip(context);
        AABB aabb = user.getBoundingBox().expandTowards(endPos.subtract(startPos));

        Comparator<HitResult> comparator = Comparator.comparingDouble(hit -> hit.getLocation().distanceToSqr(startPos));
        AbstractQueue<HitResult> hits = new PriorityQueue<>(comparator);
        List<Entity> entities = user.level().getEntities(user, aabb, e -> e.isAlive() && e.isPickable());

        float infl = 0.0f;
        for (Entity entity : entities) {
            Vec3 pos = entity.getBoundingBox().inflate(infl).clip(startPos, endPos).orElse(null);
            if (pos != null) {
                hits.add(new EntityHitResult(entity, pos));
            }
        }

        if (!hits.isEmpty()) {
            HitResult hit = hits.poll();
            if (hit instanceof EntityHitResult entityHit) {
                return entityHit;
            }
        }

        if (result.getType() != HitResult.Type.MISS) {
            return result;
        }
        return BlockHitResult.miss(endPos, Direction.UP, BlockPos.containing(endPos));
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
            HitResult hit = checkEntityIntersecting(target, start, end, 0.5f);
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

    public static HitResult checkEntityIntersecting(Entity entity, Vec3 start, Vec3 end, float bbInflation) {
        Vec3 eyePos = entity.getEyePosition();
        AABB eyeBB = AABB.ofSize(eyePos, 0.5, 0.5, 0.5);
        Vec3 hitPos = null;
        if (entity.isMultipartEntity()) {
            for (PartEntity p : entity.getParts()) {
                var hit = p.getBoundingBox().inflate(bbInflation).clip(start, end).orElse(null);
                if (hit != null) {
                    hitPos = hit;
                    break;
                }
            }
        } else {
            hitPos = entity.getBoundingBox().inflate(bbInflation).clip(start, end).orElse(null);
        }
        hitPos = eyeBB.inflate(bbInflation).clip(start, end).orElse(null);
        if (hitPos != null)
            return new EntityHitResult(entity, hitPos);
        else
            return BlockHitResult.miss(end, Direction.UP, BlockPos.containing(end));

    }



}
