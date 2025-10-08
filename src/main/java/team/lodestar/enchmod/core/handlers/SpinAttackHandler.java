package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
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

    public static void handleSpinAttack(ServerLevel level, ItemStack weapon, LivingEntity attacker, LivingEntity target, float power) {
        var data = attacker.getData(ModAttachmentTypes.SPIN_ATTACK_DATA.get());
        if (data.incrementCharges()) {
            float size = 2 + power * 0.5f;
            var center = attacker;
            if (ForwardStrikeHandler.hasForwardStrike(level, weapon)) {
                center = target;
            }
            var aabb = center.getBoundingBox().inflate(size, 0.75f, size);
            doSpinAttack(level, attacker, aabb, power);
            float pitch = RandomHelper.randomBetween(attacker.getRandom(), 1.5f, 1.75f);
            SoundHelper.playSound(attacker, ModSoundEvents.SPIN_ATTACK.get(), 1f, pitch);
        }
    }

    public static void doSpinAttack(ServerLevel level, LivingEntity attacker, AABB area, float power) {
        float damage = (float) attacker.getAttribute(Attributes.ATTACK_DAMAGE).getValue();
        for (Entity otherTarget : level.getEntities(attacker, area, t -> spinAttackCanHitEntity(attacker, t))) {
            //TODO: implement line of sight checks
            var damageSource = DamageTypeHelper.create(level, ModDamageTypeKeys.SPIN_ATTACK, attacker);
            otherTarget.invulnerableTime = 0;
            otherTarget.hurt(damageSource, damage);
        }
        spawnParticle(level, attacker, power);
    }

    public static void spawnParticle(ServerLevel level, LivingEntity entity, float power) {
        ModParticleEffectTypes.SPIN_ATTACK.createEffect()
                .customData(DEFAULT.withPower(power).withEntity(entity.getId()))
                .originatesFrom(entity)
                .aimedAt(entity.getLookAngle())
                .spawn(level);
    }

    protected static boolean spinAttackCanHitEntity(LivingEntity attacker, Entity pTarget) {
        if (pTarget instanceof TamableAnimal tamableAnimal) {
            if (tamableAnimal.isTame()) {
                return false;
            }
            if (tamableAnimal.hasCustomName()) {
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
