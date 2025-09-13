package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.ServerLevel;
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
        int growthLevel = (int) createEffectActivator(ModEnchantmentComponents.GROWTH.get(), level)
                .setItemContext(bow)
                .countValue(bow, player);

        if (growthLevel <= 0) return;

        ProjectileData data = new ProjectileData();
        data.growth.setValue(growthLevel);

        data.lastX = arrow.getX();
        data.lastY = arrow.getY();
        data.lastZ = arrow.getZ();
        data.distance = 0;
        data.baseDamage = arrow.getBaseDamage();

        data.markDirty();
        arrow.setData(ModAttachmentTypes.PROJECTILE_DATA, data);

        arrow.getPersistentData().putInt("enchmod:growth_steps", 0);
    }

    public static void arrowGrowth(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof AbstractArrow arrow)) return;
        if (arrow.inGround) return;
        if (!arrow.hasData(ModAttachmentTypes.PROJECTILE_DATA)) return;

        ProjectileData data = arrow.getData(ModAttachmentTypes.PROJECTILE_DATA);
        int growth = (int) data.growth.getValue();
        if (growth <= 0) return;

        Vec3 lastPos = new Vec3(data.lastX, data.lastY, data.lastZ);
        Vec3 currentPos = arrow.position();
        double dist = currentPos.distanceTo(lastPos);

        data.distance += dist;



        int maxSteps = growth * 5;
        int currentSteps = arrow.getPersistentData().getInt("enchmod:growth_steps");
        int newSteps = Math.min((int)(data.distance / 15), maxSteps);

        if (newSteps > currentSteps) {
            arrow.getPersistentData().putInt("enchmod:growth_steps", newSteps);
        }

        data.lastX = currentPos.x;
        data.lastY = currentPos.y;
        data.lastZ = currentPos.z;
        data.markDirty();
    }

    public static void handleGrowthDamage(LivingDamageEvent.Pre event) {
        if (!(event.getSource().getDirectEntity() instanceof AbstractArrow arrow)) return;
        if (!arrow.hasData(ModAttachmentTypes.PROJECTILE_DATA)) return;

        ProjectileData data = arrow.getData(ModAttachmentTypes.PROJECTILE_DATA);
        int growth = (int) data.growth.getValue();
        if (growth <= 0) return;

        int steps = arrow.getPersistentData().getInt("enchmod:growth_steps");
        if (steps > 0) {
            float baseDamage = event.getNewDamage();
            // Example scaling: 1 flat per step, +5% per step beyond 5
            float flatBoost = Math.min(steps, 5);
            float percentageBoost = Math.max(steps - 5, 0) * 0.05f;
            float damage = (baseDamage + flatBoost) * (1.0f + percentageBoost);

            event.setNewDamage(damage);
        }
    }
}
