package team.lodestar.enchmod.core.handlers;

import net.minecraft.core.Direction;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import team.lodestar.enchmod.common.data.attachment.RicochetArrowData;
import team.lodestar.enchmod.common.network.SyncRicochetArrowDataPayload;
import team.lodestar.enchmod.effects.networked.*;
import team.lodestar.enchmod.registry.*;
import team.lodestar.enchmod.registry.client.ModParticleTypes;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.systems.easing.Easing;
import team.lodestar.lodestone.systems.particle.SimpleParticleOptions;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;
import team.lodestar.lodestone.systems.particle.world.behaviors.DirectionalParticleBehavior;

import java.awt.*;

public class RicochetHandler {

    public static void handleRicochetAttachment(EntityTickEvent.Post event) {
        if (!event.getEntity().level().isClientSide()) {
            if (event.getEntity() instanceof Projectile projectile) {
                RicochetHandler.syncRicochetArrowData(projectile);
            }
        }
    }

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
        Projectile projectile = event.getProjectile();
        if (projectile.hasData(ModAttachmentTypes.RICOCHET_ARROW_DATA)) {
            RicochetArrowData arrowData = projectile.getData(ModAttachmentTypes.RICOCHET_ARROW_DATA);

            HitResult hitResult = event.getRayTraceResult();
            while (arrowData.canRicochet() && hitResult.getType() == HitResult.Type.BLOCK && hitResult instanceof BlockHitResult blockHitResult) {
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
                Vec3 loc = blockHitResult.getLocation();
                projectile.setPos(loc);
                projectile.setDeltaMovement(vel);
                event.setCanceled(true);

                if ((projectile.level() instanceof ServerLevel level)) {
                    level.playSound(null, projectile, ModSoundEvents.RICOCHET_BOUNCE.get(), projectile.getSoundSource(), 1.5F, RandomHelper.randomBetween(projectile.getRandom(), 0.9f, 1.1f) + arrowData.getRicochetPercent());
                    ModParticleEffectTypes.RICOCHET_BOUNCE.createEffect(loc)
                            .customData(new RicochetBounceParticleEffect.RecoilRingParticleEffectData(dir))
                            .color(new Color(0.0f, 1.0f, 0.5f))
                            .spawn(level);

                }
                else {
                    double d0 = vel.horizontalDistance();
                    projectile.setYRot((float)(Mth.atan2(vel.x, vel.z) * 180.0F / (float)Math.PI));
                    projectile.setXRot((float)(Mth.atan2(vel.y, d0) * 180.0F / (float)Math.PI));
                    projectile.yRotO = projectile.getYRot();
                    projectile.xRotO = projectile.getXRot();
                }

                hitResult = projectile.level().clip(new ClipContext(projectile.position(), projectile.position().add(vel), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, projectile));
            }
        }
    }

    public static void handleRicochetDamage(LivingDamageEvent.Pre event) {
        if (event.getSource().getDirectEntity() instanceof Projectile projectile) {
            RicochetArrowData data = projectile.getData(ModAttachmentTypes.RICOCHET_ARROW_DATA);
            int ricochets = data.getRicochets();
            if (ricochets > 0) {
                float baseDamage = event.getOriginalDamage();
                float flatBoost = Math.min(ricochets, 2);
                float percentageBoost = Math.max(ricochets - 2, 0) * 0.1f;
                float damage = (baseDamage + flatBoost) * (1.0f + percentageBoost);
                event.setNewDamage(damage);
            }
        }
    }
}
