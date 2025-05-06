package team.lodestar.enchmod.common.enchanting.components;

import net.minecraft.core.component.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.item.enchantment.effects.*;
import net.minecraft.world.level.storage.loot.*;
import org.apache.commons.lang3.mutable.*;
import team.lodestar.enchmod.registry.enchant.*;

import java.util.*;
import java.util.function.*;

public class ComponentUtil {
//    private void applyEffects(MutableFloat recoil, Enchantment enchantment, ServerLevel level, int enchantmentLevel, ItemStack firedFromWeapon, Entity entity) {
//        Enchantment.applyEffects(enchantment.getEffects(ModEnchantmentComponents.RECOIL.get()),
//                Enchantment.itemContext(level, enchantmentLevel, firedFromWeapon),
//                (effect) -> recoil.setValue(effect.process(enchantmentLevel, entity.getRandom(), recoil.getValue())));
//    }
//
//    private static void applyEffects(Enchantment enchantment, ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity) {
//        Enchantment.applyEffects(enchantment.getEffects(ModEnchantmentComponents.ON_SHOOT.get()),
//                Enchantment.entityContext(level, enchantmentLevel, entity, entity.position()),
//                (effect) -> effect.apply(level, enchantmentLevel, item, entity, entity.position()));
//    }
//
//    private static void applyEffects(Enchantment enchantment, ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity) {
//        Enchantment.applyEffects(enchantment.getEffects(ModEnchantmentComponents.DROP_SPAWNED.get()),
//                Enchantment.entityContext(level, enchantmentLevel, entity, entity.position()),
//                (effect) -> effect.apply(level, enchantmentLevel, item, entity, entity.position()));
//    }

    private static <T extends EnchantmentEntityEffect> void applyEntityEffects(DataComponentType<List<ConditionalEffect<T>>> componentType, ServerLevel level, Entity entity, EnchantedItemInUse item, Enchantment enchantment, int enchantmentLevel) {
        Consumer<T> applier = (effect) -> effect.apply(level, enchantmentLevel, item, entity, entity.position());
        applyEntityEffects(componentType, applier, level, entity, enchantment, enchantmentLevel);
    }

    private static <T extends EnchantmentEntityEffect> void applyEntityEffects(DataComponentType<List<ConditionalEffect<T>>> componentType, Consumer<T> applier, ServerLevel level, Entity entity, Enchantment enchantment, int enchantmentLevel) {
        var context = Enchantment.entityContext(level, enchantmentLevel, entity, entity.position());
        applyEffects(componentType, context, applier, enchantment);
    }

    private static <T> void applyEffects(DataComponentType<List<ConditionalEffect<T>>> componentType, LootContext context, Consumer<T> applier, Enchantment enchantment) {
        Enchantment.applyEffects(enchantment.getEffects(componentType), context, applier);
    }
}