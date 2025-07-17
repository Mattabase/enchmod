package team.lodestar.enchmod.events;

import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.*;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import team.lodestar.enchmod.common.effect.*;
import team.lodestar.enchmod.common.enchanting.effects.SlotBasedEnchantmentAttributeEffect;
import team.lodestar.enchmod.core.event.NewPlayerEnchantItemEvent;
import team.lodestar.enchmod.core.handlers.*;
import team.lodestar.enchmod.core.listeners.*;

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
        ThornsHandler.spawnParticle(event);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void getEnchantLevel(GetEnchantmentLevelEvent event) {
        EnchantmentLookupHandler.enchantmentInfoRequested(event);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void enchantItem(PlayerEnchantItemEvent event) {
        EnchantmentLookupHandler.redirectEnchantmentInfo(event);
    }

    //TODO: This event still needs to be ran somewhere where we apply runes
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void enchantItem(NewPlayerEnchantItemEvent event) {
        WindUpHandler.enchantItem(event);
    }

    @SubscribeEvent
    public static void blockPlacedByEntity(BlockEvent.EntityPlaceEvent event) {
        EnchantmentLookupHandler.processBookshelfPlacement(event);
    }

    @SubscribeEvent
    public static void criticalHit(CriticalHitEvent event) {
        FrenzyHandler.enableSprintCrit(event);
        EnchantmentComponentHandler.handleCrit(event);
    }

    @SubscribeEvent
    public static void modifyEating(LivingEntityUseItemEvent.Start event) {
        QuickEaterHandler.modifyEating(event);
    }

    @SubscribeEvent
    public static void arrowLoose(ArrowLooseEvent event) {
        EnchantmentComponentHandler.handleArrowLoose(event);
        RecoilHandler.handleRecoil(event);
    }

    @SubscribeEvent
    public static void entityTick(EntityTickEvent.Post event) {
        RicochetHandler.syncRicochet(event);
        StunnedEffect.tickStun(event);
    }

    @SubscribeEvent
    public static void livingDamage(LivingDamageEvent.Pre event) {
        RicochetHandler.handleRicochetDamage(event);
        InfinityHandler.handleInfinityDamage(event);
        GrudgeHandler.handleGrudgeDamage(event);
        EnchantmentComponentHandler.handleArrowCrit(event);
    }
    @SubscribeEvent
    public static void livingDeath(LivingDeathEvent event) {
        EnchantmentComponentHandler.handleKill(event);
    }
    @SubscribeEvent
    public static void breakBlock(BlockEvent.BreakEvent event) {
        WindUpHandler.handleBreakBlock(event);
    }

    @SubscribeEvent
    public static void blockDrops(BlockDropsEvent event) {
        EnchantmentComponentHandler.handleBlockDrops(event);
    }

    @SubscribeEvent
    public static void livingDrops(LivingDropsEvent event) {
        EnchantmentComponentHandler.handleMobDrops(event);
    }

    @SubscribeEvent
    public static void livingVisibility(LivingEvent.LivingVisibilityEvent event) {
        StealthHandler.handleStealth(event);
    }
}