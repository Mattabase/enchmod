package team.lodestar.enchmod.mixin;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import org.apache.commons.lang3.mutable.MutableFloat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import team.lodestar.enchmod.core.handlers.enchantment.EnchantmentComponentHandler;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentComponents;

import java.util.List;

@Mixin(Enchantment.class)
public abstract class EnchantmentMixin {

    @Shadow public abstract void modifyItemFilteredCount(DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>> componentType, ServerLevel level, int enchantmentLevel, ItemStack tool, MutableFloat value);

    @Inject(method = "modifyMobExperience", at = @At("HEAD"))
    private void enchmod$modifyItemMobExperience(ServerLevel level, int enchantmentLevel, ItemStack tool, Entity entity, MutableFloat mobExperience, CallbackInfo ci) {
        modifyItemFilteredCount(ModEnchantmentComponents.ITEM_CONTEXT_MOB_EXPERIENCE.get(), level, enchantmentLevel, tool, mobExperience);
    }

    @Inject(method = "onProjectileSpawned", at = @At("HEAD"))
    private void enchmod$onProjectileSpawned(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, CallbackInfo ci) {
        EnchantmentComponentHandler.onProjectileSpawned(level, item, entity);
    }

    @Inject(method = "doPostAttack(Lnet/minecraft/server/level/ServerLevel;ILnet/minecraft/world/item/enchantment/EnchantedItemInUse;Lnet/minecraft/world/item/enchantment/EnchantmentTarget;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;)V", at = @At("HEAD"))
    private void enchmod$onPostAttack(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, EnchantmentTarget target, Entity entity, DamageSource damageSource, CallbackInfo ci) {
        EnchantmentComponentHandler.onPostAttack(level, item, target, damageSource, entity);
    }
}
