package team.lodestar.enchmod.core.handlers;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentComponents;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentKeys;

public class FireProtectionHandler {
AbstractArrow
    public static boolean shieldFromFirePropagation(LivingEntity target) {
        for (ItemStack armor : target.getArmorSlots()) {
            if (ModEnchantmentKeys.hasEnchantment(target.level(), Enchantments.FIRE_PROTECTION, armor)) {
                return true;
            }
        }
        return false;
    }
}
