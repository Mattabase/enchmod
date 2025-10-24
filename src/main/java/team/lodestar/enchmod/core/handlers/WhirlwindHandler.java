package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import team.lodestar.enchmod.common.enchanting.helper.EnchantmentValueEffectHelper;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.ModDamageTypeKeys;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.lodestone.helpers.DamageTypeHelper;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.helpers.SoundHelper;

import static team.lodestar.enchmod.common.network.effects.WhirlwindParticleEffect.WhirlwindParticleEffectData.DEFAULT;

public class WhirlwindHandler {

    public static void handleWhirlwind(ServerLevel level, ItemStack weapon, LivingEntity attacker, float size, float power) {
        var data = attacker.getData(ModAttachmentTypes.WHIRLWIND_DATA.get());
        if (data.incrementCharges()) {
            boolean hasForwardStrike = ForwardStrikeHandler.hasForwardStrike(level, weapon);
            doWhirlwind(level, attacker, weapon, size, power, hasForwardStrike);
            spawnParticle(level, attacker, size, hasForwardStrike);
            float pitch = RandomHelper.randomBetween(attacker.getRandom(), 1.5f, 1.75f);
            SoundHelper.playSound(attacker, ModSoundEvents.WHIRLWIND.get(), 1f, pitch);
        }
    }

    public static void doWhirlwind(ServerLevel level, LivingEntity attacker, ItemStack weapon, float size, float power, boolean hasForwardStrike) {
        var area = attacker.getBoundingBox().inflate(size, 0.75f, size);
        if (hasForwardStrike) {
            area = area.move(attacker.getLookAngle().scale(4f));
        }
        float damage = EnchantmentValueEffectHelper.getAccurateAttackDamage(attacker, weapon) * power;
        for (Entity otherTarget : level.getEntities(attacker, area, t -> whirlwindCanHitEntity(attacker, t))) {
            //TODO: implement line of sight checks
            var damageSource = DamageTypeHelper.create(level, ModDamageTypeKeys.WHIRLWIND, attacker);
            otherTarget.invulnerableTime = 0;
            otherTarget.hurt(damageSource, damage);
        }
    }

    public static void spawnParticle(ServerLevel level, LivingEntity attacker, float power, boolean hasForwardStrike) {
        var data = DEFAULT.withPower(power);
        var builder = ModParticleEffectTypes.WHIRLWIND.createEffect()
                .customData(DEFAULT.withPower(power).withEntity(attacker.getId()))
                .originatesFrom(attacker)
                .aimedAt(attacker.getLookAngle());
        if (hasForwardStrike) {
            builder.forwardOffset(2.5f);
        }
        builder.customData(data).spawn(level);
    }

    protected static boolean whirlwindCanHitEntity(LivingEntity attacker, Entity pTarget) {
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
