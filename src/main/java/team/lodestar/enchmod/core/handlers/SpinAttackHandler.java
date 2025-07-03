package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.data.attachment.SpinAttackData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.helpers.SoundHelper;

import static team.lodestar.enchmod.common.network.effects.SpinAttackParticleEffect.SpinAttackParticleEffectData.DEFAULT;

public class SpinAttackHandler {
    public static void handleSpinAttack(ServerLevel level, LivingEntity entity, float power) {
        if (entity instanceof Player player) {
            if (player.getAttackStrengthScale(0.5F) <= 0.9F)
                return;
        }
        SpinAttackData data = entity.getData(ModAttachmentTypes.SPIN_ATTACK_DATA.get());
        if (data.incrementCharges()) {
            doSpinAttack(level, entity, power);
            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                    ModSoundEvents.SPIN_ATTACK.get(), entity.getSoundSource(), 1.0f,
                    RandomHelper.randomBetween(entity.getRandom(), 0.9f, 1.1f));
        }
    }

    public static void doSpinAttack(ServerLevel level, LivingEntity entity, float power) {
        spawnParticle(level, entity, power);
    }

    public static void spawnParticle(ServerLevel level, LivingEntity entity, float power) {
        ModParticleEffectTypes.SPIN_ATTACK.createEffect()
                .customData(DEFAULT.withPower(power))
                .originatesFrom(entity)
                .upwardOffset(0.25f)
                .aimedAt(entity.getLookAngle())
                .spawn(level);
    }
}
