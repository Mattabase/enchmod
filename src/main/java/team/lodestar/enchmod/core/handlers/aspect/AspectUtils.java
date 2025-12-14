package team.lodestar.enchmod.core.handlers.aspect;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentKeys;

import javax.annotation.Nullable;
import java.awt.*;
import java.util.Optional;

public class AspectUtils {

    public static final Color FIRE_ASPECT = new Color(255, 163, 44);
    public static final Color FROST_ASPECT = new Color(98, 180, 255);
    public static final Color FLUX_ASPECT = new Color(135, 255, 167);

    public static Optional<Color> getAspectColor(Entity entity) {
        return Optional.ofNullable(getAspectColor(entity, null));
    }

    public static Color getAspectColor(Entity entity, @Nullable Color fallback) {
        var aspectData = entity.getData(ModAttachmentTypes.ASPECT_PROJECTILE_DATA);
        boolean hasAspect = aspectData.hasAnyAspect();
        if (hasAspect) {
            return aspectData.getAspectColor();
        }
        return fallback;
    }

    public static Optional<Color> getAspectColor(Level level, ItemStack stack) {
        return Optional.ofNullable(getAspectColor(level, stack, null));
    }

    public static Color getAspectColor(Level level, ItemStack stack, @Nullable Color fallback) {
        //TODO: Turn all of these into enchantment value/enum effects
        if (ModEnchantmentKeys.hasEnchantment(level, Enchantments.FIRE_ASPECT, stack) ||
                ModEnchantmentKeys.hasEnchantment(level, Enchantments.FLAME, stack)) {
            return FIRE_ASPECT;
        }
        if (ModEnchantmentKeys.hasEnchantment(level, ModEnchantmentKeys.FROST_ASPECT, stack)) {
            return FROST_ASPECT;
        }
        if (ModEnchantmentKeys.hasEnchantment(level, ModEnchantmentKeys.FLUX_ASPECT, stack)) {
            return FLUX_ASPECT;
        }
        return fallback;
    }
}