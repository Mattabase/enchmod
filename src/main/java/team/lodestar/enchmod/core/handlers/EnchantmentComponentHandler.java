package team.lodestar.enchmod.core.handlers;

import net.minecraft.core.*;
import net.minecraft.core.component.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.item.enchantment.effects.*;
import net.minecraft.world.level.storage.loot.*;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.*;
import net.neoforged.neoforge.event.level.*;
import org.apache.commons.lang3.mutable.*;
import team.lodestar.enchmod.registry.enchant.*;

import java.util.*;
import java.util.function.*;

public class EnchantmentComponentHandler {

    public static void handleBlockDrops(BlockDropsEvent event) {
        if (event.getBreaker() instanceof LivingEntity livingEntity) {
            var level = event.getLevel();
            var tool = event.getTool();
            for (var drop : event.getDrops()) {
                onDropSpawn(level, drop, livingEntity, tool);
            }
        }
    }

    public static void handleMobDrops(LivingDropsEvent event) {
        if (event.getEntity().level() instanceof ServerLevel serverLevel) {
            var source = event.getSource();
            if (source.getEntity() instanceof LivingEntity livingEntity) {
                var weapon = source.getWeaponItem();
                for (var drop : event.getDrops()) {
                    onDropSpawn(serverLevel, drop, livingEntity, weapon);
                }
            }
        }
    }

    public static void handleArrowLoose(ArrowLooseEvent event) {
        if (event.getLevel() instanceof ServerLevel level) {
            var bow = event.getBow();
            var entity = event.getEntity();
            EnchantedItemInUse item = EnchantmentComponentHandler.getEnchantedItemInUse(bow, entity);
            EnchantmentHelper.runIterationOnItem(bow, ((enchantment, enchantmentLevel) ->
                    EnchantmentComponentHandler.applyEntityEffects(ModEnchantmentComponents.ON_SHOOT.get(), level, entity, item, enchantment, enchantmentLevel)));
        }
    }

    public static void handleCrit(CriticalHitEvent event) {
        var entity = event.getEntity();
        if (entity.level() instanceof ServerLevel level) {
            if (event.isCriticalHit()) {
                var bow = entity.getWeaponItem();
                EnchantedItemInUse item = EnchantmentComponentHandler.getEnchantedItemInUse(bow, entity);
                EnchantmentHelper.runIterationOnItem(bow, ((enchantment, enchantmentLevel) ->
                        EnchantmentComponentHandler.applyEntityEffects(ModEnchantmentComponents.CRITICAL_HIT.get(), level, entity, item, enchantment, enchantmentLevel)));
            }
        }
    }

    public static void onDropSpawn(ServerLevel level, ItemEntity itemEntity, LivingEntity owner, ItemStack tool) {
        EnchantedItemInUse item = getEnchantedItemInUse(tool, owner);
        EnchantmentHelper.runIterationOnItem(tool, ((enchantment, enchantmentLevel) ->
                applyEntityEffects(ModEnchantmentComponents.DROP_SPAWNED.get(), level, itemEntity, item, enchantment, enchantmentLevel)));
    }

    public static <T extends EnchantmentValueEffect> float collectEnchantmentValue(DataComponentType<List<ConditionalEffect<T>>> componentType, ServerLevel level, Entity entity, ItemStack stack) {
        MutableFloat value = new MutableFloat(0);
        EnchantmentHelper.runIterationOnItem(stack, ((enchantment, enchantmentLevel) -> collectEnchantmentValue(value, componentType, level, entity, stack, enchantment, enchantmentLevel)));
        return value.getValue();
    }

    private static <T extends EnchantmentValueEffect> void collectEnchantmentValue(MutableFloat value, DataComponentType<List<ConditionalEffect<T>>> componentType, ServerLevel level, Entity entity, ItemStack stack, Holder<Enchantment> enchantment, int enchantmentLevel) {
        Consumer<T> applier = (effect) -> value.setValue(effect.process(enchantmentLevel, entity.getRandom(), value.getValue()));
        applyEffects(componentType, Enchantment.itemContext(level, enchantmentLevel, stack), applier, enchantment.value());
    }

    public static <T extends EnchantmentEntityEffect> void applyEntityEffects(DataComponentType<List<ConditionalEffect<T>>> componentType, ServerLevel level, Entity entity, EnchantedItemInUse item, Holder<Enchantment> enchantment, int enchantmentLevel) {
        Consumer<T> applier = (effect) -> effect.apply(level, enchantmentLevel, item, entity, entity.position());
        applyEntityEffects(componentType, applier, level, entity, enchantment, enchantmentLevel);
    }

    public static <T extends EnchantmentEntityEffect> void applyEntityEffects(DataComponentType<List<ConditionalEffect<T>>> componentType, Consumer<T> applier, ServerLevel level, Entity entity, Holder<Enchantment> enchantment, int enchantmentLevel) {
        var context = Enchantment.entityContext(level, enchantmentLevel, entity, entity.position());
        applyEffects(componentType, context, applier, enchantment.value());
    }

    public static <T> void applyEffects(DataComponentType<List<ConditionalEffect<T>>> componentType, LootContext context, Consumer<T> applier, Enchantment enchantment) {
        Enchantment.applyEffects(enchantment.getEffects(componentType), context, applier);
    }

    public static EnchantedItemInUse getEnchantedItemInUse(ItemStack stack, LivingEntity entity) {
        return new EnchantedItemInUse(stack, null, entity, (item) -> {
        });
    }
}