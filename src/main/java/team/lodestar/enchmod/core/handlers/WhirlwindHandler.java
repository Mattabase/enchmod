package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.item.ItemStack;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.ModDamageTypeKeys;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.lodestone.helpers.DamageTypeHelper;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.helpers.SoundHelper;
import team.lodestar.lodestone.systems.enchanting.*;

import static team.lodestar.enchmod.common.network.effects.WhirlwindParticleEffect.WhirlwindParticleEffectData.DEFAULT;

public class WhirlwindHandler {

    public static void chargeWhirlwind(LivingEntity attacker, int hitThreshold) {
        attacker.getData(ModAttachmentTypes.WHIRLWIND_DATA.get()).incrementCharges(hitThreshold);
    }

    public static void tryTriggerWhirlwind(ServerLevel level, ItemStack weapon, LivingEntity attacker, float size, float power) {
        if (!attacker.hasData(ModAttachmentTypes.WHIRLWIND_DATA)) {
            return;
        }
        var data = attacker.getData(ModAttachmentTypes.WHIRLWIND_DATA.get());
        if (data.consumeWhirlwindCharges()) {
            triggerWhirlwind(level, weapon, attacker, size, power, false);
        }
    }

    public static void triggerWhirlwind(ServerLevel level, ItemStack weapon, LivingEntity attacker, float radius, float power, boolean isSomersault) {
        boolean hasForwardStrike = ForwardStrikeHandler.hasForwardStrike(level, weapon);
        dealWhirlwindDamage(level, attacker, weapon, radius, power, hasForwardStrike, isSomersault);
        spawnWhirlwindParticle(level, attacker, radius, hasForwardStrike);
        float pitch = RandomHelper.randomBetween(attacker.getRandom(), 1.5f, 1.75f);
        SoundHelper.playSound(attacker, ModSoundEvents.WHIRLWIND.get(), 1f, pitch);
    }

    public static void dealWhirlwindDamage(ServerLevel level, LivingEntity attacker, ItemStack weapon, float radius, float power, boolean hasForwardStrike, boolean isSomersault) {
        var area = attacker.getBoundingBox().inflate(radius, 0.75f, radius);
        if (hasForwardStrike) {
            area = area.move(attacker.getLookAngle().scale(4f));
        }
        if (isSomersault) {
            area = area.inflate(0, radius, 0);
        }
        float damage = LodestoneEnchantmentValueEffectHelper.getAccurateAttackDamage(attacker, weapon) * power;
        for (Entity otherTarget : level.getEntities(attacker, area, t -> isValidTarget(attacker, t))) {
            if (otherTarget instanceof LivingEntity living && living.isDeadOrDying()) {
                continue;
            }
            //TODO: implement line of sight checks
            var damageSource = DamageTypeHelper.create(level, ModDamageTypeKeys.WHIRLWIND, attacker);
            otherTarget.invulnerableTime = 0;
            otherTarget.hurt(damageSource, damage);
        }
    }

    public static void spawnWhirlwindParticle(ServerLevel level, LivingEntity attacker, float power, boolean hasForwardStrike) {
        var builder = ModParticleEffectTypes.WHIRLWIND.createEffect()
                .customData(DEFAULT.withRadius(power).withEntity(attacker.getId()))
                .originatesFrom(attacker)
                .aimedAt(attacker.getLookAngle());
        if (hasForwardStrike) {
            builder.forwardOffset(2.5f);
        }
        builder.spawn(level);
    }

    protected static boolean isValidTarget(LivingEntity attacker, Entity target) {
        if (target instanceof TamableAnimal tamableAnimal) {
            if (tamableAnimal.isTame()) {
                return false;
            }
            if (tamableAnimal.hasCustomName()) {
                return false;
            }
        }
        if (target instanceof LivingEntity living && living.isDeadOrDying()) {
            return false;
        }
        if (!target.canBeHitByProjectile()) {
            return false;
        } else {
            return target != attacker && !attacker.isPassengerOfSameVehicle(target);
        }
    }
}
