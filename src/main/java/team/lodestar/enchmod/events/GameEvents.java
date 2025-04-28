package team.lodestar.enchmod.events;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BowItem;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ArrowLooseEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEnchantItemEvent;
import net.neoforged.neoforge.event.entity.player.SweepAttackEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import team.lodestar.enchmod.core.handlers.EnchantmentLookupHandler;
import team.lodestar.enchmod.core.handlers.ForwardStrikeHandler;
import team.lodestar.enchmod.core.handlers.ThornsHandler;
import team.lodestar.enchmod.core.listeners.EnchantmentBrickDataReloadListener;
import team.lodestar.enchmod.enchantment.CustomEnchantmentHelper;

@EventBusSubscriber(bus = EventBusSubscriber.Bus.GAME)
public class GameEvents {

    @SubscribeEvent
    public static void registerListeners(AddReloadListenerEvent event) {
        EnchantmentBrickDataReloadListener.register(event);
    }

    @SubscribeEvent
    public static void sweepAttack(SweepAttackEvent event) {
        ForwardStrikeHandler.enableSweeping(event);
    }
    @SubscribeEvent
    public static void postDamage(LivingDamageEvent.Post event) {
        ForwardStrikeHandler.spawnParticle(event);
        ThornsHandler.spawnParticle(event);
    }

    @SubscribeEvent
    public static void getEnchantLevel(GetEnchantmentLevelEvent event) {
        EnchantmentLookupHandler.enchantmentInfoRequested(event);
    }
    @SubscribeEvent
    public static void enchantItemEvent(PlayerEnchantItemEvent event) {
        EnchantmentLookupHandler.redirectEnchantmentInfo(event);
    }

    @SubscribeEvent
    public static void blockPlacedByEntity(BlockEvent.EntityPlaceEvent event) {
        EnchantmentLookupHandler.processBookshelfPlacement(event);
    }

    @SubscribeEvent
    public static void arrowLoose(ArrowLooseEvent event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            CustomEnchantmentHelper.onShootItem(serverLevel, event.getBow(), event.getEntity(), (item) -> {});
            if (!(event.getBow().getItem() instanceof BowItem) || event.getCharge() >= 20) {
                CustomEnchantmentHelper.applyRecoil(serverLevel, event.getBow(), event.getEntity());
            }
        }
    }
}