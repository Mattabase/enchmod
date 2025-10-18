package team.lodestar.enchmod.common.enchanting.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.helpers.SoundHelper;
import team.lodestar.lodestone.systems.network.WeaponParticleEffectType;

import java.util.List;
import java.util.function.Predicate;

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
        if (attacker instanceof Player player) {
            if (player.getAttackStrengthScale(0.5F) <= 0.9F)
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

        DamageSource source = attacker.damageSources().mobAttack(attacker);
        SoundHelper.playSound(attacker, ModSoundEvents.SHOCKWAVE.get(), attacker.getSoundSource(), 1.0f, RandomHelper.randomBetween(level.random, 0.9f, 1.1f));
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, area, knockbackPredicate(attacker, entity));
        if (entity instanceof LivingEntity livingTarget) {
            targets.add(livingTarget);
        }
        targets
                .forEach(target -> {
                    var knockbackVelocity = getKnockbackPower(attacker, target, source, force.calculate(enchantmentLevel));
                    if (knockbackVelocity.length() > 0.0) {
                        var up = launch.calculate(enchantmentLevel);
                        target.push(knockbackVelocity.add(0, up, 0));
                    }
                });
    }

    @Override
    public MapCodec<TriggerShockwaveEffect> codec() {
        return CODEC;
    }

    private static Vec3 getKnockbackPower(LivingEntity attacker, LivingEntity target, DamageSource source, float force) {
        Vec3 distance = target.position().subtract(attacker.position());
        double appliedForce = force * (1.0 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE)) * (0.6f + attacker.getKnockback(target, source) * 0.2f);
        var lookAngle = attacker.getLookAngle();
        return distance.normalize().lerp(new Vec3(lookAngle.x, 0, lookAngle.z), 0.3f).scale(appliedForce);
    }

    private static Predicate<LivingEntity> knockbackPredicate(LivingEntity attacker, Entity target) {
        return entity -> {
            if (entity.isSpectator()) {
                return false;
            }
            if (entity == attacker || entity == target) {
                return false;
            }
            if (attacker.isAlliedTo(entity)) {
                return false;
            }
            if (entity instanceof TamableAnimal tamableanimal && tamableanimal.isTame() && attacker.getUUID().equals(tamableanimal.getOwnerUUID())) {
                return false;
            }
            if (entity instanceof ArmorStand armorstand && armorstand.isMarker()) {
                return false;
            }
            return target.distanceTo(entity) <= 3.5;
        };
    }
}

