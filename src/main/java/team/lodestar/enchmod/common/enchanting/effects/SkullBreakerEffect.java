package team.lodestar.enchmod.common.enchanting.effects;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;
import net.minecraft.network.protocol.game.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.tags.*;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.decoration.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.item.enchantment.effects.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.*;
import org.apache.commons.lang3.mutable.*;
import team.lodestar.enchmod.common.effect.*;
import team.lodestar.enchmod.registry.*;
import team.lodestar.lodestone.helpers.*;

import java.util.function.*;

public record SkullBreakerEffect(LevelBasedValue force, LevelBasedValue stunDuration) implements EnchantmentEntityEffect {

    public static final MapCodec<SkullBreakerEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("force").forGetter(SkullBreakerEffect::force),
            LevelBasedValue.CODEC.fieldOf("stunDuration").forGetter(SkullBreakerEffect::stunDuration)
    ).apply(obj, SkullBreakerEffect::new));


    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        LivingEntity attacker = item.owner();
        if (attacker == null) {
            return;
        }
        boolean canSmash = item.itemStack().is(ItemTags.MACE_ENCHANTABLE) && MaceItem.canSmashAttack(attacker);
        var area = entity.getBoundingBox().inflate(canSmash ? 3.5f : 1.5f);
        DamageSource source = attacker.damageSources().mobAttack(attacker);
        SoundHelper.playSound(entity, ModSoundEvents.SKULL_BREAKER.get(), attacker.getSoundSource(), 1.0f, RandomHelper.randomBetween(level.random, 0.9f, 1.1f));
        int duration = Mth.floor(stunDuration.calculate(enchantmentLevel));
        level.getEntitiesOfClass(LivingEntity.class, area, knockbackPredicate(attacker, entity))
                .forEach(target -> {
                    var knockbackVelocity = getKnockbackPower(attacker, target, source, force.calculate(enchantmentLevel));
                    if (knockbackVelocity.length() > 0.0) {
                        if (canSmash) {
                            StunnedEffect.applyStun(target, Vec3.ZERO, duration*3);
                        } else {
                            target.push(knockbackVelocity.add(0, 0.4f, 0));
                        }
                    }
                });
        if (entity instanceof LivingEntity target) {
            StunnedEffect.applyStun(target, Vec3.ZERO, duration);
        }
    }

    @Override
    public MapCodec<SkullBreakerEffect> codec() {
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

