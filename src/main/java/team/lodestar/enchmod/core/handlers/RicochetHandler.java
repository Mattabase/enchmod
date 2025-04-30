package team.lodestar.enchmod.core.handlers;

import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import team.lodestar.enchmod.common.data.attachment.RicochetArrowData;
import team.lodestar.enchmod.common.network.SyncRicochetArrowDataPayload;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.client.ModParticleTypes;
import team.lodestar.lodestone.systems.easing.Easing;
import team.lodestar.lodestone.systems.particle.SimpleParticleOptions;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;
import team.lodestar.lodestone.systems.particle.world.behaviors.DirectionalParticleBehavior;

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
                    Vec3 loc = blockHitResult.getLocation();
                    projectile.setPos(loc);
                    projectile.setDeltaMovement(vel);
                    event.setCanceled(true);

                    if (event.getEntity().level().isClientSide()) {
                        event.getEntity().level().playLocalSound(loc.x(), loc.y(), loc.z(), SoundEvents.ENDER_EYE_DEATH, event.getEntity().getSoundSource(), 1.0F, 1.0f + arrowData.getRicochetPercent(), false);
                        spawnParticle(event.getEntity().level(), loc, dir);
                    }
                }
            }
        }
    }

    public static void spawnParticle(Level level, Vec3 pos, Direction dir) {
        Vec3 vecDir = new Vec3(dir.getStepX(), dir.getStepY(), dir.getStepZ());
        pos = pos.add(vecDir.scale(0.01f));
        WorldParticleBuilder.create(ModParticleTypes.RICOCHET_IMPACT)
                .setRenderType(LodestoneWorldParticleRenderType.LUMITRANSPARENT)
                .setColorData(ColorParticleData.create(new Color(0.0f, 1.0f, 0.5f)).build())
                .setLifetime(5)
                .enableNoClip()
                .enableForcedSpawn()
                .setScaleData(GenericParticleData.create(0.5f).build())
                .setTransparencyData(GenericParticleData.create(0.75f, 0.25f).setEasing(Easing.QUAD_IN).build())
                .setBehavior(DirectionalParticleBehavior.directional(vecDir))
                .setSpritePicker(SimpleParticleOptions.ParticleSpritePicker.WITH_AGE)
                .spawn(level, pos.x(), pos.y(), pos.z());
    }
}
