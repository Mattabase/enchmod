package team.lodestar.enchmod.registry;

import net.minecraft.core.registries.*;
import net.minecraft.world.effect.*;
import net.neoforged.neoforge.registries.*;
import team.lodestar.enchmod.*;
import team.lodestar.enchmod.common.effect.*;
import team.lodestar.enchmod.common.effect.aspect.EnflamedEffect;
import team.lodestar.enchmod.common.effect.aspect.EnfluxedEffect;
import team.lodestar.enchmod.common.effect.aspect.EnfrostedEffect;
import team.lodestar.enchmod.common.effect.stun.DazedEffect;
import team.lodestar.enchmod.common.effect.stun.StunnedEffect;
import team.lodestar.enchmod.common.effect.windup.RangedWindUpEffect;
import team.lodestar.enchmod.common.effect.windup.ToolWindUpEffect;
import team.lodestar.enchmod.common.effect.windup.MeleeWindUpEffect;

public class ModMobEffectTypes {

    public static final DeferredRegister<MobEffect> EFFECT_TYPES = DeferredRegister.create(BuiltInRegistries.MOB_EFFECT, EnchMod.MODID);

    public static final DeferredHolder<MobEffect, MobEffect> STUNNED = EFFECT_TYPES.register("stunned", StunnedEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> DAZED = EFFECT_TYPES.register("dazed", DazedEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> ENFLAMED = EFFECT_TYPES.register("enflamed", EnflamedEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> ENFROSTED = EFFECT_TYPES.register("enfrosted", EnfrostedEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> ENFLUXED = EFFECT_TYPES.register("enfluxed", EnfluxedEffect::new);


    public static final DeferredHolder<MobEffect, MobEffect> RAGE = EFFECT_TYPES.register("rage", RageEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> SMITE = EFFECT_TYPES.register("smite", SmiteEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> FRENZY = EFFECT_TYPES.register("frenzy", FrenzyEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> COUNTER = EFFECT_TYPES.register("counter", CounterEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> BULLSEYE = EFFECT_TYPES.register("bullseye", BullseyeEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> BLOODLUST = EFFECT_TYPES.register("bloodlust", BloodlustEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> DRAGONS_DREAM = EFFECT_TYPES.register("unfavorable_direction", DragonsDreamEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> CLOAKED = EFFECT_TYPES.register("cloaked", CloakedEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> TOOL_WIND_UP = EFFECT_TYPES.register("tool_wind_up", ToolWindUpEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> WEAPON_WIND_UP = EFFECT_TYPES.register("weapon_wind_up", MeleeWindUpEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> RANGED_WIND_UP = EFFECT_TYPES.register("ranged_wind_up", RangedWindUpEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> PETRIFYING_GAZE = EFFECT_TYPES.register("petrifying_gaze", PetrifyingGazeEffect::new);
}