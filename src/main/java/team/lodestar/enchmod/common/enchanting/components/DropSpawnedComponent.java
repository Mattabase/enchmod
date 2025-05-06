package team.lodestar.enchmod.common.enchanting.components;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import team.lodestar.enchmod.registry.enchant.*;

public class DropSpawnedComponent {

    public static void handleBlockDropSpawn(BlockDropsEvent event) {
        if (event.getBreaker() instanceof LivingEntity livingEntity) {
            for (var drop : event.getDrops()) {
                DropSpawnedComponent.onDropSpawn(event.getLevel(), drop, livingEntity, event.getTool());
            }
        }
    }

    public static void handleMobDropSpawn(LivingDropsEvent event) {
        var entity = event.getEntity();
        if (entity.level() instanceof ServerLevel serverLevel) {
            DamageSource source = event.getSource();
            if (source.getEntity() instanceof LivingEntity livingEntity) {
                for (var drop : event.getDrops()) {
                    DropSpawnedComponent.onDropSpawn(serverLevel, drop, livingEntity, source.getWeaponItem());
                }
            }
        }
    }

    public static void onDropSpawn(ServerLevel level, ItemEntity itemEntity, LivingEntity owner, ItemStack tool) {
        EnchantedItemInUse enchantediteminuse = new EnchantedItemInUse(tool, null, owner, (item) -> {
        });
        EnchantmentHelper.runIterationOnItem(tool, (enchantment, enchantmentLevel) -> applyEffects(enchantment.value(), level, enchantmentLevel, enchantediteminuse, itemEntity));
    }

    private static void applyEffects(Enchantment enchantment, ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity) {
        Enchantment.applyEffects(enchantment.getEffects(ModEnchantmentComponents.DROP_SPAWNED.get()),
                Enchantment.entityContext(level, enchantmentLevel, entity, entity.position()),
                (effect) -> effect.apply(level, enchantmentLevel, item, entity, entity.position()));
    }
}