package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.data.attachment.SpinAttackData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;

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
