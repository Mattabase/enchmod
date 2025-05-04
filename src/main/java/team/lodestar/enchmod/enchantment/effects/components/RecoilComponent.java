package team.lodestar.enchmod.enchantment.effects.components;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.apache.commons.lang3.mutable.MutableFloat;
import team.lodestar.enchmod.registry.ModEnchantmentEffects;

public class RecoilComponent {
    public static float getRecoilValue(ServerLevel level, ItemStack firedFromWeapon, LivingEntity entity) {
        MutableFloat recoil = new MutableFloat(0);
        EnchantmentHelper.runIterationOnItem(firedFromWeapon, (enchantment, enchantmentLevel) -> modifyRecoilValue(recoil, enchantment.value(), level, enchantmentLevel, firedFromWeapon, entity));
        return recoil.getValue();
    }

    private static void modifyRecoilValue(MutableFloat recoil, Enchantment enchantment, ServerLevel level, int enchantmentLevel, ItemStack firedFromWeapon, Entity entity) {
        Enchantment.applyEffects(enchantment.getEffects(ModEnchantmentEffects.RECOIL.get()), Enchantment.itemContext(level, enchantmentLevel, firedFromWeapon), (p_346231_) -> recoil.setValue(p_346231_.process(enchantmentLevel, entity.getRandom(), recoil.getValue())));
    }
}
