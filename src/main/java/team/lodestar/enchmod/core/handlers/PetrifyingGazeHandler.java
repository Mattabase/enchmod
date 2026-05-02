package team.lodestar.enchmod.core.handlers;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import team.lodestar.enchmod.client.sounds.PetrifyingSoundInstance;
import team.lodestar.enchmod.common.data.attachment.PetrifyingGazeData;
import team.lodestar.enchmod.common.network.effects.PetrifyingGazeParticleEffect;
import team.lodestar.enchmod.registry.*;
import team.lodestar.lodestone.helpers.EntityHelper;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;

import java.awt.*;
import java.util.*;
import java.util.List;

public class PetrifyingGazeHandler {

    public static void spawnParticle(ServerLevel level, LivingEntity theLooker, LivingEntity target) {
        ModParticleEffectTypes.PETRIFYING_PULSE.createEffect(target)
                .at(target.getHitbox().getBottomCenter().add(0, target.getHitbox().getYsize() + 0.5f, 0))
                .color(ColorParticleData.create(Color.WHITE))
                .customData(new PetrifyingGazeParticleEffect.PetrifyingGazeParticleEffectData(target.getUUID(), theLooker.getUUID()))
                .spawn(level);
    }

    public static void handleGaze(LivingEntity theLooker) {
        if (theLooker.isSpectator()) return;
        var level = theLooker.level();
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

                    if (level instanceof  ServerLevel serverLevel) {
                        if (!target.hasEffect(ModMobEffectTypes.PETRIFYING_GAZE)) {
                            spawnParticle(serverLevel, theLooker, target);
                        }
                    } else {
                        boolean hasEffect = false;
                        if (target.hasData(ModAttachmentTypes.PETRIFYING_GAZE_DATA)) {
                            PetrifyingGazeData data = target.getData(ModAttachmentTypes.PETRIFYING_GAZE_DATA);
                            if (data.isWatched()) {
                                hasEffect = true;
                            }
                        }
                        if (!hasEffect) {
                            ClientOnly.tickPetrifyingGazeSound(target, theLooker);
                        }
                    }

                    MobEffectInstance effect = new MobEffectInstance(ModMobEffectTypes.PETRIFYING_GAZE, duration, amplifier);
                    target.addEffect(effect);
                    EntityHelper.syncEffect(effect, target);
                }
            }
        }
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
        List<? extends Entity> entities = level.getEntities(originEntity, range, e -> e.isPickable() && e.isAlive() && !e.isSpectator() && !(e instanceof ArmorStand));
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

    public static void syncEffectForEntity(LivingEntity entity) {
        if (entity.hasEffect(ModMobEffectTypes.PETRIFYING_GAZE)) {
            PetrifyingGazeData data = null;
            if (entity.hasData(ModAttachmentTypes.PETRIFYING_GAZE_DATA)) {
                data = entity.getData(ModAttachmentTypes.PETRIFYING_GAZE_DATA);
            }
            if ((data == null) || (!data.isWatched())) {
                PetrifyingGazeData newData = new PetrifyingGazeData(true);
                entity.setData(ModAttachmentTypes.PETRIFYING_GAZE_DATA, newData);
            }
        }
        else if (entity.hasData(ModAttachmentTypes.PETRIFYING_GAZE_DATA)) {
            entity.removeData(ModAttachmentTypes.PETRIFYING_GAZE_DATA);
        }
    }

    public static class ClientOnly {
        public static void tickPetrifyingGazeSound(LivingEntity target, LivingEntity theLooker) {
            var minecraft = Minecraft.getInstance();
            boolean targetIsGameClient = (minecraft.player != null) && (target.getUUID().equals(minecraft.player.getUUID()));

            var soundSource = theLooker.getSoundSource();
            var loopingSound = targetIsGameClient ? ModSoundEvents.PETRIFYING_GAZE_LOOP_STEREO.get() : ModSoundEvents.PETRIFYING_GAZE_LOOP.get();
            var petrifyingSoundInstance = new PetrifyingSoundInstance(target, loopingSound, soundSource);
            if (minecraft.player != null) {
                minecraft.player.level().playSound(minecraft.player, target.getX(), target.getY(), target.getZ(), ModSoundEvents.PETRIFYING_GAZE_CAST.get(), soundSource, targetIsGameClient ? 1.0f : 0.5f, 1.0f);
            }
            minecraft.getSoundManager().queueTickingSound(petrifyingSoundInstance);
        }
    }
}

