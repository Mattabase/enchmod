package team.lodestar.enchmod.events;

import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FriendlyByteBufUtil;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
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
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.connection.ConnectionType;
import net.neoforged.neoforge.network.payload.SyncAttachmentsPayload;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.data.attachment.MarathonData;
import team.lodestar.enchmod.common.effect.CloakedEffect;
import team.lodestar.enchmod.common.effect.stun.StunnedEffect;
import team.lodestar.enchmod.common.network.payloads.EnchantmentTableConfirmMoveBrickPayload;
import team.lodestar.enchmod.common.network.payloads.SyncReloadListenerDataPayload;
import team.lodestar.enchmod.core.handlers.*;
import team.lodestar.enchmod.core.handlers.aspect.FireAspectHandler;
import team.lodestar.enchmod.core.handlers.enchantment.EnchantmentComponentHandler;
import team.lodestar.enchmod.core.handlers.enchantment.EnchantmentLookupHandler;
import team.lodestar.enchmod.core.listeners.*;

import java.util.List;
import java.util.stream.Stream;

@EventBusSubscriber()
public class GameEvents {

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
        EnchantmentModifierDisplayDataReloadListener.register(event);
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
        StunnedEffect.tickStun(event);
        GrowthHandler.countGrowth(event);
        SuplexHandler.handleSuplex(event);
        AcidRainHandler.countAcidRain(event);
        MarathonData.decrementMarathon(event);
        PetrifyingGazeHandler.handleGaze(event);
        SomersaultHandler.handleSomersault(event);
        BubbleTrailHandler.tickBubbleTrail(event);
        HeadStomperHandler.handleHeadStomper(event);
        BubbleArrowsHandler.tickBubbleArrows(event);
        VectorReadingHandler.handleDragonsDreamIndicator(event);
    }

    @SubscribeEvent
    public static void livingIncomingDamage(LivingIncomingDamageEvent event) {
        InvulnerabilityTicksHandler.handleInvulnerabilityTicks(event);
    }

    @SubscribeEvent
    public static void livingDamage(LivingDamageEvent.Pre event) {
        GrowthHandler.handleGrowthDamage(event);
        InfinityHandler.handleInfinityDamage(event);
        RicochetHandler.handleRicochetDamage(event);
    }

    @SubscribeEvent
    public static void livingDamage(LivingDamageEvent.Post event) {
        ThornsHandler.spawnParticle(event);
        FireAspectHandler.triggerFireAspect(event);
        EnchantmentComponentHandler.handleArrowDamage(event);
        VectorReadingHandler.handleDragonsDreamDamage(event);
        CloakedEffect.removeCloak(event);
    }

    @SubscribeEvent
    public static void livingJump(LivingEvent.LivingJumpEvent event) {
        PullHopHandler.triggerPullHop(event);
    }

    @SubscribeEvent
    public static void livingDeath(LivingDeathEvent event) {
        EnchantmentComponentHandler.handleKill(event);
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