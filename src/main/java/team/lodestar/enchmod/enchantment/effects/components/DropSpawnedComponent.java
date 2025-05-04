package team.lodestar.enchmod.enchantment.effects.components;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import team.lodestar.enchmod.registry.ModEnchantmentEffects;

import java.util.function.Consumer;

public class DropSpawnedComponent {

    public static void handleBlockDropSpawn(BlockDropsEvent event) {
        if (event.getBreaker() instanceof LivingEntity livingEntity) {
            for (var drop : event.getDrops()) {
                DropSpawnedComponent.onDropSpawn(event.getLevel(), drop, livingEntity, event.getTool(), (item) -> {});
            }
        }
    }

    public static void handleMobDropSpawn(LivingDropsEvent event) {
        if (event.getEntity().level() instanceof ServerLevel serverLevel) {
            DamageSource source = event.getSource();
            if (source.getEntity() instanceof LivingEntity livingEntity) {
                for (var drop : event.getDrops()) {
                    DropSpawnedComponent.onDropSpawn(serverLevel, drop, livingEntity, source.getWeaponItem(), (item) -> {
                    });
                }
            }
        }
    }

    public static void onDropSpawn(ServerLevel level, ItemEntity itemEntity, LivingEntity owner, ItemStack tool, Consumer<Item> onBreak) {
        EnchantedItemInUse enchantediteminuse = new EnchantedItemInUse(tool, null, owner, onBreak);
        EnchantmentHelper.runIterationOnItem(tool, (enchantment, enchantmentLevel) -> onDropSpawnForEnchantment(enchantment.value(), level, enchantmentLevel, enchantediteminuse, itemEntity));
    }
    
    private static void onDropSpawnForEnchantment(Enchantment enchantment, ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity) {
        Enchantment.applyEffects(enchantment.getEffects(ModEnchantmentEffects.DROP_SPAWNED.get()), Enchantment.entityContext(level, enchantmentLevel, entity, entity.position()), (p_346231_) -> p_346231_.apply(level, enchantmentLevel, item, entity, entity.position()));
    }
}
