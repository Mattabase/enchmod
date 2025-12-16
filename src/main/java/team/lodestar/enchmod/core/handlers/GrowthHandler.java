package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import team.lodestar.enchmod.common.data.attachment.projectile.data.GrowthProjectileData;
import team.lodestar.enchmod.common.network.effects.GrowthParticleEffect;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.enchmod.registry.ModSoundEvents;

import java.awt.*;

public class GrowthHandler {

    public static final Color GROWTH_COLOR = new Color(0, 186, 2);

    public static void countGrowth(ServerLevel level, Projectile projectile) {
        if (projectile instanceof AbstractArrow arrow && arrow.inGround) return;
        if (!projectile.hasData(ModAttachmentTypes.COMMON_PROJECTILE_DATA)) return;

        var data = projectile.getData(ModAttachmentTypes.COMMON_PROJECTILE_DATA);
        GrowthProjectileData growthData = data.growthData;
        if (growthData == null) {
            return;
        }
        int counter = growthData.growthStacks;
        if (counter < growthData.limit) {
            var lastPos = new Vec3(projectile.xOld, projectile.yOld, projectile.zOld);
            var currentPos = projectile.position();
            double movedDistance = currentPos.distanceTo(lastPos);
            growthData.coveredDistance += movedDistance;
            double threshold = (counter + 0.5f) * growthData.interval;
            if (growthData.coveredDistance > threshold) {
                float pitch = 1 + counter / (float) growthData.limit;
                level.playSound(null, projectile, ModSoundEvents.GROWTH.get(), projectile.getSoundSource(),
                        3.0f, pitch);
                Color color = InfinityHandler.isInfinityProjectile(projectile) ? InfinityHandler.INFINITY_COLOR : GrowthHandler.GROWTH_COLOR;
                ModParticleEffectTypes.GROWTH.createEffect(projectile.position())
                        .customData(new GrowthParticleEffect.GrowthParticleEffectData(projectile.getDeltaMovement().normalize()))
                        .color(color)
                        .spawn(level);
                growthData.growthStacks++;
            }
        }
    }

    public static void handleGrowthDamage(LivingDamageEvent.Pre event) {
        if (!(event.getSource().getDirectEntity() instanceof Projectile projectile)) return;
        if (!projectile.hasData(ModAttachmentTypes.COMMON_PROJECTILE_DATA)) return;

        var data = projectile.getData(ModAttachmentTypes.COMMON_PROJECTILE_DATA);
        var growthData = data.growthData;
        if (growthData == null) {
            return;
        }
        int growthStacks = growthData.growthStacks;
        if (growthStacks > 0) {
            float baseDamage = event.getNewDamage();
            float damage = baseDamage + growthStacks * growthData.damage;
            event.setNewDamage(damage);
        }
    }
}
