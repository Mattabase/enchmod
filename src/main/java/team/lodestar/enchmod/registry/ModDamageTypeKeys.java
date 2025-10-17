package team.lodestar.enchmod.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;
import team.lodestar.enchmod.EnchMod;

public class ModDamageTypeKeys {

    public static final ResourceKey<DamageType> SPIN_ATTACK = ResourceKey.create(Registries.DAMAGE_TYPE, EnchMod.path("spin_attack"));
    public static final ResourceKey<DamageType> GRUDGE = ResourceKey.create(Registries.DAMAGE_TYPE, EnchMod.path("grudge"));

    public static final ResourceKey<DamageType> SOFT_AND_WET_POP = ResourceKey.create(Registries.DAMAGE_TYPE, EnchMod.path("bubble_impact"));
    public static final ResourceKey<DamageType> SOFT_AND_WET_EXPLOSION = ResourceKey.create(Registries.DAMAGE_TYPE, EnchMod.path("bubble_explosion"));

}