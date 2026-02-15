package team.lodestar.enchmod.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;
import team.lodestar.enchmod.EnchMod;

public class ModDamageTypeKeys {
    //TODO add lang entries for these
    public static final ResourceKey<DamageType> RAGE = ResourceKey.create(Registries.DAMAGE_TYPE, EnchMod.path("rage"));
    public static final ResourceKey<DamageType> METEOR = ResourceKey.create(Registries.DAMAGE_TYPE, EnchMod.path("meteor"));
    public static final ResourceKey<DamageType> BULLSEYE = ResourceKey.create(Registries.DAMAGE_TYPE, EnchMod.path("bullseye"));
    public static final ResourceKey<DamageType> WHIRLWIND = ResourceKey.create(Registries.DAMAGE_TYPE, EnchMod.path("whirlwind"));
    public static final ResourceKey<DamageType> HEAD_STOMP = ResourceKey.create(Registries.DAMAGE_TYPE, EnchMod.path("head_stomp"));
    public static final ResourceKey<DamageType> SMOKE_BOMB = ResourceKey.create(Registries.DAMAGE_TYPE, EnchMod.path("smoke_bomb"));
    public static final ResourceKey<DamageType> SHIELD_BASH = ResourceKey.create(Registries.DAMAGE_TYPE, EnchMod.path("shield_bash"));
    public static final ResourceKey<DamageType> BOMB_ARROWS = ResourceKey.create(Registries.DAMAGE_TYPE, EnchMod.path("bomb_arrows"));
    public static final ResourceKey<DamageType> MARATHON_PUNT = ResourceKey.create(Registries.DAMAGE_TYPE, EnchMod.path("marathon_punt"));
    public static final ResourceKey<DamageType> DRAGONS_DREAM = ResourceKey.create(Registries.DAMAGE_TYPE, EnchMod.path("dragons_dream"));
    public static final ResourceKey<DamageType> COUNTER_ATTACK = ResourceKey.create(Registries.DAMAGE_TYPE, EnchMod.path("counter_attack"));
    public static final ResourceKey<DamageType> SOFT_AND_WET_POP = ResourceKey.create(Registries.DAMAGE_TYPE, EnchMod.path("bubble_impact"));
    public static final ResourceKey<DamageType> BLAST_PROTECTION_RETALIATION = ResourceKey.create(Registries.DAMAGE_TYPE, EnchMod.path("blast_protection_retaliation"));
    public static final ResourceKey<DamageType> SOUL_RAPTURE = ResourceKey.create(Registries.DAMAGE_TYPE, EnchMod.path("soul_rapture"));

}