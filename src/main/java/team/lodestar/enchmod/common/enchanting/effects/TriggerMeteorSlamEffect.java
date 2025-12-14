package team.lodestar.enchmod.common.enchanting.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.network.effects.GrowthParticleEffect;
import team.lodestar.enchmod.core.handlers.BubbleArrowsHandler;
import team.lodestar.enchmod.core.handlers.GrowthHandler;
import team.lodestar.enchmod.core.handlers.InfinityHandler;
import team.lodestar.enchmod.core.handlers.WhirlwindHandler;
import team.lodestar.enchmod.core.handlers.aspect.AspectUtils;
import team.lodestar.enchmod.registry.ModDamageTypeKeys;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.lodestone.helpers.DamageTypeHelper;
import team.lodestar.lodestone.systems.enchanting.LodestoneEnchantmentEffectCommonsHelper;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectType;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleDataWrapper;

import java.awt.*;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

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
            var explosion = new Explosion(
                    level, attacker, damageSource, new MeteorDamageCalculator(damage),
                    explosionCenter.x, explosionCenter.y, explosionCenter.z, radius, false,
                    Explosion.BlockInteraction.KEEP,
                    ParticleTypes.EXPLOSION, ParticleTypes.EXPLOSION_EMITTER, SoundEvents.GENERIC_EXPLODE
            );
            if (net.neoforged.neoforge.event.EventHooks.onExplosionStart(level, explosion)) {
                return;
            }

            explosion.explode();
            explosion.finalizeExplosion(false);


            Optional<Color> aspectColor = AspectUtils.getAspectColor(level, item.itemStack());
            var effect = ModParticleEffectTypes.METEOR.createEffect(explosionCenter);
            if (aspectColor.isPresent()) {
                effect.color(aspectColor.get());
            } else {
                effect.color(ColorParticleData.createGrayParticleColor(level.random));
            }
            effect.spawn(level);
        }
    }

    @Override
    public MapCodec<TriggerMeteorSlamEffect> codec() {
        return CODEC;
    }

    public static class MeteorDamageCalculator extends ExplosionDamageCalculator {
        public final float damage;

        public MeteorDamageCalculator(float damage) {
            this.damage = damage;
        }

        @Override
        public float getEntityDamageAmount(Explosion explosion, Entity entity) {
            return damage;
        }
    }
}
