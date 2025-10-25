package team.lodestar.enchmod.core.handlers;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import team.lodestar.enchmod.common.data.attachment.VectorBindingData;
import team.lodestar.enchmod.common.enchanting.helper.EnchantmentEffectCommonsHelper;
import team.lodestar.enchmod.common.enchanting.helper.EnchantmentValueEffectHelper;
import team.lodestar.enchmod.common.network.effects.vector_binding.VectorBindingDisplayParticleEffect;
import team.lodestar.enchmod.common.network.effects.vector_binding.VectorBindingRadialParticleEffect;
import team.lodestar.enchmod.common.network.payloads.crit.CounterCritParticleDataPayload;
import team.lodestar.enchmod.registry.*;
import team.lodestar.lodestone.helpers.DamageTypeHelper;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.helpers.SoundHelper;

import java.awt.*;
import java.util.Optional;

public class VectorBindingHandler {

    public static final Color EMERALD_COLOR = new Color(92, 255, 10);

    public static void triggerRadialPulse(ServerLevel level, LivingEntity shieldUser, float damage, float range, int duration) {
        ModParticleEffectTypes.VECTOR_BINDING_RADIAL.createEffect(shieldUser)
                .customData(new VectorBindingRadialParticleEffect.VectorBindingParticleEffectData(range))
                .color(EMERALD_COLOR)
                .spawn(level);
        var area = shieldUser.getBoundingBox()
                .inflate(range*2, 2f, range*2);
        var targets = level.getEntitiesOfClass(LivingEntity.class, area, EnchantmentEffectCommonsHelper.attackPredicate(shieldUser));
        for (LivingEntity target : targets) {
            applyDragonsDream(level, target, damage, duration);
        }
    }

    public static void handleDragonsDreamIndicator(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity entity)) return;
        if (!entity.hasData(ModAttachmentTypes.VECTOR_BINDING_DATA)) return;

        if (!entity.hasEffect(ModMobEffectTypes.DRAGONS_DREAM)) {
            entity.removeData(ModAttachmentTypes.VECTOR_BINDING_DATA);
            return;
        }
        var data = entity.getData(ModAttachmentTypes.VECTOR_BINDING_DATA);
        if (data.shouldPlayIndicatorSound()) {
            SoundHelper.playSound(entity, ModSoundEvents.DRAGONS_DREAM_INDICATE.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
        }
    }

    public static void handleDragonsDreamDamage(LivingDamageEvent.Post event) {
        var target = event.getEntity();
        if (!(target.level() instanceof ServerLevel level)) {
            return;
        }
        var source = event.getSource();
        if (!(source.getEntity() instanceof LivingEntity attacker)) {
            return;
        }
        if (!source.is(DamageTypeTags.IS_PLAYER_ATTACK)) {
            return;
        }
        if (!target.hasData(ModAttachmentTypes.VECTOR_BINDING_DATA)) {
            return;
        }
        Entity directAttacker = source.getDirectEntity();
        if (directAttacker == null) {
            return;
        }
        var data = target.getData(ModAttachmentTypes.VECTOR_BINDING_DATA);
        var optional = data.findUnfavorableAngle(target, directAttacker);
        if (optional.isPresent()) {
            var angle = optional.get();
            target.hurt(DamageTypeHelper.create(level, ModDamageTypeKeys.DRAGONS_DREAM, attacker), angle.damage());

            ModParticleEffectTypes.VECTOR_BINDING_DAMAGE.createEffect()
                    .color(EMERALD_COLOR)
                    .originatesFrom(directAttacker)
                    .forwardOffset(-target.getBbWidth())
                    .targets(target)
                    .tiedToTarget()
                    .spawn(level);
            float pitch = RandomHelper.randomBetween(level.random, 0.6f, 0.8f);
            SoundHelper.playSound(directAttacker, ModSoundEvents.DRAGONS_DREAM_DAMAGE.get(), attacker.getSoundSource(), 1.0f, pitch);
        }
    }

    public static void applyDragonsDream(ServerLevel level, LivingEntity target, float damage, int duration) {
        int amplifier = 0;
        VectorBindingData data;
        if (target.hasEffect(ModMobEffectTypes.DRAGONS_DREAM) && target.hasData(ModAttachmentTypes.VECTOR_BINDING_DATA)) {
            data = target.getData(ModAttachmentTypes.VECTOR_BINDING_DATA);
            amplifier = data.getActiveAngles() - 1;
        } else {
            data = new VectorBindingData();
        }
        data = data.addAngle(level, damage);
        target.setData(ModAttachmentTypes.VECTOR_BINDING_DATA, data);
        target.addEffect(new MobEffectInstance(ModMobEffectTypes.DRAGONS_DREAM, duration, amplifier));

        var particleData = new VectorBindingDisplayParticleEffect.VectorBindingParticleEffectData(target.getId(), data.getUnfavorableAngles());
        ModParticleEffectTypes.VECTOR_BINDING_DISPLAY.createEffect(target)
                .customData(particleData)
                .color(EMERALD_COLOR)
                .spawn(level);
    }
}
