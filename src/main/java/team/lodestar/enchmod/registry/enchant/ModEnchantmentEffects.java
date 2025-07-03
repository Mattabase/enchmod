package team.lodestar.enchmod.registry.enchant;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.item.enchantment.effects.EnchantmentLocationBasedEffect;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.enchanting.effects.*;

public class ModEnchantmentEffects {
    public static final DeferredRegister<MapCodec<? extends EnchantmentEntityEffect>> ENTITY_EFFECTS = DeferredRegister.create(BuiltInRegistries.ENCHANTMENT_ENTITY_EFFECT_TYPE, EnchMod.MOD_ID);
    public static final DeferredRegister<MapCodec<? extends EnchantmentLocationBasedEffect>> LOCATION_EFFECTS = DeferredRegister.create(BuiltInRegistries.ENCHANTMENT_LOCATION_BASED_EFFECT_TYPE, EnchMod.MOD_ID);

    public static final Holder<MapCodec<? extends EnchantmentLocationBasedEffect>> ATTRIBUTES = registerLocationBasedEffect("attributes", SlotBasedEnchantmentAttributeEffect.CODEC);

    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> PUT_ITEM_IN_BUBBLE = registerEntityEffect("put_item_in_bubble", PutItemInBubbleEffect.CODEC);

    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> DROP_ARROW = registerEntityEffect("drop_arrow", DropArrowEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> LAUNCH_FORWARD = registerEntityEffect("launch_forward", LaunchForwardEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> ADD_RICOCHETS_TO_PROJECTILE = registerEntityEffect("add_ricochets_to_projectile", AddRicochetsToProjectileEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> MODIFY_PROJECTILE_GRAVITY = registerEntityEffect("modify_projectile_gravity", ModifyArrowGravityEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> CREATE_RADIAL_KNOCKBACK = registerEntityEffect("radial_knockback", SkullBreakerEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> APPLY_GRUDGE_EFFECT = registerEntityEffect("apply_grudge_effect", ApplyGrudgeEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> CHARGE_SPIN_ATTACK_EFFECT = registerEntityEffect("charge_spin_attack_effect", ChargeSpinAttackEffect.CODEC);

    public static DeferredHolder<MapCodec<? extends EnchantmentEntityEffect>, MapCodec<? extends EnchantmentEntityEffect>> registerEntityEffect(String name, MapCodec<? extends EnchantmentEntityEffect> entityEffect) {
        return ENTITY_EFFECTS.register(name, () -> entityEffect);
    }
    public static DeferredHolder<MapCodec<? extends EnchantmentLocationBasedEffect>, MapCodec<? extends EnchantmentLocationBasedEffect>> registerLocationBasedEffect(String name, MapCodec<? extends EnchantmentLocationBasedEffect> entityEffect) {
        return LOCATION_EFFECTS.register(name, () -> entityEffect);
    }
}