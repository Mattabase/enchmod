package team.lodestar.enchmod.events;

import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ArrowLooseEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEnchantItemEvent;
import net.neoforged.neoforge.event.entity.player.SweepAttackEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.data.attachment.RicochetArrowData;
import team.lodestar.enchmod.core.handlers.*;
import team.lodestar.enchmod.core.listeners.*;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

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
            OnShootHandler.onShootItem(serverLevel, event.getBow(), event.getEntity(), (item) -> {});
            if (!(event.getBow().getItem() instanceof BowItem) || event.getCharge() >= 18) {
                RecoilHandler.applyRecoil(serverLevel, event.getBow(), event.getEntity());
            }
        }
    }

    @SubscribeEvent
    public static void entityJoin(EntityTickEvent.Post event) {
        if (!event.getEntity().level().isClientSide()) {
            if (event.getEntity() instanceof Projectile projectile) {
                RicochetHandler.syncRicochetArrowData(projectile);
            }
        }
    }

    @SubscribeEvent
    public static void projectileImpact(ProjectileImpactEvent event) {
        RicochetHandler.handleRicochet(event);
    }

    @SubscribeEvent
    public static void playerTick(LivingDamageEvent.Pre event) {
        if (event.getSource().getDirectEntity() instanceof Projectile projectile) {
            RicochetArrowData data = projectile.getData(ModAttachmentTypes.RICOCHET_ARROW_DATA);
            int ricochets = data.getRicochets();
            if (ricochets > 0) {
                float baseDamage = event.getOriginalDamage();
                float flatBoost = Math.min(ricochets, 2);
                float percentageBoost = Math.max(ricochets - 2, 0) * 0.1f;
                float damage = baseDamage + flatBoost + (baseDamage * percentageBoost);
                event.setNewDamage(damage);
            }
        }
    }
}