package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import team.lodestar.enchmod.common.data.attachment.ProjectileData;
import team.lodestar.enchmod.common.network.effects.GrowthWaveParticleEffect;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.enchmod.registry.enchant.*;

import java.awt.*;

import static team.lodestar.enchmod.core.handlers.EnchantmentComponentHandler.createEffectActivator;

public class GrowthHandler {

    public static final Color GROWTH_COLOR = new Color(0, 167, 109);

    public static void handleArrowSpawn(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (!(event.getEntity() instanceof AbstractArrow arrow)) return;
        if (!(arrow.getOwner() instanceof Player player)) return;

        ItemStack bow = player.getMainHandItem();
        int growthDamage = (int) createEffectActivator(ModEnchantmentComponents.GROWTH_DAMAGE_PER_STACK.get(), level)
                .setItemContext(bow)
                .countValue(bow, player);
        int growthLimit = (int) createEffectActivator(ModEnchantmentComponents.GROWTH_LIMIT.get(), level)
                .setItemContext(bow)
                .countValue(bow, player);
        int growthInterval = (int) createEffectActivator(ModEnchantmentComponents.GROWTH_INTERVAL.get(), level)
                .setItemContext(bow)
                .countValue(bow, player);

        if (growthDamage <= 0 || growthLimit <= 0 || growthInterval <= 0) return;

        ProjectileData data = arrow.getData(ModAttachmentTypes.PROJECTILE_DATA);
        data.growthDamageGain.setValue(growthDamage);
        data.growthLimit.setValue(growthLimit);
        data.growthInterval.setValue(growthInterval);
    }

    public static void arrowGrowth(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof AbstractArrow arrow)) return;
        if (!(arrow.level() instanceof ServerLevel level)) return;
        if (arrow.inGround) return;
        if (!arrow.hasData(ModAttachmentTypes.PROJECTILE_DATA)) return;

        var data = arrow.getData(ModAttachmentTypes.PROJECTILE_DATA);
        float growthDamage = data.growthDamageGain.getValue();
        float growthInterval = data.growthInterval.getValue();
        int growthLimit = Mth.floor(data.growthLimit.getValue());
        if (growthDamage <= 0 || growthLimit <= 0 || growthInterval <= 0) return;

        int counter = data.growthCounter;
        if (counter < growthLimit) {
            var lastPos = new Vec3(arrow.xOld, arrow.yOld, arrow.zOld);
            var currentPos = arrow.position();
            double movedDistance = currentPos.distanceTo(lastPos);
            data.growthDistance += movedDistance;
            double threshold = (counter + 0.75f) * growthInterval;
            if (data.growthDistance > threshold) {
                float pitch = 1 + counter / (float) growthLimit;
                level.playSound(null, arrow, SoundEvents.ENDER_EYE_DEATH, arrow.getSoundSource(),
                        2.0f, pitch);
                Color color = InfinityHandler.isInfinityArrow(arrow) ? InfinityHandler.INFINITY_COLOR : GrowthHandler.GROWTH_COLOR;
                ModParticleEffectTypes.GROWTH_WAVE.createEffect(arrow.position())
                        .customData(new GrowthWaveParticleEffect.GrowthWaveBounceParticleEffectData(arrow.getDeltaMovement()))
                        .color(color)
                        .spawn(level);
                data.increaseGrowthCounter();
            }
        }
    }

    public static void handleGrowthDamage(LivingDamageEvent.Pre event) {
        if (!(event.getSource().getDirectEntity() instanceof AbstractArrow arrow)) return;
        if (!arrow.hasData(ModAttachmentTypes.PROJECTILE_DATA)) return;

        ProjectileData data = arrow.getData(ModAttachmentTypes.PROJECTILE_DATA);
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
