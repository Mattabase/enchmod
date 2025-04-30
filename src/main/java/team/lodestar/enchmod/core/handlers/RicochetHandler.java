package team.lodestar.enchmod.core.handlers;

import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.apache.commons.lang3.mutable.MutableFloat;
import team.lodestar.enchmod.common.data.attachment.RicochetArrowData;
import team.lodestar.enchmod.common.network.SyncRicochetArrowDataPayload;
import team.lodestar.enchmod.effects.networked.RecoilPulseParticleEffect;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.ModEnchantmentEffects;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;

import java.awt.*;

public class RicochetHandler {

    public static void syncRicochetArrowData(Projectile projectile) {
        if (projectile.hasData(ModAttachmentTypes.RICOCHET_ARROW_DATA)) {
            RicochetArrowData data = projectile.getData(ModAttachmentTypes.RICOCHET_ARROW_DATA);
            if (data.isDirty()) {
                PacketDistributor.sendToPlayersTrackingEntity(projectile, new SyncRicochetArrowDataPayload(projectile.getId(), data));
                data.setDirty(false);
            }
        }
    }

    public static void handleRicochet(ProjectileImpactEvent event) {
        HitResult hitResult = event.getRayTraceResult();
        if (event.getRayTraceResult().getType() == HitResult.Type.BLOCK && hitResult instanceof BlockHitResult blockHitResult) {
            Projectile projectile = event.getProjectile();
            if (projectile.hasData(ModAttachmentTypes.RICOCHET_ARROW_DATA)) {
                RicochetArrowData arrowData = projectile.getData(ModAttachmentTypes.RICOCHET_ARROW_DATA);
                if (arrowData.canRicochet()) {
                    Direction dir = blockHitResult.getDirection();
                    Vec3 vel = projectile.getDeltaMovement();

                    if (dir.getStepX() != 0) {
                        vel = new Vec3(-vel.x, vel.y, vel.z);
                    } else if (dir.getStepY() != 0) {
                        vel = new Vec3(vel.x, -vel.y, vel.z);
                    } else if (dir.getStepZ() != 0) {
                        vel = new Vec3(vel.x, vel.y, -vel.z);
                    }

                    arrowData.addRicochet();
                    projectile.setPos(blockHitResult.getLocation());
                    projectile.setDeltaMovement(vel);
                    event.setCanceled(true);
                }
            }
        }
    }
}
