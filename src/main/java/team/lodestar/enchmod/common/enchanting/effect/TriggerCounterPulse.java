package team.lodestar.enchmod.common.enchanting.effect;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.core.handlers.KnockbackHandler;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.helpers.SoundHelper;

public record TriggerCounterPulse(LevelBasedValue knockback) implements EnchantmentEntityEffect {
    public static final MapCodec<TriggerCounterPulse> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("knockback").forGetter(TriggerCounterPulse::knockback)
    ).apply(obj, TriggerCounterPulse::new));

    @Override
    public void apply(ServerLevel serverLevel, int i, EnchantedItemInUse enchantedItemInUse, Entity enemy, Vec3 vec3) {
        LivingEntity enchantedPlayer = enchantedItemInUse.owner();
        if (enchantedPlayer == null) return;
        if (!(enemy instanceof LivingEntity livingEnemy)) return;
        var lastDamage = enchantedPlayer.getLastDamageSource();
        if (lastDamage == null) return;

        ModParticleEffectTypes.RADIAL_SHOCKWAVE_KNOCKBACK.createEffect()
                .forwardOffset(0.2f)
                .originatesFrom(enchantedPlayer)
                .spawn(serverLevel);
        float pitch = RandomHelper.randomBetween(serverLevel.random, 0.9f, 1.1f);
        SoundHelper.playSound(enchantedPlayer, ModSoundEvents.SHOCKWAVE.get(), enchantedPlayer.getSoundSource(), 1.0f, pitch);

        var area = enchantedPlayer.getBoundingBox().inflate(1.25f, 0.5, 1.25f);
        float knockback = knockback().calculate(i);
        var damageSource = enchantedPlayer.damageSources().mobAttack(enchantedPlayer);

        var targets = serverLevel.getEntitiesOfClass(LivingEntity.class, area, KnockbackHandler.knockbackPredicate(enchantedPlayer, 2f));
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
