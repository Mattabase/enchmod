package team.lodestar.enchmod.registry.enchant;

import net.minecraft.core.component.*;
import net.minecraft.core.registries.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.item.enchantment.effects.*;
import net.minecraft.world.level.storage.loot.parameters.*;
import net.neoforged.neoforge.registries.*;
import team.lodestar.enchmod.*;
import team.lodestar.enchmod.common.enchanting.effects.generic.SlotBasedEnchantmentAttributeEffect;

import java.util.*;
import java.util.function.Supplier;

public class ModEnchantmentComponents {
    public static final DeferredRegister<DataComponentType<?>> ENCHANTMENT_COMPONENTS = DeferredRegister.create(BuiltInRegistries.ENCHANTMENT_EFFECT_COMPONENT_TYPE, EnchMod.MOD_ID);

    public static final Supplier<DataComponentType<List<SlotBasedEnchantmentAttributeEffect>>> SLOT_BOUND_ATTRIBUTES =
            ENCHANTMENT_COMPONENTS.register("slot_bound_attributes", () ->
                    DataComponentType.<List<SlotBasedEnchantmentAttributeEffect>>builder()
                            .persistent(SlotBasedEnchantmentAttributeEffect.CODEC.codec().listOf())
                            .build()
            );

    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> ITEM_CONTEXT_MOB_EXPERIENCE =
            valueEffect("item_context_mob_experience");
    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentEntityEffect>>>> ITEM_CONTEXT_PROJECTILE_SPAWNED =
            entityEffect("item_context_projectile_spawned");


    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> RECOIL_FORCE =
            valueEffect("recoil_force");


    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> WIND_UP_COOLDOWN =
            valueEffect("wind_up_cooldown");

    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> HEAD_STOMPER_BASE_DAMAGE =
            valueEffect("head_stomper_base_damage");
    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> HEAD_STOMPER_DAMAGE_PER_FALLEN_BLOCK =
            valueEffect("head_stomper_damage_per_fallen_block");
    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> HEAD_STOMPER_KNOCKBACK_FORCE =
            valueEffect("head_stomper_knockback_force");

    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentEntityEffect>>>> ON_DROP_SPAWNED =
            entityEffect("on_drop_spawned");
    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentEntityEffect>>>> ON_BLOCK_BROKEN =
            entityEffect("on_block_broken");
    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentEntityEffect>>>> ON_SHOOT =
            entityEffect("on_shoot");
    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentEntityEffect>>>> ON_LONG_SNEAK =
            entityEffect("on_long_sneak");
    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentEntityEffect>>>> ON_SHIELD_ATTACK =
            entityEffect("on_shield_attack");
    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentEntityEffect>>>> ON_BLOCK_IMPACT =
            entityEffect("on_block_impact");

    public static final Supplier<DataComponentType<List<TargetedConditionalEffect<EnchantmentEntityEffect>>>> ON_KILL =
            targetedEffect("on_kill");
    public static final Supplier<DataComponentType<List<TargetedConditionalEffect<EnchantmentEntityEffect>>>> ON_RANGED_HIT =
            targetedEffect("on_ranged_hit");
    public static final Supplier<DataComponentType<List<TargetedConditionalEffect<EnchantmentEntityEffect>>>> ON_DIRECT_HIT =
            targetedEffect("on_direct_hit");
    public static final Supplier<DataComponentType<List<TargetedConditionalEffect<EnchantmentEntityEffect>>>> ON_CRITICAL_HIT =
            targetedEffect("on_critical_hit");
    public static final Supplier<DataComponentType<List<TargetedConditionalEffect<EnchantmentEntityEffect>>>> ON_SHIELD_BLOCK =
            targetedEffect("on_shield_block");

    public static final LootContextParamSet ENCHANTED_ENTITY = LootContextParamSets.register(
            "enchmod_enchanted_entity",
            builder -> builder.required(LootContextParams.THIS_ENTITY)
                    .required(LootContextParams.ENCHANTMENT_LEVEL)
                    .required(LootContextParams.ORIGIN)
                    .optional(LootContextParams.TOOL)
    );
    public static final LootContextParamSet ENCHANTED_DAMAGE = LootContextParamSets.register(
            "enchmod_enchanted_damage",
            builder -> builder.required(LootContextParams.THIS_ENTITY)
                    .required(LootContextParams.ENCHANTMENT_LEVEL)
                    .required(LootContextParams.ORIGIN)
                    .required(LootContextParams.DAMAGE_SOURCE)
                    .optional(LootContextParams.DIRECT_ATTACKING_ENTITY)
                    .optional(LootContextParams.ATTACKING_ENTITY)
                    .optional(LootContextParams.TOOL)
    );

    private static Supplier<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> valueEffect(
            String name) {
        return ENCHANTMENT_COMPONENTS.register(name, () ->
                DataComponentType.<List<ConditionalEffect<EnchantmentValueEffect>>>builder()
                        .persistent(ConditionalEffect.codec(EnchantmentValueEffect.CODEC, LootContextParamSets.ENCHANTED_ITEM).listOf())
                        .build()
        );
    }

    private static Supplier<DataComponentType<List<ConditionalEffect<EnchantmentEntityEffect>>>> entityEffect(
            String name) {
        return ENCHANTMENT_COMPONENTS.register(name, () ->
                DataComponentType.<List<ConditionalEffect<EnchantmentEntityEffect>>>builder()
                        .persistent(ConditionalEffect.codec(EnchantmentEntityEffect.CODEC, ENCHANTED_ENTITY).listOf())
                        .build()
        );
    }

    private static Supplier<DataComponentType<List<TargetedConditionalEffect<EnchantmentEntityEffect>>>> targetedEffect(
            String name) {
        return ENCHANTMENT_COMPONENTS.register(name, () ->
                DataComponentType.<List<TargetedConditionalEffect<EnchantmentEntityEffect>>>builder()
                        .persistent(TargetedConditionalEffect.codec(EnchantmentEntityEffect.CODEC, ENCHANTED_DAMAGE).listOf())
                        .build()
        );
    }
}