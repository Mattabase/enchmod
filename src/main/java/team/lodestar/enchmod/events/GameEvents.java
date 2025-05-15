package team.lodestar.enchmod.events;

import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;
import net.neoforged.neoforge.event.entity.*;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.ArrowLooseEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEnchantItemEvent;
import net.neoforged.neoforge.event.entity.player.SweepAttackEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import team.lodestar.enchmod.common.enchanting.effects.SlotBasedEnchantmentAttributeEffect;
import team.lodestar.enchmod.core.handlers.*;
import team.lodestar.enchmod.core.listeners.*;
import team.lodestar.enchmod.common.enchanting.components.DropSpawnedComponent;
import team.lodestar.enchmod.common.enchanting.components.OnShootComponent;

@EventBusSubscriber(bus = EventBusSubscriber.Bus.GAME)
public class GameEvents {

    @SubscribeEvent
    public static void modifyAttributes(ItemAttributeModifierEvent event) {
        SlotBasedEnchantmentAttributeEffect.modifyAttributes(event);
    }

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
    public static void getProjectile(LivingGetProjectileEvent event) {
        InfinityHandler.getProjectile(event);
    }

    @SubscribeEvent
    public static void postDamage(LivingDamageEvent.Post event) {
        ForwardStrikeHandler.spawnParticle(event);
        ThornsHandler.spawnParticle(event);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void getEnchantLevel(GetEnchantmentLevelEvent event) {
        EnchantmentLookupHandler.enchantmentInfoRequested(event);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void enchantItemEvent(PlayerEnchantItemEvent event) {
        EnchantmentLookupHandler.redirectEnchantmentInfo(event);
    }

    @SubscribeEvent
    public static void blockPlacedByEntity(BlockEvent.EntityPlaceEvent event) {
        EnchantmentLookupHandler.processBookshelfPlacement(event);
    }

    @SubscribeEvent
    public static void arrowLoose(ArrowLooseEvent event) {
        OnShootComponent.handleOnShoot(event);
        RecoilHandler.handleRecoil(event);
    }

    @SubscribeEvent
    public static void entityTick(EntityTickEvent.Post event) {
        RicochetHandler.syncRicochet(event);
    }

    @SubscribeEvent
    public static void projectileImpact(ProjectileImpactEvent event) {
        RicochetHandler.handleRicochet(event);
    }

    @SubscribeEvent
    public static void livingDamage(LivingDamageEvent.Pre event) {
        RicochetHandler.handleRicochetDamage(event);
        InfinityHandler.handleInfinityDamage(event);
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