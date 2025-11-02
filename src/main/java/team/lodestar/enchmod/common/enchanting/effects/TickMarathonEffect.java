package team.lodestar.enchmod.common.enchanting.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.data.attachment.MarathonData;
import team.lodestar.enchmod.common.data.attachment.StunEffectData;
import team.lodestar.enchmod.common.effect.stun.StunnedEffect;
import team.lodestar.enchmod.common.network.effects.marathon.MarathonPuntParticleEffect;
import team.lodestar.enchmod.core.handlers.KnockbackHandler;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.ModDamageTypeKeys;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.lodestone.helpers.DamageTypeHelper;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.helpers.SoundHelper;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectColorData;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectType;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;

import java.util.concurrent.atomic.AtomicBoolean;

public record TickMarathonEffect(LevelBasedValue warmUpDuration, LevelBasedValue speed, LevelBasedValue puntDamage, LevelBasedValue puntForce) implements EnchantmentEntityEffect {

    public static final MapCodec<TickMarathonEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("warmUpDuration").forGetter(TickMarathonEffect::warmUpDuration),
            LevelBasedValue.CODEC.fieldOf("speed").forGetter(TickMarathonEffect::speed),
            LevelBasedValue.CODEC.fieldOf("puntDamage").forGetter(TickMarathonEffect::puntDamage),
            LevelBasedValue.CODEC.fieldOf("puntForce").forGetter(TickMarathonEffect::puntForce)
    ).apply(obj, TickMarathonEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        LivingEntity sprinter = item.owner();
        if (sprinter == null) {
            return;
        }
        if (sprinter.onGround() && sprinter.isSprinting()) {
            int warmUpDuration = Mth.floor(warmUpDuration().calculate(enchantmentLevel) * 20);
            float speed = speed().calculate(enchantmentLevel);
            MarathonData.tickMarathon(sprinter, warmUpDuration, speed);
        }
        sprinter.getExistingData(ModAttachmentTypes.MARATHON_DATA).ifPresent(data -> {
            float delta = data.getDelta();
            if (delta > 0.5f) {
                if (puntTargets(level, sprinter, enchantmentLevel)) {
                    data.reset(sprinter);
                }
            }
        });
    }

    public boolean puntTargets(ServerLevel level, LivingEntity sprinter, int enchantmentLevel) {
        float puntDamage = puntDamage().calculate(enchantmentLevel);
        float puntForce = puntForce().calculate(enchantmentLevel);
        var damageSource = DamageTypeHelper.create(level, ModDamageTypeKeys.MARATHON_PUNT, sprinter);

        var area = sprinter.getBoundingBox()
                .inflate(1.25f, 0.5f, 1.25f)
                .move(sprinter.getDeltaMovement().multiply(1.5f, 0f, 1.5f));
        var targets = level.getEntitiesOfClass(LivingEntity.class, area, KnockbackHandler.knockbackPredicate(sprinter));

        boolean triggeredPunt = false;
        for (LivingEntity target : targets) {
            if (target.isDeadOrDying()) {
                continue;
            }
            target.invulnerableTime = 0;
            target.hurt(damageSource, puntDamage);
            var knockbackVelocity = KnockbackHandler.getAppliedKnockback(sprinter, target, damageSource, puntForce, 0.5f);
            if (knockbackVelocity.length() > 0.0) {
                knockbackVelocity = knockbackVelocity.add(sprinter.getDeltaMovement()).add(0, 0.5f, 0);
                if (StunnedEffect.isSmallCreature(target)) {
                    knockbackVelocity = knockbackVelocity.add(0, 1f, 0);
                }

                var data = StunnedEffect.applyStun(target, 2);
                data.storeVelocity(target, knockbackVelocity);
                triggerPuntVisuals(level, data, sprinter, target, knockbackVelocity);
                triggeredPunt = true;
            }
        }
        return triggeredPunt;
    }

    public void triggerPuntVisuals(ServerLevel level, StunEffectData data, LivingEntity sprinter, LivingEntity target, Vec3 knockbackVelocity) {
        RandomSource random = level.random;
        boolean isSmallCreature = StunnedEffect.isSmallCreature(target);
        var puntSound = isSmallCreature ? ModSoundEvents.MARATHON_HEAVY_PUNT : ModSoundEvents.MARATHON_LIGHT_PUNT;
        var impactSound = isSmallCreature ? ModSoundEvents.MARATHON_HEAVY_IMPACT : ModSoundEvents.MARATHON_LIGHT_IMPACT;
        SoundHelper.playSound(sprinter, puntSound.get(), 1, RandomHelper.randomBetween(random, 0.9f, 1.1f));
        data.addLaunchSound(impactSound);
        var color = ColorParticleData.createGrayParticleColor(random, 0.8f, 1f);
        ModParticleEffectTypes.MARATHON_PRIMER.createEffect()
                .aimedAt(knockbackVelocity.normalize())
                .originatesFrom(sprinter)
                .forwardOffset(0.9f)
                .upwardOffset(-0.6f)
                .color(color)
                .spawn(level);
        ModParticleEffectTypes.MARATHON_PUNT.createEffect(target)
                .customData(new MarathonPuntParticleEffect.MarathonPuntParticleEffectData(target.getId(), data.getRemainingDuration()))
                .color(color)
                .spawn(level);
    }

    @Override
    public MapCodec<? extends EnchantmentEntityEffect> codec() {
        return CODEC;
    }
}