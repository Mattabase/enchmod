package team.lodestar.enchmod.events;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.ArrowLooseEvent;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEnchantItemEvent;
import net.neoforged.neoforge.event.entity.player.SweepAttackEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.registries.ModifyRegistriesEvent;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.data.attachment.MarathonData;
import team.lodestar.enchmod.common.effect.CloakedEffect;
import team.lodestar.enchmod.common.effect.stun.StunnedEffect;
import team.lodestar.enchmod.common.entity.SoftAndWetBubble;
import team.lodestar.enchmod.common.network.payloads.SyncReloadListenerDataPayload;
import team.lodestar.enchmod.core.handlers.*;
import team.lodestar.enchmod.core.handlers.aspect.AspectHandler;
import team.lodestar.enchmod.core.handlers.enchantment.EnchantmentComponentHandler;
import team.lodestar.enchmod.core.handlers.enchantment.EnchantmentLookupHandler;
import team.lodestar.enchmod.core.listeners.*;
import team.lodestar.enchmod.core.listeners.value_display.EnchantmentAttributeDisplayDataReloadListener;
import team.lodestar.enchmod.core.listeners.value_display.EnchantmentEntityEffectDisplayDataReloadListener;
import team.lodestar.enchmod.core.listeners.value_display.EnchantmentValueComponentDisplayDataReloadListener;
import team.lodestar.enchmod.registry.ModRegistryChanges;

@EventBusSubscriber(modid = EnchMod.MODID)
public class GameEvents {

    @SubscribeEvent
    public static void modifyRegistries(ModifyRegistriesEvent event) {
        ModRegistryChanges.modifyRegistries(event);
    }

    @SubscribeEvent
    public static void syncListeners(OnDatapackSyncEvent event) {
        event.getRelevantPlayers().forEach(p -> {
            if (!p.connection.getConnection().isMemoryConnection()) {
                p.connection.send(new SyncReloadListenerDataPayload());
            }
        });
    }

    @SubscribeEvent
    public static void registerListeners(AddReloadListenerEvent event) {
        EnchantmentBoonDataReloadListener.register(event);
        EnchantmentBrickDataReloadListener.register(event);
        EnchantmentCategoryDataReloadListener.register(event);
        EnchantmentConversionDataReloadListener.register(event);
        EnchantmentAttributeDisplayDataReloadListener.register(event);
        EnchantmentEntityEffectDisplayDataReloadListener.register(event);
        EnchantmentValueComponentDisplayDataReloadListener.register(event);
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
    public static void shieldBlock(LivingShieldBlockEvent event) {
        EnchantmentComponentHandler.handleShieldBlock(event);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void getEnchantLevel(GetEnchantmentLevelEvent event) {
        EnchantmentLookupHandler.enchantmentInfoRequested(event);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void enchantItem(PlayerEnchantItemEvent event) {
        EnchantmentLookupHandler.redirectEnchantmentInfo(event);
    }

    @SubscribeEvent
    public static void blockPlacedByEntity(BlockEvent.EntityPlaceEvent event) {
        EnchantmentLookupHandler.processBookshelfPlacement(event);
    }

    @SubscribeEvent
    public static void criticalHit(CriticalHitEvent event) {
        FrenzyHandler.enableSprintCrit(event);
        SomersaultHandler.enableSomersaultCrit(event);
    }

    @SubscribeEvent
    public static void arrowLoose(ArrowLooseEvent event) {
        RecoilHandler.handleRecoil(event);
        EnchantmentComponentHandler.handleArrowLoose(event);
    }

    @SubscribeEvent
    public static void itemUseTick(LivingEntityUseItemEvent.Tick event) {
        OverdrawHandler.tickOverdraw(event);
    }

    @SubscribeEvent
    public static void entityTick(EntityTickEvent.Post event) {
        Entity entity = event.getEntity();
        if (entity instanceof LivingEntity living) {
            StunnedEffect.tickStun(living);
            MarathonData.tickMarathon(living);
            SuplexHandler.handleSuplex(living);
            HeadStomperHandler.updateSquish(living);
            SomersaultHandler.handleSomersault(living);
            VectorReadingHandler.handleDragonsDreamIndicator(living);
        }
        if (entity.level() instanceof ServerLevel serverLevel) {
            if (entity instanceof LivingEntity living) {
                PetrifyingGazeHandler.handleGaze(serverLevel, living);
                BombArrowsHandler.tickBombAttachments(serverLevel, living);
                MagicBarrierHandler.tickMagicBarrier(serverLevel, living);
                SafetyShellHandler.tickSafetyShell(serverLevel, living);
            }
            GrowthHandler.countGrowth(serverLevel, entity);
            BubbleTrailHandler.tickBubbleTrail(serverLevel, entity);
            if (entity instanceof AbstractArrow arrow) {
                AcidRainHandler.countAcidRain(serverLevel, arrow);
                BombArrowsHandler.tickBombArrows(serverLevel, arrow);
                BubbleArrowsHandler.tickBubbleArrows(serverLevel, arrow);
            }
        }
    }

    @SubscribeEvent
    public static void livingDamage(LivingDamageEvent.Post event) {
        if (event.getEntity().level() instanceof ServerLevel level) {
            EnchantmentComponentHandler.handleArrowDamage(event, level);

            BombArrowsHandler.applyBombAttachment(event, level);

            AspectHandler.triggerAspects(event, level);

            CloakedEffect.removeCloak(event, level);
            ThornsHandler.spawnParticle(event, level);
            VectorReadingHandler.handleDragonsDreamDamage(event, level);
        }
    }

    @SubscribeEvent
    public static void livingDamage(LivingDamageEvent.Pre event) {
        GrowthHandler.handleGrowthDamage(event);
        InfinityHandler.handleInfinityDamage(event);
        RicochetHandler.handleRicochetDamage(event);
        MagicBarrierHandler.handleDamageReduction(event);
    }

    @SubscribeEvent
    public static void livingIncomingDamage(LivingIncomingDamageEvent event) {
        InvulnerabilityTicksHandler.handleInvulnerabilityTicks(event);
    }

    @SubscribeEvent
    public static void livingJump(LivingEvent.LivingJumpEvent event) {
        PullHopHandler.triggerPullHop(event);
    }

    @SubscribeEvent
    public static void livingDeath(LivingDeathEvent event) {
        EnchantmentComponentHandler.handleKill(event);
        SafetyShellHandler.handleDamageReduction(event);
    }

    @SubscribeEvent
    public static void breakBlock(BlockEvent.BreakEvent event) {
        EnchantmentComponentHandler.handleBreakBlock(event);
    }

    @SubscribeEvent
    public static void blockDrops(BlockDropsEvent event) {
        EnchantmentComponentHandler.handleBlockDrops(event);
    }

    @SubscribeEvent
    public static void livingDrops(LivingDropsEvent event) {
        EnchantmentComponentHandler.handleMobDrops(event);
    }
}