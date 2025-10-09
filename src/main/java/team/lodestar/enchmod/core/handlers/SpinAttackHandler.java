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
import team.lodestar.enchmod.common.network.effects.SpinAttackParticleEffect;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.ModDamageTypeKeys;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.lodestone.helpers.DamageTypeHelper;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.helpers.SoundHelper;
import team.lodestar.lodestone.systems.network.WeaponParticleEffectType;

import static team.lodestar.enchmod.common.network.effects.SpinAttackParticleEffect.SpinAttackParticleEffectData.DEFAULT;

public class SpinAttackHandler {

    public static void handleSpinAttack(ServerLevel level, ItemStack weapon, LivingEntity attacker, float power) {
        var data = attacker.getData(ModAttachmentTypes.SPIN_ATTACK_DATA.get());
        if (data.incrementCharges()) {
            boolean hasForwardStrike = ForwardStrikeHandler.hasForwardStrike(level, weapon);
            doSpinAttack(level, attacker, power, hasForwardStrike);
            spawnParticle(level, attacker, power, hasForwardStrike);
            float pitch = RandomHelper.randomBetween(attacker.getRandom(), 1.5f, 1.75f);
            SoundHelper.playSound(attacker, ModSoundEvents.SPIN_ATTACK.get(), 1f, pitch);
        }
    }

    public static void doSpinAttack(ServerLevel level, LivingEntity attacker, float power, boolean hasForwardStrike) {
        float size = 2 + power * 0.5f;
        var area = attacker.getBoundingBox().inflate(size, 0.75f, size);
        if (hasForwardStrike) {
            area = area.move(attacker.getLookAngle().scale(2.5f));
        }
        float damage = (float) attacker.getAttribute(Attributes.ATTACK_DAMAGE).getValue();
        for (Entity otherTarget : level.getEntities(attacker, area, t -> spinAttackCanHitEntity(attacker, t))) {
            //TODO: implement line of sight checks
            var damageSource = DamageTypeHelper.create(level, ModDamageTypeKeys.SPIN_ATTACK, attacker);
            otherTarget.invulnerableTime = 0;
            otherTarget.hurt(damageSource, damage);
        }
    }

    public static void spawnParticle(ServerLevel level, LivingEntity attacker, float power, boolean hasForwardStrike) {
        var data = DEFAULT.withPower(power);
        var builder = ModParticleEffectTypes.SPIN_ATTACK.createEffect()
                .customData(DEFAULT.withPower(power).withEntity(attacker.getId()))
                .originatesFrom(attacker)
                .aimedAt(attacker.getLookAngle());
        if (hasForwardStrike) {
            builder.forwardOffset(2.5f);
        }
        builder.customData(data).spawn(level);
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
