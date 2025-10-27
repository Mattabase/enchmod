package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import team.lodestar.enchmod.common.data.attachment.projectile.ArrowProjectileData;
import team.lodestar.enchmod.common.network.effects.GrowthParticleEffect;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.enchmod.registry.ModSoundEvents;

import java.awt.*;

public class GrowthHandler {

    public static final Color GROWTH_COLOR = new Color(0, 186, 2);

    public static void countGrowth(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Projectile projectile)) return;
        if (!(projectile.level() instanceof ServerLevel level)) return;
        if (projectile instanceof AbstractArrow arrow && arrow.inGround) return;
        if (!projectile.hasData(ModAttachmentTypes.COMMON_PROJECTILE_DATA)) return;

        var data = projectile.getData(ModAttachmentTypes.COMMON_PROJECTILE_DATA);
        float growthDamage = data.growthDamageGain.getValue();
        float growthInterval = data.growthGainInterval.getValue();
        int growthLimit = Mth.floor(data.growthGainLimit.getValue());
        if (growthDamage <= 0 || growthLimit <= 0 || growthInterval <= 0) return;

        int counter = data.growthCounter;
        if (counter < growthLimit) {
            var lastPos = new Vec3(projectile.xOld, projectile.yOld, projectile.zOld);
            var currentPos = projectile.position();
            double movedDistance = currentPos.distanceTo(lastPos);
            data.growthDistance += movedDistance;
            double threshold = (counter + 0.75f) * growthInterval;
            if (data.growthDistance > threshold) {
                float pitch = 1 + counter / (float) growthLimit;
                level.playSound(null, projectile, ModSoundEvents.GROWTH.get(), projectile.getSoundSource(),
                        3.0f, pitch);
                Color color = InfinityHandler.isInfinityArrow(projectile) ? InfinityHandler.INFINITY_COLOR : GrowthHandler.GROWTH_COLOR;
                ModParticleEffectTypes.GROWTH.createEffect(projectile.position())
                        .customData(new GrowthParticleEffect.GrowthParticleEffectData(projectile.getDeltaMovement().normalize()))
                        .color(color)
                        .spawn(level);
                data.increaseGrowthCounter();
            }
        }
    }

    public static void handleGrowthDamage(LivingDamageEvent.Pre event) {
        if (!(event.getSource().getDirectEntity() instanceof AbstractArrow arrow)) return;
        if (!arrow.hasData(ModAttachmentTypes.COMMON_PROJECTILE_DATA)) return;

        var data = arrow.getData(ModAttachmentTypes.COMMON_PROJECTILE_DATA);
        float growthDamage = data.growthDamageGain.getValue();
        if (growthDamage <= 0) return;

        int growth = data.growthCounter;
        if (growth > 0) {
            float baseDamage = event.getNewDamage();
            float damage = baseDamage + growth * growthDamage;
            event.setNewDamage(damage);
        }
    }
}
