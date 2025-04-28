package team.lodestar.enchmod.enchantment;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.apache.commons.lang3.mutable.MutableFloat;
import team.lodestar.enchmod.registry.ModEnchantmentEffects;

import java.util.function.Consumer;

public class CustomEnchantmentHelper {
    public static void onShootItem(ServerLevel level, ItemStack firedFromWeapon, LivingEntity entity, Consumer<Item> onBreak) {
        EnchantedItemInUse enchantediteminuse = new EnchantedItemInUse(firedFromWeapon, null, entity, onBreak);
        EnchantmentHelper.runIterationOnItem(firedFromWeapon, (enchantment, enchantmentLevel) -> onShootItem(enchantment.value(), level, enchantmentLevel, enchantediteminuse, entity));
    }
    public static void onShootItem(Enchantment enchantment, ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity) {
        Enchantment.applyEffects(enchantment.getEffects(ModEnchantmentEffects.ON_SHOOT.get()), Enchantment.entityContext(level, enchantmentLevel, entity, entity.position()), (p_346231_) -> p_346231_.apply(level, enchantmentLevel, item, entity, entity.position()));
    }

    public static void applyRecoil(ServerLevel level, ItemStack firedFromWeapon, LivingEntity entity) {
        float f = (float) Math.sqrt(getRecoilValue(level, firedFromWeapon, entity)) * (-0.5F);
        if (entity.onGround()) {
            f *= 0.5F;
        }
        float yRot = entity.getYRot();
        float xRot = entity.getXRot();
        float xPush = -Mth.sin(yRot * ((float) Math.PI / 180F)) * Mth.cos(xRot * ((float) Math.PI / 180F));
        float yPush = -Mth.sin(xRot * ((float) Math.PI / 180F));
        float zPush = Mth.cos(yRot * ((float) Math.PI / 180F)) * Mth.cos(xRot * ((float) Math.PI / 180F));
        float norm = Mth.sqrt(xPush * xPush + yPush * yPush + zPush * zPush);
        xPush *= f / norm;
        yPush *= f / norm;
        zPush *= f / norm;

        entity.push(xPush, yPush, zPush);
        entity.hurtMarked = true;
    }

    public static float getRecoilValue(ServerLevel level, ItemStack firedFromWeapon, LivingEntity entity) {
        MutableFloat recoil = new MutableFloat(0);
        EnchantmentHelper.runIterationOnItem(firedFromWeapon, (enchantment, enchantmentLevel) -> modifyRecoilValue(recoil, enchantment.value(), level, enchantmentLevel, firedFromWeapon, entity));
        return recoil.getValue();
    }

    public static void modifyRecoilValue(MutableFloat recoil, Enchantment enchantment, ServerLevel level, int enchantmentLevel, ItemStack firedFromWeapon, Entity entity) {
        Enchantment.applyEffects(enchantment.getEffects(ModEnchantmentEffects.RECOIL.get()), Enchantment.itemContext(level, enchantmentLevel, firedFromWeapon), (p_346231_) -> recoil.setValue(p_346231_.process(enchantmentLevel, entity.getRandom(), recoil.getValue())));
    }
}
