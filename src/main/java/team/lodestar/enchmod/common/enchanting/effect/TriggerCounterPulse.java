package team.lodestar.enchmod.common.enchanting.effect;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.network.effects.RicochetBounceParticleEffect;
import team.lodestar.enchmod.core.handlers.KnockbackHandler;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.enchmod.registry.ModSoundEvents;

import team.lodestar.lodestone.helpers.SoundHelper;
import team.lodestar.lodestone.modules.core.easing.*;

import java.awt.*;

public record TriggerCounterPulse(LevelBasedValue knockback, LevelBasedValue radius) implements EnchantmentEntityEffect {
    public static final MapCodec<TriggerCounterPulse> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("knockback").forGetter(TriggerCounterPulse::knockback),
            LevelBasedValue.CODEC.fieldOf("radius").forGetter(TriggerCounterPulse::radius)
    ).apply(obj, TriggerCounterPulse::new));

    public static final Color PULSE_COLOR = new Color(34, 137, 243);

    @Override
    public void apply(ServerLevel serverLevel, int i, EnchantedItemInUse enchantedItemInUse, Entity enemy, Vec3 vec3) {
        LivingEntity enchantedPlayer = enchantedItemInUse.owner();
        if (enchantedPlayer == null) return;
        if (!(enemy instanceof LivingEntity livingEnemy)) return;
        var lastDamage = enchantedPlayer.getLastDamageSource();
        if (lastDamage == null) return;

        /*
        ModParticleEffectTypes.RADIAL_SHOCKWAVE_KNOCKBACK.createEffect()
                .forwardOffset(0.2f)
                .originatesFrom(enchantedPlayer)
                .spawn(serverLevel);

         */
        DamageSource damageSource = enchantedPlayer.damageSources().mobAttack(enchantedPlayer);
        var damageEntity = damageSource.getEntity();

        if (damageEntity != null) {
            var initialPos = enchantedPlayer.getHitbox().getCenter();
            Vec3 particleDirectionVec = initialPos.subtract(enemy.position()).normalize();
            Direction pD = Direction.getNearest(particleDirectionVec);
            if (pD.getAxis().isVertical()) {
                pD = enemy.getDirection();
            }
            ModParticleEffectTypes.RICOCHET_BOUNCE.createEffect(initialPos.add(0, 0.5f, 0))
                    .customData(new RicochetBounceParticleEffect.RicochetBounceParticleEffectData(pD))
                    .color(PULSE_COLOR)
                    .spawn(serverLevel);
        }
        float pitch = Easing.SINE_IN_OUT.asWeighedRandom(serverLevel.random, 0.9f, 1.1f);
        //todo add proper sound
        SoundHelper.playSound(enchantedPlayer, ModSoundEvents.SHOCKWAVE.get(), enchantedPlayer.getSoundSource(), 1.0f, pitch);

        float inflationAmount = radius().calculate(i) + 0.25f;
        var area = enchantedPlayer.getBoundingBox().inflate(inflationAmount, 0.5, inflationAmount);
        float knockback = knockback().calculate(i);

        var targets = serverLevel.getEntitiesOfClass(LivingEntity.class, area, KnockbackHandler.knockbackPredicate(enchantedPlayer, 3f));
        if (lastDamage.isDirect() && !targets.contains(livingEnemy)) {
            targets.add(livingEnemy);
        }
        targets.forEach(e -> {
            var knockbackVelocity = KnockbackHandler.getAppliedKnockback(enchantedPlayer, e, damageSource, knockback, 0.25f);
            if (knockbackVelocity.length() > 0.0) {
                e.push(knockbackVelocity);
            }
        });

    }

    @Override
    public MapCodec<? extends EnchantmentEntityEffect> codec() {
        return CODEC;
    }
}
