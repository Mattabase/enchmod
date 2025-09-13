package team.lodestar.enchmod.core.handlers;

import net.minecraft.core.Direction;
import net.minecraft.server.level.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import team.lodestar.enchmod.common.data.attachment.remove_these.ArrowRicochetData;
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
                    ArrowRicochetData data = projectile.getData(ModAttachmentTypes.PROJECTILE_RICOCHET_DATA);
                    if (data.isDirty()) {
                        PacketDistributor.sendToPlayersTrackingEntity(projectile, new SyncProjectileRicochetDataPayload(projectile.getId(), data));
                        data.setDirty(false);
                    }
                }
            }
        }
    }

    public static void handleRicochet(Projectile projectile) {

        var level = projectile.level();
        if (projectile.hasData(ModAttachmentTypes.PROJECTILE_RICOCHET_DATA)) {
            ArrowRicochetData arrowData = projectile.getData(ModAttachmentTypes.PROJECTILE_RICOCHET_DATA);

            HitResult hitResult = getHitResult(projectile);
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
                double push = 0.01;
                Vec3 newPos = loc.add(
                        dir.getStepX() * push,
                        dir.getStepY() * push,
                        dir.getStepZ() * push
                );
                projectile.setPos(newPos);
                projectile.setDeltaMovement(vel);

                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.playSound(null, projectile, ModSoundEvents.RICOCHET_BOUNCE.get(), projectile.getSoundSource(),
                            1.5F, RandomHelper.randomBetween(projectile.getRandom(), 0.9f, 1.1f) + arrowData.getRicochetPercent());
                    Color color = InfinityHandler.isInfinityArrow(projectile) ? InfinityHandler.INFINITY_COLOR : RicochetHandler.RICOCHET_COLOR;
                    ModParticleEffectTypes.RICOCHET_BOUNCE.createEffect(newPos)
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
    }


    private static HitResult getHitResult(Projectile projectile) {
        return projectile.level().clip(new ClipContext(projectile.position(), projectile.position().add(projectile.getDeltaMovement()), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, projectile));
    }

    public static void handleRicochetDamage(LivingDamageEvent.Pre event) {
        if (event.getSource().getDirectEntity() instanceof Projectile projectile) {
            ArrowRicochetData data = projectile.getData(ModAttachmentTypes.PROJECTILE_RICOCHET_DATA);
            int ricochets = data.getRicochets();
            if (ricochets > 0) {
                float baseDamage = event.getNewDamage();
                float flatBoost = Math.min(ricochets, 2);
                float percentageBoost = Math.max(ricochets - 2, 0) * 0.1f;
                float damage = (baseDamage + flatBoost) * (1.0f + percentageBoost);
                event.setNewDamage(damage);
            }
        }
    }
}
