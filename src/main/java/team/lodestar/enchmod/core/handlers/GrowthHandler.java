package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import team.lodestar.enchmod.common.data.attachment.ProjectileData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.enchant.*;

import static team.lodestar.enchmod.core.handlers.EnchantmentComponentHandler.createEffectActivator;

public class GrowthHandler {

    public static void handleArrowSpawn(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (!(event.getEntity() instanceof AbstractArrow arrow)) return;
        if (!(arrow.getOwner() instanceof Player player)) return;

        ItemStack bow = player.getMainHandItem();
        int growthStrength = (int) createEffectActivator(ModEnchantmentComponents.GROWTH_STRENGTH.get(), level)
                .setItemContext(bow)
                .countValue(bow, player);

        if (growthStrength <= 0) return;

        ProjectileData data = arrow.getData(ModAttachmentTypes.PROJECTILE_DATA);
        data.growth.setValue(growthStrength);
    }

    public static void arrowGrowth(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof AbstractArrow arrow)) return;
        if (arrow.inGround) return;
        if (!arrow.hasData(ModAttachmentTypes.PROJECTILE_DATA)) return;

        var data = arrow.getData(ModAttachmentTypes.PROJECTILE_DATA);
        int growthStrength = (int) data.growth.getValue();
        if (growthStrength <= 0) return;

        var lastPos = new Vec3(arrow.xOld, arrow.yOld, arrow.zOld);
        var currentPos = arrow.position();
        double movedDistance = currentPos.distanceTo(lastPos);
        data.growthDistance += movedDistance * (1 + growthStrength * 0.5f);

        int maxSteps = growthStrength * 5;
        double startDelay = 20;
        int steps = Math.min(Mth.floor(Math.max(data.growthDistance - startDelay, 0)), maxSteps);
        if (steps > data.growthCounter) {
            //Do Visual Effect Networking Here
            data.increaseGrowthCounter();
        }
        data.markDirty();
    }

    public static void handleGrowthDamage(LivingDamageEvent.Pre event) {
        if (!(event.getSource().getDirectEntity() instanceof AbstractArrow arrow)) return;
        if (!arrow.hasData(ModAttachmentTypes.PROJECTILE_DATA)) return;

        ProjectileData data = arrow.getData(ModAttachmentTypes.PROJECTILE_DATA);
        int growth = (int) data.growth.getValue();
        if (growth <= 0) return;

        int steps = data.growthCounter;
        if (steps > 0) {
            float baseDamage = event.getNewDamage();
            // Example scaling: 2 flat per step, +10% per step beyond 10
            float flatBoost = Math.min(steps*2, 10);
            float percentageBoost = Math.max(steps - 10, 0) * 0.1f;
            float damage = (baseDamage + flatBoost) * (1.0f + percentageBoost);

            event.setNewDamage(damage);
        }
    }
}
