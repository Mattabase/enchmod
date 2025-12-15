package team.lodestar.enchmod.core.handlers;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentComponents;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentKeys;

public class ProtectionHandler {

    //Prevents Zombies from spreading their fire status when they attack you while bearing an appropriate enchantment
    //Affects Flame, Fire Aspect and Fire Protection
    public static boolean shieldFromFirePropagation(LivingEntity target) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = target.getItemBySlot(slot);
            if (EnchantmentHelper.has(stack, ModEnchantmentComponents.PREVENT_ZOMBIE_FIRE_SPREAD.get())) {
                return true;
            }
        }
        return false;
    }
}
