package team.lodestar.enchmod.events;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.BowItem;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;
import net.neoforged.neoforge.event.entity.*;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDestroyBlockEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.ArrowLooseEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEnchantItemEvent;
import net.neoforged.neoforge.event.entity.player.SweepAttackEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import team.lodestar.enchmod.core.handlers.*;
import team.lodestar.enchmod.core.listeners.*;
import team.lodestar.enchmod.enchantment.effects.components.DropSpawnedComponent;
import team.lodestar.enchmod.enchantment.effects.components.OnShootComponent;

@EventBusSubscriber(bus = EventBusSubscriber.Bus.GAME)
public class GameEvents {

    @SubscribeEvent
    public static void registerListeners(AddReloadListenerEvent event) {
        EnchantmentBrickDataReloadListener.register(event);
        EnchantmentCategoryDataReloadListener.register(event);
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
    public static void entityJoinLevel(EntityJoinLevelEvent event) {
        BubblePreservationHandler.syncBubble(event);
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
        RecoilHandler.handleRecoil(event);
    }

    @SubscribeEvent
    public static void entityJoin(EntityTickEvent.Post event) {
        RicochetHandler.handleRicochetAttachment(event);
    }

    @SubscribeEvent
    public static void projectileImpact(ProjectileImpactEvent event) {
        RicochetHandler.handleRicochet(event);
    }

    @SubscribeEvent
    public static void livingDamage(LivingDamageEvent.Pre event) {
        RicochetHandler.handleRicochetDamage(event);
    }

    @SubscribeEvent
    public static void blockDrops(BlockDropsEvent event) {
        DropSpawnedComponent.handleBlockDropSpawn(event);
    }

    @SubscribeEvent
    public static void livingDeath(LivingDropsEvent event) {
        DropSpawnedComponent.handleMobDropSpawn(event);
    }
}