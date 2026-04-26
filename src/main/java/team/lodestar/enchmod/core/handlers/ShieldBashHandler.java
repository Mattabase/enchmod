package team.lodestar.enchmod.core.handlers;

import net.minecraft.nbt.ListTag;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import team.lodestar.enchmod.registry.ModDamageTypeKeys;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentEffects;
import team.lodestar.lodestone.helpers.DamageTypeHelper;

import team.lodestar.lodestone.helpers.SoundHelper;
import team.lodestar.lodestone.modules.core.easing.*;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public class ShieldBashHandler {

    public static List<LivingEntity> triggerShieldBash(ServerLevel level, LivingEntity shieldUser, float damage, float force, boolean hasVisual) {
        if (hasVisual) {
            ModParticleEffectTypes.SHIELD_BASH.createEffect()
                    .forwardOffset(1.4f)
                    .upwardOffset(-0.2f)
                    .originatesFrom(shieldUser)
                    .spawn(level);
        }
        float pitch = Easing.SINE_IN_OUT.asWeighedRandom(level.random, 0.9f, 1.1f);
        SoundHelper.playSound(shieldUser, ModSoundEvents.SHIELD_BASH.get(), shieldUser.getSoundSource(), 1.0f, pitch);

        var damageSource = DamageTypeHelper.create(level, ModDamageTypeKeys.SHIELD_BASH, shieldUser);

        var area = shieldUser.getBoundingBox()
                .inflate(1.5f, 1f, 1.5f)
                .move(shieldUser.getLookAngle().scale(2f));
        var targets = level.getEntitiesOfClass(LivingEntity.class, area, KnockbackHandler.knockbackPredicate(shieldUser));
        var needsVelocityUpdate = new AtomicBoolean();
        targets.forEach(target -> {
            target.hurt(damageSource, damage);
            var knockbackVelocity = KnockbackHandler.getAppliedKnockback(shieldUser, target, damageSource, force, 0.5f);
            if (knockbackVelocity.length() > 0.0) {
                target.push(knockbackVelocity);
            } else {
                var selfVelocity = KnockbackHandler.getAppliedKnockback(shieldUser, target, damageSource, force, 0.75f, true);
                shieldUser.push(selfVelocity.reverse());
                needsVelocityUpdate.set(true);
            }
        });
        if (targets.isEmpty()) {
            var selfVelocity = shieldUser.getLookAngle().scale(-0.25f * force);
            if (shieldUser.getDeltaMovement().length() < selfVelocity.length()) {
                shieldUser.setDeltaMovement(selfVelocity);
            } else {
                shieldUser.push(selfVelocity);
            }
            needsVelocityUpdate.set(true);
        }
        if (needsVelocityUpdate.get()) {
            if (shieldUser instanceof ServerPlayer serverPlayer) {
                serverPlayer.connection.send(new ClientboundSetEntityMotionPacket(serverPlayer));
            }
        }
        return targets;
    }
}
