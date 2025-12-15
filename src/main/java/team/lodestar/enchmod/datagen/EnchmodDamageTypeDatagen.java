package team.lodestar.enchmod.datagen;

import net.minecraft.data.worldgen.*;
import net.minecraft.resources.*;
import net.minecraft.world.damagesource.*;
import team.lodestar.enchmod.registry.ModDamageTypeKeys;

public class EnchmodDamageTypeDatagen {

    public static void bootstrap(BootstrapContext<DamageType> context) {
        register(context, ModDamageTypeKeys.RAGE);
        register(context, ModDamageTypeKeys.METEOR);
        register(context, ModDamageTypeKeys.BULLSEYE);
        register(context, ModDamageTypeKeys.WHIRLWIND);
        register(context, ModDamageTypeKeys.HEAD_STOMP);
        register(context, ModDamageTypeKeys.SMOKE_BOMB);
        register(context, ModDamageTypeKeys.SHIELD_BASH);
        register(context, ModDamageTypeKeys.MARATHON_PUNT);
        register(context, ModDamageTypeKeys.DRAGONS_DREAM);
        register(context, ModDamageTypeKeys.COUNTER_ATTACK);
        register(context, ModDamageTypeKeys.BLAST_PROTECTION_RETALIATION);

        register(context, ModDamageTypeKeys.SOFT_AND_WET_POP);
        register(context, ModDamageTypeKeys.SOFT_AND_WET_EXPLOSION);
    }

    private static void register(BootstrapContext<DamageType> context, ResourceKey<DamageType> key) {
        context.register(key, new DamageType(key.location().getPath(), 0.1f, DamageEffects.HURT));
    }
}