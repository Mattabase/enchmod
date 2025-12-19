package team.lodestar.enchmod.core.handlers;

import it.unimi.dsi.fastutil.floats.Float2FloatFunction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import team.lodestar.enchmod.common.data.attachment.projectile.data.GrowthProjectileData;
import team.lodestar.enchmod.common.network.effects.GrowthParticleEffect;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.lodestone.helpers.SoundHelper;

import java.awt.*;

public class GrowthHandler {

    public static final Color GROWTH_COLOR = new Color(0, 186, 2);

    public static void countGrowth(ServerLevel level, Entity entity) {
        if (entity instanceof AbstractArrow arrow && arrow.inGround) return;
        if (!entity.hasData(ModAttachmentTypes.COMMON_PROJECTILE_DATA)) return;

        var data = entity.getData(ModAttachmentTypes.COMMON_PROJECTILE_DATA);
        GrowthProjectileData growthData = data.growthData;
        if (growthData == null) {
            return;
        }
        int counter = growthData.growthStacks;
        if (counter < growthData.limit) {
            var lastPos = new Vec3(entity.xOld, entity.yOld, entity.zOld);
            var currentPos = entity.position();
            float movedDistance = (float) currentPos.distanceTo(lastPos);
            if (entity instanceof IGrowthModifier modifier) {
                movedDistance = modifier.modifyGainedGrowthDistance(growthData, movedDistance);
            }
            growthData.coveredDistance += movedDistance;
            double threshold = (counter + 0.5f) * growthData.interval;
            if (growthData.coveredDistance > threshold) {
                float pitch = 1 + counter / (float) growthData.limit;
                SoundHelper.playSound(entity, ModSoundEvents.GROWTH.get(), 1, pitch);

                Color color = InfinityHandler.isInfinityProjectile(entity) ? InfinityHandler.INFINITY_COLOR : GrowthHandler.GROWTH_COLOR;
                ModParticleEffectTypes.GROWTH.createEffect(entity.position())
                        .customData(new GrowthParticleEffect.GrowthParticleEffectData(entity.getDeltaMovement().normalize()))
                        .color(color)
                        .spawn(level);
                growthData.growthStacks++;
                entity.syncData(ModAttachmentTypes.COMMON_PROJECTILE_DATA);
            }
        }
    }

    public static void handleGrowthDamage(LivingDamageEvent.Pre event) {
        Entity entity = event.getSource().getDirectEntity();
        if (entity == null) return;
        if (!entity.hasData(ModAttachmentTypes.COMMON_PROJECTILE_DATA)) return;

        var data = entity.getData(ModAttachmentTypes.COMMON_PROJECTILE_DATA);
        var growthData = data.growthData;
        if (growthData == null) {
            return;
        }
        int growthStacks = growthData.growthStacks;
        if (growthStacks > 0) {
            float baseDamage = event.getNewDamage();
            float damageBonus = growthStacks * growthData.damage;
            if (entity instanceof IGrowthModifier modifier) {
                damageBonus = modifier.modifyAddedGrowthDamage(growthData, baseDamage);
            }
            float damage = baseDamage + damageBonus;
            event.setNewDamage(damage);
        }
    }

    public interface IGrowthModifier {
        default float modifyGainedGrowthDistance(GrowthProjectileData growthData, float movedDistance) {
            return movedDistance;
        }

        default float modifyAddedGrowthDamage(GrowthProjectileData growthData, float originalDamage) {
            return growthData.growthStacks * growthData.damage;
        }
    }
}