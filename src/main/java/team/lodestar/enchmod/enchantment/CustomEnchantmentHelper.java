package team.lodestar.enchmod.enchantment;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import team.lodestar.enchmod.registry.ModEnchantmentEffects;

import java.util.function.Consumer;

public class CustomEnchantmentHelper {
    public static void onShoot(ServerLevel level, ItemStack firedFromWeapon, LivingEntity entity, Consumer<Item> onBreak) {
        EnchantedItemInUse enchantediteminuse = new EnchantedItemInUse(firedFromWeapon, (EquipmentSlot)null, entity, onBreak);
        EnchantmentHelper.runIterationOnItem(firedFromWeapon, (enchantment, enchantmentLevel) -> onShoot(enchantment.value(), level, enchantmentLevel, enchantediteminuse, entity));
    }
    public static void onShoot(Enchantment enchantment, ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity) {
        Enchantment.applyEffects(enchantment.getEffects(ModEnchantmentEffects.ON_SHOOT.get()), Enchantment.entityContext(level, enchantmentLevel, entity, entity.position()), (p_346231_) -> p_346231_.apply(level, enchantmentLevel, item, entity, entity.position()));
    }
}
