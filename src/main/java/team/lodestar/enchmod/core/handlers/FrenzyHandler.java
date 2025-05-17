package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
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
}
