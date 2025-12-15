package team.lodestar.enchmod.common.enchanting.effect;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.network.effects.FancyExplosionParticleEffect;
import team.lodestar.enchmod.core.handlers.ExplosionHandler;
import team.lodestar.enchmod.core.handlers.aspect.AspectUtils;
import team.lodestar.enchmod.registry.ModDamageTypeKeys;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.lodestone.helpers.DamageTypeHelper;
import team.lodestar.lodestone.helpers.SoundHelper;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;

import java.awt.*;
import java.util.Optional;

public record TriggerMeteorSlamEffect(LevelBasedValue radius, LevelBasedValue damage) implements EnchantmentEntityEffect {

    public static final MapCodec<TriggerMeteorSlamEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("radius").forGetter(TriggerMeteorSlamEffect::radius),
            LevelBasedValue.CODEC.fieldOf("damage").forGetter(TriggerMeteorSlamEffect::damage)
    ).apply(obj, TriggerMeteorSlamEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        LivingEntity attacker = item.owner();
        if (attacker != null) {
            var explosionCenter = entity.position().add(0, entity.getBbHeight() / 2, 0);
            var damageSource = DamageTypeHelper.create(level, ModDamageTypeKeys.METEOR, attacker);
            float radius = radius().calculate(enchantmentLevel);
            float damage = damage().calculate(enchantmentLevel);
            ExplosionHandler.triggerSimplifiedExplosion(level, attacker, damageSource, explosionCenter, damage, radius, false);


            Optional<Color> aspectColor = AspectUtils.getAspectColor(level, item.itemStack());
            var effect = ModParticleEffectTypes.FANCY_EXPLOSION
                    .createEffect(explosionCenter)
                    .customData(new FancyExplosionParticleEffect.FancyExplosionParticleEffectData(radius));
            if (aspectColor.isPresent()) {
                effect.color(aspectColor.get());
            } else {
                effect.color(ColorParticleData.createGrayParticleColor(level.random));
            }
            SoundHelper.playSound(attacker, ModSoundEvents.METEOR_SLAM.get(), attacker.getSoundSource(), 1.0f, 1.0f);
            effect.spawn(level);
        }
    }

    @Override
    public MapCodec<TriggerMeteorSlamEffect> codec() {
        return CODEC;
    }
}
