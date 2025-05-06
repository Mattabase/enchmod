package team.lodestar.enchmod.registry.enchant;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.enchanting.effects.*;

import java.util.List;

public class ModEnchantmentEffects {
    public static final DeferredRegister<MapCodec<? extends EnchantmentEntityEffect>> ENCHANTMENT_EFFECTS = DeferredRegister.create(BuiltInRegistries.ENCHANTMENT_ENTITY_EFFECT_TYPE, EnchMod.MOD_ID);

    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> PUT_ITEM_IN_BUBBLE = registerEntityEffect("put_item_in_bubble", PutItemInBubbleEffect.CODEC);

    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> DROP_ARROW = registerEntityEffect("drop_arrow", DropArrowEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> LAUNCH_FORWARD = registerEntityEffect("launch_forward", LaunchForwardEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> ADD_RICOCHETS_TO_PROJECTILE = registerEntityEffect("add_ricochets_to_projectile", AddRicochetsToProjectileEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> MODIFY_PROJECTILE_GRAVITY = registerEntityEffect("modify_projectile_gravity", ModifyArrowGravityEffect.CODEC);

    public static DeferredHolder<MapCodec<? extends EnchantmentEntityEffect>, MapCodec<? extends EnchantmentEntityEffect>> registerEntityEffect(String name, MapCodec<? extends EnchantmentEntityEffect> entityEffect) {
        return ENCHANTMENT_EFFECTS.register(name, () -> entityEffect);
    }
}