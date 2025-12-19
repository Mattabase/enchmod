package team.lodestar.enchmod.common.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.registry.ModAttributeTypes;
import team.lodestar.enchmod.registry.ModMobEffectTypes;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.lodestone.helpers.ColorHelper;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.helpers.SoundHelper;
import team.lodestar.lodestone.registry.common.tag.LodestoneDamageTypeTags;
import team.lodestar.wayward_attributes.registry.*;

public class CloakedEffect extends MobEffect {
    public CloakedEffect() {
        super(MobEffectCategory.BENEFICIAL, ColorHelper.getColor(11, 11, 22));
        var id = EnchMod.path("cloaked");
        addAttributeModifier(WaywardAttributeTypes.DETECTION_RADIUS, id, -1f, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(LivingEntity livingEntity, int amplifier) {
        boolean isCrouching = livingEntity.isCrouching();
        boolean isStationary = livingEntity.getDeltaMovement().length() < 0.1f;
        if (!isCrouching && !isStationary) {
            var instance = livingEntity.getEffect(ModMobEffectTypes.CLOAKED);
            if (instance != null && instance.duration > 1) {
                instance.duration = Math.max(instance.duration - 2, 1);
            }
        }
        return true;
    }

    public static boolean isInvisible(LivingEntity entity) {
        return entity.hasEffect(ModMobEffectTypes.CLOAKED);
    }

    public static void applyCloak(LivingEntity cloaked, float duration) {
        if (!cloaked.hasEffect(ModMobEffectTypes.CLOAKED)) {
            var level = cloaked.level();
            float horizontalRadius = 8f;
            float verticalRadius = 4f;
            var aabb = cloaked.getBoundingBox().inflate(horizontalRadius, verticalRadius, horizontalRadius);
            for (Mob target : level.getEntitiesOfClass(Mob.class, aabb)) {
                if (cloaked.equals(target.getTarget())) {
                    target.setTarget(null);
                }
            }
            SoundHelper.playSound(cloaked, ModSoundEvents.STEALTH_CLOAKING.get(), 0.5f, RandomHelper.randomBetween(level.random, 0.9f, 1.1f));
        }
        cloaked.addEffect(new MobEffectInstance(ModMobEffectTypes.CLOAKED, Mth.floor(duration*20), 0));
    }

    public static void removeCloak(LivingDamageEvent.Post event, ServerLevel level) {
        var source = event.getSource();
        if (source.getDirectEntity() instanceof LivingEntity entity) {
            if (entity.hasEffect(ModMobEffectTypes.CLOAKED)) {
                entity.removeEffect(ModMobEffectTypes.CLOAKED);
            }
        }
    }
}