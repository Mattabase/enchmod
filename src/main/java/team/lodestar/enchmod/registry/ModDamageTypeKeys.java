package team.lodestar.enchmod.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;
import team.lodestar.enchmod.EnchMod;

public class ModDamageTypeKeys {

    public static final ResourceKey<DamageType> RAGE = ResourceKey.create(Registries.DAMAGE_TYPE, EnchMod.path("rage"));
    public static final ResourceKey<DamageType> SPIN_ATTACK = ResourceKey.create(Registries.DAMAGE_TYPE, EnchMod.path("spin_attack"));
    public static final ResourceKey<DamageType> SHIELD_BASH = ResourceKey.create(Registries.DAMAGE_TYPE, EnchMod.path("shield_bash"));
    public static final ResourceKey<DamageType> COUNTER_ATTACK = ResourceKey.create(Registries.DAMAGE_TYPE, EnchMod.path("counter_attack"));

    public static final ResourceKey<DamageType> SOFT_AND_WET_POP = ResourceKey.create(Registries.DAMAGE_TYPE, EnchMod.path("bubble_impact"));
    public static final ResourceKey<DamageType> SOFT_AND_WET_EXPLOSION = ResourceKey.create(Registries.DAMAGE_TYPE, EnchMod.path("bubble_explosion"));

}