package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import team.lodestar.enchmod.common.data.attachment.SpinAttackData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.ModDamageTypeKeys;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.lodestone.helpers.DamageTypeHelper;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.helpers.SoundHelper;

import static team.lodestar.enchmod.common.network.effects.SpinAttackParticleEffect.SpinAttackParticleEffectData.DEFAULT;

public class SpinAttackHandler {
    public static void handleSpinAttack(ServerLevel level, LivingEntity attacker, float power) {
        if (attacker instanceof Player player) {
            if (player.getAttackStrengthScale(0.5F) <= 0.9F) {
                return;
            }
        }
        SpinAttackData data = attacker.getData(ModAttachmentTypes.SPIN_ATTACK_DATA.get());
        if (data.incrementCharges()) {
            doSpinAttack(level, attacker, power);
            level.playSound(null, attacker.getX(), attacker.getY(), attacker.getZ(),
                    ModSoundEvents.SPIN_ATTACK.get(), attacker.getSoundSource(), 1.0f,
                    RandomHelper.randomBetween(attacker.getRandom(), 1.5f, 1.8f));
        }
    }

    public static void doSpinAttack(ServerLevel level, LivingEntity attacker, float power) {
        float size = 2 + power * 0.4f;
        var aabb = attacker.getBoundingBox().inflate(size, 0.6f, size);
        float damage = (float) attacker.getAttribute(Attributes.ATTACK_DAMAGE).getValue();
        for (Entity target : level.getEntities(attacker, aabb, t -> spinAttackCanHitEntity(attacker, t))) {
            //TODO: implement line of sight checks
            var damageSource = DamageTypeHelper.create(level, ModDamageTypeKeys.SPIN_ATTACK, attacker);
            target.invulnerableTime = 0;
            target.hurt(damageSource, damage);
        }
        spawnParticle(level, attacker, power);
    }

    public static void spawnParticle(ServerLevel level, LivingEntity entity, float power) {
        ModParticleEffectTypes.SPIN_ATTACK.createEffect()
                .customData(DEFAULT.withPower(power))
                .originatesFrom(entity)
                .upwardOffset(0.25f)
                .aimedAt(entity.getLookAngle())
                .spawn(level);
    }

    protected static boolean spinAttackCanHitEntity(LivingEntity attacker, Entity pTarget) {
        if (pTarget instanceof TamableAnimal tamableAnimal) {
            if (tamableAnimal.isTame()) {
                return false;
            }
        }
        if (!pTarget.canBeHitByProjectile()) {
            return false;
        } else {
            return pTarget != attacker && !attacker.isPassengerOfSameVehicle(pTarget);
        }
    }
}
