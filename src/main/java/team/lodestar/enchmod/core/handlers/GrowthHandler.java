package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.*;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import team.lodestar.enchmod.registry.enchant.*;

import static net.minecraft.util.Mth.*;
import static team.lodestar.enchmod.core.handlers.EnchantmentComponentHandler.createEffectActivator;

public class GrowthHandler {

    public static void handleArrowSpawn(EntityJoinLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel level) {
            if (event.getEntity() instanceof AbstractArrow arrow) {
                if (arrow.getOwner() instanceof Player player) {
                    ItemStack bow = player.getMainHandItem();
                    float growthLevel = createEffectActivator(ModEnchantmentComponents.GROWTH.get(), level)
                            .setItemContext(bow)
                            .countValue(bow, player);
                    if (growthLevel > 0) {
                        arrow.getPersistentData().putInt("growth_level", (int) growthLevel);
                    }
                }
            }
        }
    }

    public static void arrowGrowth(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof AbstractArrow arrow)) return;
        if (arrow.inGround) {
            return;
        }

        int growth = arrow.getPersistentData().getInt("growth_level");
        if (growth > 0) {
            arrow.setBaseDamage(arrow.getBaseDamage() + 0.3);
            arrow.setBaseDamage(clamp(arrow.getBaseDamage(), 0.0, 1.5 + growth * 2.0));
        }
    }
}