package team.lodestar.enchmod.core.handlers;

import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import team.lodestar.enchmod.common.network.effects.RicochetBounceParticleEffect;
import team.lodestar.enchmod.core.handlers.enchantment.EnchantmentComponentHandler;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.enchmod.registry.ModSoundEvents;

import team.lodestar.lodestone.helpers.SoundHelper;
import team.lodestar.lodestone.modules.core.easing.*;

import java.awt.*;

public class RicochetHandler {

    public static final Color RICOCHET_COLOR = new Color(0, 219, 208);

    public static void handleRicochet(Projectile projectile) {
        var level = projectile.level();
        if (projectile.hasData(ModAttachmentTypes.COMMON_PROJECTILE_DATA)) {
            var data = projectile.getData(ModAttachmentTypes.COMMON_PROJECTILE_DATA);
            var ricochetData = data.ricochetData;
            if (ricochetData == null) {
                return;
            }
            HitResult hitResult = getHitResult(projectile);
            while (ricochetData.canRicochet() && hitResult.getType() == HitResult.Type.BLOCK && hitResult instanceof BlockHitResult blockHitResult) {
                ricochetData.bounces++;
                if (projectile instanceof AbstractArrow arrow) {
                    EnchantmentComponentHandler.handleBlockImpact(arrow, arrow.firedFromWeapon);
                }

                Direction dir = blockHitResult.getDirection();
                Vec3 vel = projectile.getDeltaMovement();


                if (dir.getStepX() != 0) {
                    vel = new Vec3(-vel.x, vel.y, vel.z);
                } else if (dir.getStepY() != 0) {
                    vel = new Vec3(vel.x, -vel.y, vel.z);
                } else if (dir.getStepZ() != 0) {
                    vel = new Vec3(vel.x, vel.y, -vel.z);
                }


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
                    if (projectile instanceof AbstractArrow arrow) {
                        BubbleArrowsHandler.trySpawnBubble(serverLevel, arrow, true, false);
                    }
                    float pitch = Easing.SINE_IN_OUT.asWeighedRandom(projectile.getRandom(), 0.9f, 1.1f) + ricochetData.bounces / (float)ricochetData.limit;
                    SoundHelper.playSound(projectile, ModSoundEvents.RICOCHET_BOUNCE.get(), 1.5f, pitch);
                    var color = InfinityHandler.isInfinityProjectile(projectile) ? InfinityHandler.INFINITY_COLOR : RicochetHandler.RICOCHET_COLOR;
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

    //TODO: Convert this into an enchantment effect
    public static void handleRicochetDamage(LivingDamageEvent.Pre event) {
        if (event.getSource().getDirectEntity() instanceof Projectile projectile) {
            if (projectile.hasData(ModAttachmentTypes.COMMON_PROJECTILE_DATA)) {
                var data = projectile.getData(ModAttachmentTypes.COMMON_PROJECTILE_DATA);
                var ricochetData = data.ricochetData;
                if (ricochetData == null) {
                    return;
                }
                if (ricochetData.bounces > 0) {
                    event.setNewDamage(event.getNewDamage() + ricochetData.bounces * ricochetData.damage);
                }
            }
        }
    }
}
