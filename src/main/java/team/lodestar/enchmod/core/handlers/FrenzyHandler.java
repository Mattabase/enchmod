package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.event.entity.player.*;
import net.neoforged.neoforge.network.*;
import team.lodestar.enchmod.common.network.payloads.*;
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
        Player entity = event.getEntity();
        Entity target = event.getTarget();
        //Copied from Player#attack, has all the same checks except for the !isSprinting check
        final ItemStack weaponItem = entity.getMainHandItem();
        if (ModEnchantmentKeys.hasEnchantment(entity.level(), ModEnchantmentKeys.FRENZY, weaponItem)) {
            boolean canCrit = entity.getAttackStrengthScale(0) > 0.9f
                    && entity.fallDistance > 0.0F
                    && !entity.onGround()
                    && !entity.onClimbable()
                    && !entity.isInWater()
                    && !entity.hasEffect(MobEffects.BLINDNESS)
                    && !entity.isPassenger()
                    && target instanceof LivingEntity;
            if (!event.isCriticalHit()) {
                event.setCriticalHit(canCrit);
            }
        }
    }
}
