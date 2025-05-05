package team.lodestar.enchmod.registry;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.enchantment.effects.AddItemInBubble;
import team.lodestar.enchmod.enchantment.effects.AddRicochetsToProjectile;
import team.lodestar.enchmod.enchantment.effects.LaunchForward;
import team.lodestar.enchmod.enchantment.effects.ModifyArrowGravity;

import java.util.List;

public class ModEnchantmentEffects {
    public static final DeferredRegister<DataComponentType<?>> ENCHANTMENT_EFFECT_COMPONENTS = DeferredRegister.create(BuiltInRegistries.ENCHANTMENT_EFFECT_COMPONENT_TYPE, EnchMod.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> RECOIL = ENCHANTMENT_EFFECT_COMPONENTS.register("recoil", () -> (DataComponentType.<List<ConditionalEffect<EnchantmentValueEffect>>>builder()
            .persistent(ConditionalEffect.codec(EnchantmentValueEffect.CODEC, LootContextParamSets.ENCHANTED_ITEM).listOf())
            .build()));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<ConditionalEffect<EnchantmentEntityEffect>>>> ON_SHOOT = ENCHANTMENT_EFFECT_COMPONENTS.register("on_shoot", () -> (DataComponentType.<List<ConditionalEffect<EnchantmentEntityEffect>>>builder()
            .persistent(ConditionalEffect.codec(EnchantmentEntityEffect.CODEC, LootContextParamSets.ENCHANTED_ENTITY).listOf())
            .build()));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<ConditionalEffect<EnchantmentEntityEffect>>>> DROP_SPAWNED = ENCHANTMENT_EFFECT_COMPONENTS.register("drop_spawned", () -> (DataComponentType.<List<ConditionalEffect<EnchantmentEntityEffect>>>builder()
            .persistent(ConditionalEffect.codec(EnchantmentEntityEffect.CODEC, LootContextParamSets.ENCHANTED_ENTITY).listOf())
            .build()));

    public static final DeferredRegister<MapCodec<? extends EnchantmentEntityEffect>> ENCHANTMENT_ENTITY_EFFECTS = DeferredRegister.create(BuiltInRegistries.ENCHANTMENT_ENTITY_EFFECT_TYPE, EnchMod.MOD_ID);
    public static DeferredHolder<MapCodec<? extends EnchantmentEntityEffect>, MapCodec<? extends EnchantmentEntityEffect>> registerEntityEffect(String name, MapCodec<? extends EnchantmentEntityEffect> entityEffect) {
        return ENCHANTMENT_ENTITY_EFFECTS.register(name, () -> entityEffect);
    }

    public static final DeferredHolder<MapCodec<? extends EnchantmentEntityEffect>, MapCodec<? extends EnchantmentEntityEffect>> LAUNCH_FORWARD = registerEntityEffect("launch_forward", LaunchForward.CODEC);
    public static final DeferredHolder<MapCodec<? extends EnchantmentEntityEffect>, MapCodec<? extends EnchantmentEntityEffect>> ADD_RICOCHETS_TO_PROJECTILE = registerEntityEffect("add_ricochets_to_projectile", AddRicochetsToProjectile.CODEC);
    public static final DeferredHolder<MapCodec<? extends EnchantmentEntityEffect>, MapCodec<? extends EnchantmentEntityEffect>> ADD_ITEM_IN_BUBBLE = registerEntityEffect("add_item_in_bubble", AddItemInBubble.CODEC);
    public static final DeferredHolder<MapCodec<? extends EnchantmentEntityEffect>, MapCodec<? extends EnchantmentEntityEffect>> MODIFY_PROJECTILE_GRAVITY = registerEntityEffect("modify_projectile_gravity", ModifyArrowGravity.CODEC);

    public static void register(IEventBus bus) {
        ENCHANTMENT_EFFECT_COMPONENTS.register(bus);
        ENCHANTMENT_ENTITY_EFFECTS.register(bus);
    }
}
