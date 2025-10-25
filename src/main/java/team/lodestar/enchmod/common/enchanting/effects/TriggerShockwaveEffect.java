package team.lodestar.enchmod.common.enchanting.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.enchanting.helper.EnchantmentEffectCommonsHelper;
import team.lodestar.enchmod.core.handlers.KnockbackHandler;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.helpers.SoundHelper;
import team.lodestar.lodestone.systems.network.WeaponParticleEffectType;

public record TriggerShockwaveEffect(LevelBasedValue force, LevelBasedValue launch) implements EnchantmentEntityEffect {

    public static final MapCodec<TriggerShockwaveEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("force").forGetter(TriggerShockwaveEffect::force),
            LevelBasedValue.CODEC.fieldOf("launch").forGetter(TriggerShockwaveEffect::launch)
    ).apply(obj, TriggerShockwaveEffect::new));


    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        LivingEntity attacker = item.owner();
        if (attacker == null) {
            return;
        }
        if (!EnchantmentEffectCommonsHelper.isChargedAttack(attacker)) {
            return;
        }

        boolean canSmash = item.itemStack().is(ItemTags.MACE_ENCHANTABLE) && MaceItem.canSmashAttack(attacker);
        var area = attacker.getBoundingBox().inflate(1.25f, 0.5, 1.25f);
        WeaponParticleEffectType.WeaponParticleEffectBuilder<WeaponParticleEffectType.WeaponParticleEffectData> effect;
        if (canSmash) {
            effect = ModParticleEffectTypes.RADIAL_SHOCKWAVE_KNOCKBACK.createEffect()
                    .forwardOffset(0.4f)
                    .upwardOffset(-1.2f)
                    .originatesFrom(entity);
            area = entity.getBoundingBox().inflate(3.5f);
        } else {
            effect = ModParticleEffectTypes.SHOCKWAVE_KNOCKBACK.createEffect()
                    .forwardOffset(0.7f)
                    .upwardOffset(-0.5f)
                    .originatesFrom(attacker)
                    .targets(entity);
            area = area.move(attacker.getLookAngle().scale(2f));
        }
        effect.spawn(level);
        float pitch = RandomHelper.randomBetween(level.random, 0.9f, 1.1f);
        SoundHelper.playSound(attacker, ModSoundEvents.SHOCKWAVE.get(), attacker.getSoundSource(), 1.0f, pitch);

        float force = force().calculate(enchantmentLevel);
        float launch = launch().calculate(enchantmentLevel);
        var damageSource = attacker.damageSources().mobAttack(attacker);
        var targets = level.getEntitiesOfClass(LivingEntity.class, area, KnockbackHandler.knockbackPredicate(attacker, 5f));
        if (entity instanceof LivingEntity livingTarget) {
            targets.add(livingTarget);
        }
        targets.forEach(target -> {
            var knockbackVelocity = KnockbackHandler.getAppliedKnockback(attacker, target, damageSource, force, 0.25f);
            if (knockbackVelocity.length() > 0.0) {
                target.push(knockbackVelocity.add(0, launch, 0));
            }
        });
    }

    @Override
    public MapCodec<TriggerShockwaveEffect> codec() {
        return CODEC;
    }
}
