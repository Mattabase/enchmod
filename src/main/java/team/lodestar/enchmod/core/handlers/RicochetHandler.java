package team.lodestar.enchmod.core.handlers;

import net.minecraft.core.Direction;
import net.minecraft.server.level.*;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import team.lodestar.enchmod.common.data.attachment.ProjectileRicochetData;
import team.lodestar.enchmod.common.network.payloads.SyncProjectileRicochetDataPayload;
import team.lodestar.enchmod.common.network.effects.*;
import team.lodestar.enchmod.registry.*;
import team.lodestar.lodestone.helpers.RandomHelper;

import java.awt.*;

public class RicochetHandler {

    public static final Color RICOCHET_COLOR = new Color(0, 219, 208);

    public static void syncRicochet(EntityTickEvent.Post event) {
        if (event.getEntity().level() instanceof ServerLevel) {
            if (event.getEntity() instanceof Projectile projectile) {
                if (projectile.hasData(ModAttachmentTypes.PROJECTILE_RICOCHET_DATA)) {
                    ProjectileRicochetData data = projectile.getData(ModAttachmentTypes.PROJECTILE_RICOCHET_DATA);
                    if (data.isDirty()) {
                        PacketDistributor.sendToPlayersTrackingEntity(projectile, new SyncProjectileRicochetDataPayload(projectile.getId(), data));
                        data.setDirty(false);
                    }
                }
            }
        }
    }

    public static boolean handleRicochet(Projectile projectile) {
        boolean ricochet = false;

        Level level = projectile.level();
        projectile.getDeltaMovement();
        if (projectile.hasData(ModAttachmentTypes.PROJECTILE_RICOCHET_DATA)) {
            ProjectileRicochetData arrowData = projectile.getData(ModAttachmentTypes.PROJECTILE_RICOCHET_DATA);

            HitResult hitResult = getHitResult(projectile);
            while (arrowData.canRicochet() && hitResult.getType() == HitResult.Type.BLOCK && hitResult instanceof BlockHitResult blockHitResult) {
                ricochet = true;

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

                if ((level instanceof ServerLevel serverLevel)) {
                    serverLevel.playSound(null, projectile, ModSoundEvents.RICOCHET_BOUNCE.get(), projectile.getSoundSource(), 1.5F, RandomHelper.randomBetween(projectile.getRandom(), 0.9f, 1.1f) + arrowData.getRicochetPercent());
                    Color color = InfinityHandler.isInfinityArrow(projectile) ? InfinityHandler.INFINITY_COLOR : RicochetHandler.RICOCHET_COLOR;
                    ModParticleEffectTypes.RICOCHET_BOUNCE.createEffect(loc)
                            .customData(new RicochetBounceParticleEffect.RicochetBounceParticleEffectData(dir))
                            .color(color)
                            .spawn(serverLevel);

                } else {
                    double d0 = vel.horizontalDistance();
                    projectile.setYRot((float) (Mth.atan2(vel.x, vel.z) * 180.0F / (float) Math.PI));
                    projectile.setXRot((float) (Mth.atan2(vel.y, d0) * 180.0F / (float) Math.PI));
                    projectile.yRotO = projectile.getYRot();
                    projectile.xRotO = projectile.getXRot();
                }

                hitResult = getHitResult(projectile);
            }
        }
        return ricochet;
    }

    private static HitResult getHitResult(Projectile projectile) {
        return projectile.level().clip(new ClipContext(projectile.position(), projectile.position().add(projectile.getDeltaMovement()), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, projectile));
    }

    public static void handleRicochetDamage(LivingDamageEvent.Pre event) {
        if (event.getSource().getDirectEntity() instanceof Projectile projectile) {
            ProjectileRicochetData data = projectile.getData(ModAttachmentTypes.PROJECTILE_RICOCHET_DATA);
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
