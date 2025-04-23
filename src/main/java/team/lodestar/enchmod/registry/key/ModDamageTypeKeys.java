package team.lodestar.enchmod.registry.key;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;
import team.lodestar.enchmod.EnchMod;

public class ModDamageTypeKeys {

    public static final ResourceKey<DamageType> TRIDENT = ResourceKey.create(Registries.DAMAGE_TYPE, EnchMod.path("trident"));

}