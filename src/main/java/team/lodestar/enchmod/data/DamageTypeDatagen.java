package team.lodestar.enchmod.data;

import net.minecraft.data.worldgen.*;
import net.minecraft.resources.*;
import net.minecraft.world.damagesource.*;
import team.lodestar.enchmod.registry.key.ModDamageTypeKeys;

public class DamageTypeDatagen {

    public static void bootstrap(BootstrapContext<DamageType> context) {
        register(context, ModDamageTypeKeys.TRIDENT);
    }

    private static void register(BootstrapContext<DamageType> context, ResourceKey<DamageType> key) {
        context.register(key, new DamageType(key.location().getPath(), 0.1f, DamageEffects.HURT));
    }
}