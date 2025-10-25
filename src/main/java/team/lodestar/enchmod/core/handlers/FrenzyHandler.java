package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.event.entity.player.*;
import net.neoforged.neoforge.network.*;
import team.lodestar.enchmod.common.enchanting.helper.EnchantmentEffectCommonsHelper;
import team.lodestar.enchmod.common.network.payloads.crit.FrenzyCritParticleDataPayload;
import team.lodestar.enchmod.registry.enchant.*;

public class FrenzyHandler {

    public static boolean replaceCritParticle(ServerPlayer player, Entity target) {
        final ItemStack weaponItem = player.getMainHandItem();
        if (ModEnchantmentKeys.hasEnchantment(player.level(), ModEnchantmentKeys.FRENZY, weaponItem)) {
            PacketDistributor.sendToPlayersTrackingEntity(target, new FrenzyCritParticleDataPayload(target));
            return true;
        }
        return false;
    }

    public static void enableSprintCrit(CriticalHitEvent event) {
        var attacker = event.getEntity();
        var target = event.getTarget();
        //Copied from Player#attack, has all the same checks except for the !isSprinting check
        var weaponItem = attacker.getMainHandItem();
        if (ModEnchantmentKeys.hasEnchantment(attacker.level(), ModEnchantmentKeys.FRENZY, weaponItem)) {
            boolean canCrit = EnchantmentEffectCommonsHelper.isChargedAttack(attacker)
                    && attacker.fallDistance > 0.0F
                    && !attacker.onGround()
                    && !attacker.onClimbable()
                    && !attacker.isInWater()
                    && !attacker.hasEffect(MobEffects.BLINDNESS)
                    && !attacker.isPassenger()
                    && target instanceof LivingEntity;
            if (!event.isCriticalHit()) {
                event.setCriticalHit(canCrit);
            }
        }
    }
}
