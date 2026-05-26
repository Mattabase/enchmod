package team.lodestar.enchmod.core.handlers;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.attachment.AttachmentType;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.client.sounds.PetrifyingSoundInstance;
import team.lodestar.enchmod.common.data.attachment.PetrifyingGazeData;
import team.lodestar.enchmod.common.network.effects.PetrifyingGazeParticleEffect;
import team.lodestar.enchmod.registry.*;
import team.lodestar.lodestone.helpers.EntityHelper;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

public class PetrifyingGazeHandler {

    public static final ResourceLocation TERRIFIED = EnchMod.path("terrified");
    public static final Function<Integer, Multimap<Holder<Attribute>, AttributeModifier>> TERRIFIED_MODIFIERS =
            i -> ImmutableMultimap.of(Attributes.MOVEMENT_SPEED, new AttributeModifier(TERRIFIED, i * 0.01f, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));

    public static void spawnParticle(ServerLevel level, LivingEntity theLooker, LivingEntity target) {
        ModParticleEffectTypes.PETRIFYING_TENDRIL.createEffect(target)
                .at(target.getHitbox().getBottomCenter().add(0, target.getHitbox().getYsize() + 0.5f, 0))
                .color(ColorParticleData.create(Color.WHITE))
                .customData(new PetrifyingGazeParticleEffect.PetrifyingGazeParticleEffectData(target.getUUID(), theLooker.getUUID()))
                .spawn(level);
    }

    public static void tickGaze(LivingEntity affected) {
        var dataType = ModAttachmentTypes.PETRIFYING_GAZE_DATA;
        if (affected.hasData(dataType)) {
            var attributes = affected.getAttributes();
            var data = affected.getData(dataType);
            double slowdown = data.getSlowdownStrength();
            var modifiers = getGazeModifiers(slowdown);
            if (data.isBeingWatched()) {
                if (slowdown > 0) {
                    attributes.addTransientAttributeModifiers(modifiers);
                }
            }
            else {
                affected.removeData(dataType);
                attributes.removeAttributeModifiers(modifiers);
            }
        }
    }

    public static ImmutableMultimap<Holder<Attribute>, AttributeModifier> getGazeModifiers(double slowdown) {
        return ImmutableMultimap.of(Attributes.MOVEMENT_SPEED, new AttributeModifier(TERRIFIED, -slowdown, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    public static void handleGaze(ServerLevel level, LivingEntity theLooker, float effectPotency, float effectRange) {
        if (theLooker.isSpectator()) return;
        float distance = effectRange;
        if (theLooker.hasEffect(MobEffects.BLINDNESS) || theLooker.hasEffect(MobEffects.DARKNESS)) {
            distance *= 0.1f;
        } else if (theLooker.getUseItem().is(Items.SPYGLASS)) {
            distance *= 10;
        }
        var hitResult = findTargetViaRaycast(level, theLooker, distance, true);
        if (!(hitResult instanceof EntityHitResult entityHit)) {
            return;
        }
        if (entityHit.getEntity() instanceof LivingEntity target && target != theLooker) {
            var data = target.getData(ModAttachmentTypes.PETRIFYING_GAZE_DATA);
            if (!data.hasLooker(theLooker)) {
                spawnParticle(level, theLooker, target);
            }
            data.addLooker(theLooker, effectPotency);

            var effect = new MobEffectInstance(ModMobEffectTypes.TERRIFIED, 20, 0);
            target.addEffect(effect);
            EntityHelper.syncEffect(effect, target);
            target.syncData(ModAttachmentTypes.PETRIFYING_GAZE_DATA);
        }
    }


    public static HitResult findTargetViaRaycast(Level level, Entity originEntity, float distance, boolean checkForBlocks) {
        Vec3 start = originEntity.getEyePosition();
        Vec3 end = originEntity.getLookAngle().normalize().scale(distance).add(start);

        return findTargetViaRaycast(level, originEntity, start, end, checkForBlocks);
    }

    public static HitResult findTargetViaRaycast(Level level, Entity originEntity, Vec3 start, Vec3 end, boolean checkForBlocks) {
        BlockHitResult blockHitResult = null;
        if (checkForBlocks) {
            blockHitResult = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, originEntity));
            end = blockHitResult.getLocation();
        }
        AABB range = originEntity.getBoundingBox().expandTowards(end.subtract(start));

        AbstractQueue<HitResult> hits = new PriorityQueue<>(Comparator.comparingDouble(o -> o.getLocation().distanceToSqr(start)));
        List<? extends Entity> entities = level.getEntities(originEntity, range, e -> e.isPickable() && e.isAlive() && !e.isSpectator() && !(e instanceof ArmorStand));
        for (Entity target : entities) {
            HitResult hit = findTarget(target, start, end);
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

    public static HitResult findTarget(Entity entity, Vec3 start, Vec3 end) {
        Vec3 eyePos = entity.getEyePosition();
        AABB eyeBB = AABB.ofSize(eyePos, 1.5, 1.5, 1.5);
        Vec3 hitPos = eyeBB.clip(start, end).orElse(null);
        if (hitPos != null)
            return new EntityHitResult(entity, hitPos);
        else
            return BlockHitResult.miss(end, Direction.UP, BlockPos.containing(end));

    }

    public static class ClientOnly {
        public static void tickPetrifyingGazeSound(LivingEntity theLooker, LivingEntity target) {
            var minecraft = Minecraft.getInstance();
            boolean targetIsGameClient = (minecraft.player != null) && (target.getUUID().equals(minecraft.player.getUUID()));

            var soundSource = theLooker.getSoundSource();
            if (minecraft.player != null) {
                target.level().playSound(minecraft.player, target.getX(), target.getY(), target.getZ(), ModSoundEvents.PETRIFYING_GAZE_CAST.get(), soundSource, targetIsGameClient ? 1.0f : 0.5f, 1.0f);
            }
            var loopingSound = targetIsGameClient ? ModSoundEvents.PETRIFYING_GAZE_LOOP_STEREO.get() : ModSoundEvents.PETRIFYING_GAZE_LOOP.get();
            minecraft.getSoundManager().queueTickingSound(new PetrifyingSoundInstance(target, loopingSound, soundSource));
        }
    }
}
