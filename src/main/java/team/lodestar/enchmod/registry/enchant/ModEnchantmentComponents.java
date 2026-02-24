package team.lodestar.enchmod.registry.enchant;

import net.minecraft.core.component.*;
import net.minecraft.core.registries.*;
import net.minecraft.util.Unit;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.item.enchantment.effects.*;
import net.neoforged.neoforge.registries.*;
import team.lodestar.enchmod.*;
import team.lodestar.enchmod.common.enchanting.effect.projectile.aspect.DefineFireAspectEffect;
import team.lodestar.enchmod.common.enchanting.effect.projectile.aspect.DefineFluxAspectEffect;
import team.lodestar.enchmod.common.enchanting.effect.projectile.aspect.DefineFrostAspectEffect;
import team.lodestar.lodestone.registry.common.*;

import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;

public class ModEnchantmentComponents {
    public static final DeferredRegister<DataComponentType<?>> ENCHANTMENT_COMPONENTS = DeferredRegister.create(BuiltInRegistries.ENCHANTMENT_EFFECT_COMPONENT_TYPE, EnchMod.MODID);

    public static final Supplier<DataComponentType<List<TargetedConditionalEffect<EnchantmentEntityEffect>>>> ITEM_CONTEXT_POST_ATTACK =
            targetedEffect("item_context_post_attack");
    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentEntityEffect>>>> ITEM_CONTEXT_PROJECTILE_SPAWNED =
            entityEffect("item_context_projectile_spawned");
    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> ITEM_CONTEXT_MOB_EXPERIENCE =
            valueEffect("item_context_mob_experience");

    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> FIRE_PROTECTION_IGNITE_DURATION =
            valueEffect("fire_protection_ignite_duration");
    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> BLAST_PROTECTION_EXPLOSION_RADIUS =
            valueEffect("blast_protection_explosion_radius");
    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> BLAST_PROTECTION_EXPLOSION_DAMAGE =
            valueEffect("blast_protection_explosion_damage");

    public static final Supplier<DataComponentType<DefineFireAspectEffect>> DEFINE_FIRE_ASPECT = special("define_fire_aspect", wa -> wa.persistent(DefineFireAspectEffect.CODEC));
    public static final Supplier<DataComponentType<DefineFrostAspectEffect>> DEFINE_FROST_ASPECT = special("define_frost_aspect", wa -> wa.persistent(DefineFrostAspectEffect.CODEC));
    public static final Supplier<DataComponentType<DefineFluxAspectEffect>> DEFINE_FLUX_ASPECT = special("define_flux_aspect", wa -> wa.persistent(DefineFluxAspectEffect.CODEC));

    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> RECOIL_FORCE =
            valueEffect("recoil_force");
    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> PULL_HOP_VELOCITY =
            valueEffect("pull_hop_velocity");
    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> WIND_UP_COOLDOWN =
            valueEffect("wind_up_cooldown");
    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> TWIN_CATCH_CHANCE =
            valueEffect("twin_catch_chance");


    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> BOW_AUTOFIRE_DELAY =
            valueEffect("bow_autofire_delay");
    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> BOW_INACCURACY =
            valueEffect("bow_inaccuracy");

    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentEntityEffect>>>> ON_DROP_SPAWNED =
            entityEffect("on_drop_spawned");
    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentEntityEffect>>>> ON_BLOCK_BROKEN =
            entityEffect("on_block_broken");
    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentEntityEffect>>>> ON_SHOOT =
            entityEffect("on_shoot");
    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentEntityEffect>>>> ON_SHIELD_ATTACK =
            entityEffect("on_shield_attack");
    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentEntityEffect>>>> ON_BLOCK_IMPACT =
            entityEffect("on_block_impact");
    public static final Supplier<DataComponentType<List<ConditionalEffect<EnchantmentEntityEffect>>>> ON_EQUIP_ARMOR =
            entityEffect("on_equip_armor");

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

    public static final Supplier<DataComponentType<Unit>> HAS_MAGIC_BARRIER = special("has_magic_barrier", wa -> wa.persistent(Unit.CODEC));
    public static final Supplier<DataComponentType<Unit>> HAS_SAFETY_SHELL = special("has_safety_shell", wa -> wa.persistent(Unit.CODEC));
    public static final Supplier<DataComponentType<Unit>> PREVENT_ZOMBIE_FIRE_SPREAD = special("prevent_zombie_fire_spread", wa -> wa.persistent(Unit.CODEC));

    private static Supplier<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> valueEffect(String name) {
        return LodestoneEnchantmentComponents.valueEffect(ENCHANTMENT_COMPONENTS, name);
    }

    private static Supplier<DataComponentType<List<ConditionalEffect<EnchantmentEntityEffect>>>> entityEffect(String name) {
        return LodestoneEnchantmentComponents.entityEffect(ENCHANTMENT_COMPONENTS, name);
    }

    private static Supplier<DataComponentType<List<TargetedConditionalEffect<EnchantmentEntityEffect>>>> targetedEffect(String name) {
        return LodestoneEnchantmentComponents.targetedEffect(ENCHANTMENT_COMPONENTS, name);
    }

    //TODO: Move this to lodestone
    public static <T> Supplier<DataComponentType<T>> special(String name, Function<DataComponentType.Builder<T>, DataComponentType.Builder<T>> modifier) {
        return ENCHANTMENT_COMPONENTS.register(name, () -> modifier.apply(DataComponentType.builder()).build());
    }
}