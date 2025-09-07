package team.lodestar.enchmod.core.handlers;

import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentKeys;
import java.lang.reflect.Field;

import static net.minecraft.util.Mth.*;


public class GrowthHandler {
    public static void onArrowSpawn(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;

        if (event.getEntity() instanceof AbstractArrow arrow) {
            if (arrow.getOwner() instanceof Player player) {
                ItemStack bow = player.getMainHandItem();
                int growthLevel = getGrowthLevel(event.getLevel(), bow);
                if (growthLevel > 0) {
                    arrow.getPersistentData().putInt("growth_level", growthLevel);
                }
            }
        }
    }

    public static boolean isArrowInGround(AbstractArrow arrow) {
        try {
            Field inGroundField = AbstractArrow.class.getDeclaredField("inGround");
            inGroundField.setAccessible(true);
            return inGroundField.getBoolean(arrow);

        } catch (NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static void arrowGrowth(EntityTickEvent.Post event){
        if (!(event.getEntity() instanceof AbstractArrow arrow)) return;
        if (isArrowInGround(arrow)) return;

        int growth = arrow.getPersistentData().getInt("growth_level");
        if (growth > 0) {
            arrow.setBaseDamage(arrow.getBaseDamage() + 0.3);
            arrow.setBaseDamage(clamp(arrow.getBaseDamage(),0.0,1.5+growth*2.0));

        }

    }

    public static int getGrowthLevel(Level level, ItemStack stack) {
        return ModEnchantmentKeys.getEnchantmentLevel(level, ModEnchantmentKeys.GROWTH, stack);
    }
}

