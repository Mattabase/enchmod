package team.lodestar.enchmod.datagen;

import net.minecraft.data.worldgen.*;
import net.minecraft.resources.*;
import net.minecraft.world.damagesource.*;
import team.lodestar.enchmod.registry.ModDamageTypeKeys;

public class EnchmodDamageTypeDatagen {

    public static void bootstrap(BootstrapContext<DamageType> context) {
        register(context, ModDamageTypeKeys.SPIN_ATTACK);
        register(context, ModDamageTypeKeys.RAGE);
        register(context, ModDamageTypeKeys.COUNTER_ATTACK);
        register(context, ModDamageTypeKeys.SOFT_AND_WET_POP);
        register(context, ModDamageTypeKeys.SOFT_AND_WET_EXPLOSION);
    }

    private static void register(BootstrapContext<DamageType> context, ResourceKey<DamageType> key) {
        context.register(key, new DamageType(key.location().getPath(), 0.1f, DamageEffects.HURT));
    }
}