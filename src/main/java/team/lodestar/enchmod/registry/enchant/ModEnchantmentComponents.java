package team.lodestar.enchmod.registry.enchant;

import net.minecraft.core.component.*;
import net.minecraft.core.registries.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.item.enchantment.effects.*;
import net.minecraft.world.level.storage.loot.parameters.*;
import net.neoforged.neoforge.registries.*;
import team.lodestar.enchmod.*;
import team.lodestar.enchmod.common.enchanting.effects.*;

import java.util.*;
import java.util.function.Supplier;

public class ModEnchantmentComponents {
    public static final DeferredRegister<DataComponentType<?>> ENCHANTMENT_COMPONENTS = DeferredRegister.create(BuiltInRegistries.ENCHANTMENT_EFFECT_COMPONENT_TYPE, EnchMod.MOD_ID);

    public static final Supplier<DataComponentType<List<SlotBasedEnchantmentAttributeEffect>>> SLOT_BOUND_ATTRIBUTES = ENCHANTMENT_COMPONENTS.register("slot_bound_attributes",
            () -> (DataComponentType.<List<SlotBasedEnchantmentAttributeEffect>>builder()
                    .persistent(SlotBasedEnchantmentAttributeEffect.CODEC.codec().listOf())
                    .build()));

    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> RECOIL_FORCE = ENCHANTMENT_COMPONENTS.register("recoil_force",
            () -> (DataComponentType.<List<ConditionalEffect<EnchantmentValueEffect>>>builder()
                    .persistent(ConditionalEffect.codec(EnchantmentValueEffect.CODEC, LootContextParamSets.ENCHANTED_ITEM).listOf())
                    .build()));
    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> GROWTH_STRENGTH = ENCHANTMENT_COMPONENTS.register("growth_strength",
            () -> (DataComponentType.<List<ConditionalEffect<EnchantmentValueEffect>>>builder()
                    .persistent(ConditionalEffect.codec(EnchantmentValueEffect.CODEC, LootContextParamSets.ENCHANTED_ITEM).listOf())
                    .build()));
    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> GRUDGE_STRENGTH = ENCHANTMENT_COMPONENTS.register("grudge_strength",
            () -> (DataComponentType.<List<ConditionalEffect<EnchantmentValueEffect>>>builder()
                    .persistent(ConditionalEffect.codec(EnchantmentValueEffect.CODEC, LootContextParamSets.ENCHANTED_ITEM).listOf())
                    .build()));
    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> WIND_UP_DURATION = ENCHANTMENT_COMPONENTS.register("wind_up_duration",
            () -> (DataComponentType.<List<ConditionalEffect<EnchantmentValueEffect>>>builder()
                    .persistent(ConditionalEffect.codec(EnchantmentValueEffect.CODEC, LootContextParamSets.ENCHANTED_ITEM).listOf())
                    .build()));
    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> WIND_UP_COOLDOWN = ENCHANTMENT_COMPONENTS.register("wind_up_cooldown",
            () -> (DataComponentType.<List<ConditionalEffect<EnchantmentValueEffect>>>builder()
                    .persistent(ConditionalEffect.codec(EnchantmentValueEffect.CODEC, LootContextParamSets.ENCHANTED_ITEM).listOf())
                    .build()));

    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentEntityEffect>>>> ON_SHOOT = ENCHANTMENT_COMPONENTS.register("on_shoot",
            () -> (DataComponentType.<List<ConditionalEffect<EnchantmentEntityEffect>>>builder()
                    .persistent(ConditionalEffect.codec(EnchantmentEntityEffect.CODEC, LootContextParamSets.ENCHANTED_ENTITY).listOf())
                    .build()));
    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentEntityEffect>>>> ON_DROP_SPAWNED = ENCHANTMENT_COMPONENTS.register("on_drop_spawned",
            () -> (DataComponentType.<List<ConditionalEffect<EnchantmentEntityEffect>>>builder()
                    .persistent(ConditionalEffect.codec(EnchantmentEntityEffect.CODEC, LootContextParamSets.ENCHANTED_ENTITY).listOf())
                    .build()));
    public static final Supplier<DataComponentType<List<TargetedConditionalEffect<EnchantmentEntityEffect>>>> ON_CRITICAL_HIT = ENCHANTMENT_COMPONENTS.register("on_critical_hit",
            () -> (DataComponentType.<List<TargetedConditionalEffect<EnchantmentEntityEffect>>>builder()
                    .persistent(TargetedConditionalEffect.codec(EnchantmentEntityEffect.CODEC, LootContextParamSets.ENCHANTED_DAMAGE).listOf())
                    .build()));
    public static final Supplier<DataComponentType<List<TargetedConditionalEffect<EnchantmentEntityEffect>>>> ON_DIRECT_HIT = ENCHANTMENT_COMPONENTS.register("on_direct_hit",
            () -> (DataComponentType.<List<TargetedConditionalEffect<EnchantmentEntityEffect>>>builder()
                    .persistent(TargetedConditionalEffect.codec(EnchantmentEntityEffect.CODEC, LootContextParamSets.ENCHANTED_DAMAGE).listOf())
                    .build()));
    public static final Supplier<DataComponentType<List<TargetedConditionalEffect<EnchantmentEntityEffect>>>> ON_KILL = ENCHANTMENT_COMPONENTS.register("on_kill",
            () -> (DataComponentType.<List<TargetedConditionalEffect<EnchantmentEntityEffect>>>builder()
                    .persistent(TargetedConditionalEffect.codec(EnchantmentEntityEffect.CODEC, LootContextParamSets.ENCHANTED_DAMAGE).listOf())
                    .build()));
}