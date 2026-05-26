package team.lodestar.enchmod.registry.enchant;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.item.enchantment.effects.EnchantmentLocationBasedEffect;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.enchanting.effect.*;
import team.lodestar.enchmod.common.enchanting.effect.cloaked.EnterStealthEffect;
import team.lodestar.enchmod.common.enchanting.effect.cloaked.TickStealthEffect;
import team.lodestar.enchmod.common.enchanting.effect.projectile.*;
import team.lodestar.enchmod.common.enchanting.effect.projectile.arrow.*;
import team.lodestar.enchmod.common.enchanting.effect.counter_attack.ApplyCounterEffect;
import team.lodestar.enchmod.common.enchanting.effect.counter_attack.TriggerCounterDamageEffect;
import team.lodestar.enchmod.common.enchanting.effect.generic.ApplyStackingEffect;
import team.lodestar.enchmod.common.enchanting.effect.DealEffectBasedDamageEffect;
import team.lodestar.enchmod.common.enchanting.effect.generic.RepairItemEffect;
import team.lodestar.enchmod.common.enchanting.effect.projectile.aspect.*;
import team.lodestar.enchmod.common.enchanting.effect.protection.BlastProtectionRetaliate;
import team.lodestar.enchmod.common.enchanting.effect.protection.FireProtectionIgnite;
import team.lodestar.enchmod.common.enchanting.effect.whirlwind.ChargeWhirlwindEffect;
import team.lodestar.enchmod.common.enchanting.effect.whirlwind.TriggerWhirlwindEffect;

public class ModEnchantmentEffects {
    public static final DeferredRegister<MapCodec<? extends EnchantmentEntityEffect>> ENTITY_EFFECTS = DeferredRegister.create(BuiltInRegistries.ENCHANTMENT_ENTITY_EFFECT_TYPE, EnchMod.MODID);
    public static final DeferredRegister<MapCodec<? extends EnchantmentLocationBasedEffect>> LOCATION_EFFECTS = DeferredRegister.create(BuiltInRegistries.ENCHANTMENT_LOCATION_BASED_EFFECT_TYPE, EnchMod.MODID);

    //Generic
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> DROP_ARROW = registerEntityEffect("drop_arrow", DropArrowEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> REPAIR_ITEM = registerEntityEffect("repair_item", RepairItemEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> APPLY_STACKING_EFFECT = registerEntityEffect("apply_stacking_effect", ApplyStackingEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> DEAL_EFFECT_BASED_DAMAGE = registerEntityEffect("deal_effect_based_damage", DealEffectBasedDamageEffect.CODEC);

    //Protections
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> FIRE_PROTECTION_IGNITE = registerEntityEffect("fire_protection_ignite", FireProtectionIgnite.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> BLAST_PROTECTION_RETALIATE = registerEntityEffect("blast_protection_retaliate", BlastProtectionRetaliate.CODEC);

    //Aspects
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> APPLY_FIRE_ASPECT = registerEntityEffect("trigger_fire_aspect", TriggerFireAspectEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> APPLY_FROST_ASPECT = registerEntityEffect("trigger_frost_aspect", TriggerFrostAspectEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> APPLY_FLUX_ASPECT = registerEntityEffect("trigger_flux_aspect", TriggerFluxAspectEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> ADD_PROJECTILE_FIRE_ASPECT = registerEntityEffect("add_fire_aspect_to_projectile", AddFireAspectToProjectileEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> ADD_PROJECTILE_FROST_ASPECT = registerEntityEffect("add_frost_aspect_to_projectile", AddFrostAspectToProjectileEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> ADD_PROJECTILE_FLUX_ASPECT = registerEntityEffect("add_flux_aspect_to_projectile", AddFluxAspectToProjectileEffect.CODEC);

    //Projectile Modifiers
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> MODIFY_PROJECTILE_GRAVITY = registerEntityEffect("modify_projectile_gravity", ModifyProjectileGravityEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> MODIFY_PROJECTILE_RICOCHET = registerEntityEffect("add_ricochet_to_projectile", AddRicochetToProjectileEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> MODIFY_PROJECTILE_GROWTH = registerEntityEffect("add_growth_to_projectile", AddGrowthToProjectileEffect.CODEC);

    //Arrow Modifiers
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> CREATE_BOMB_ARROW = registerEntityEffect("create_bomb_arrow", CreateBombArrowEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> CREATE_HEAVY_ARROW = registerEntityEffect("create_heavy_arrow", CreateHeavyArrowEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> CREATE_NAILING_ARROW = registerEntityEffect("create_nailing_arrow", CreateNailingArrowEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> CREATE_ACID_RAIN_ARROW = registerEntityEffect("create_acid_rain_arrow", CreateAcidRainArrowEffect.CODEC);

    //Bubble Enchantments
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> SPAWN_BUBBLES = registerEntityEffect("spawn_bubbles", SpawnBubblesEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> ADD_BUBBLE_TRAIL = registerEntityEffect("add_bubble_trail", AddBubbleTrailToProjectileEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> PUT_ITEM_IN_BUBBLE = registerEntityEffect("put_item_in_bubble", PutItemInBubbleEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> CREATE_BUBBLE_ARROW = registerEntityEffect("create_bubble_arrow", CreateBubbleArrowEffect.CODEC);

    //Healing Enchantments
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> TICK_HEALING_AURA = registerEntityEffect("tick_healing_aura", TickHealingAuraEffect.CODEC);

    //Stealth Enchantments
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> TICK_STEALTH = registerEntityEffect("tick_stealth", TickStealthEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> ENTER_STEALTH = registerEntityEffect("enter_stealth", EnterStealthEffect.CODEC);

    //Enchantment Specific
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> APPLY_COUNTER = registerEntityEffect("apply_counter", ApplyCounterEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> TRIGGER_COUNTER = registerEntityEffect("trigger_counter", TriggerCounterDamageEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> CHARGE_WHIRLWIND = registerEntityEffect("charge_whirlwind", ChargeWhirlwindEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> TRIGGER_WHIRLWIND = registerEntityEffect("trigger_whirlwind", TriggerWhirlwindEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> RECHARGE_PULL_HOP = registerEntityEffect("recharge_pull_hop", RechargePullHopEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> RECHARGE_PIROUETTE = registerEntityEffect("recharge_pirouette", RechargePirouetteEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> TRIGGER_SAFETY_SHELL = registerEntityEffect("trigger_safety_shell", TriggerSafetyShellEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> TRIGGER_MAGIC_BARRIER = registerEntityEffect("trigger_magic_barrier", TriggerMagicBarrierEffect.CODEC);


    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> VOID_ITEM = registerEntityEffect("void_item", VoidItemEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> APPLY_STUN = registerEntityEffect("apply_stun", ApplyStunEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> APPLY_SUPLEX = registerEntityEffect("apply_suplex", ApplySuplexEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> TICK_MARATHON = registerEntityEffect("tick_marathon", TickMarathonEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> TRIGGER_PERIL = registerEntityEffect("trigger_peril", TriggerPerilEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> TRIGGER_RIPPER = registerEntityEffect("trigger_ripper", TriggerRipperEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> TRIGGER_WIND_UP = registerEntityEffect("trigger_wind_up", TriggerWindUpEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> TRIGGER_METEOR = registerEntityEffect("trigger_meteor", TriggerMeteorSlamEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> TICK_HEAD_STOMPER = registerEntityEffect("tick_head_stomper", TickHeadStomperEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> TRIGGER_SHOCKWAVE = registerEntityEffect("trigger_shockwave", TriggerShockwaveEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> TRIGGER_SOUL_EATER = registerEntityEffect("trigger_soul_eater", TriggerSoulEaterEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> TRIGGER_SHIELD_BASH = registerEntityEffect("trigger_shield_bash", TriggerShieldBashEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> TRIGGER_SOUL_RUPTURE = registerEntityEffect("trigger_soul_rupture", TriggerSoulRuptureEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> TICK_PETRIFYING_GAZE = registerEntityEffect("tick_petrifying_gaze", TickPetrifyingGazeEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> TRIGGER_COUNTER_PULSE = registerEntityEffect("trigger_counter_pulse", TriggerCounterPulseEffect.CODEC);
    public static final Holder<MapCodec<? extends EnchantmentEntityEffect>> TRIGGER_SOMERSAULT_FLIP = registerEntityEffect("trigger_somersault_flip", TriggerSomersaultFlipEffect.CODEC);

    public static DeferredHolder<MapCodec<? extends EnchantmentEntityEffect>, MapCodec<? extends EnchantmentEntityEffect>> registerEntityEffect(String name, MapCodec<? extends EnchantmentEntityEffect> entityEffect) {
        return ENTITY_EFFECTS.register(name, () -> entityEffect);
    }
    public static DeferredHolder<MapCodec<? extends EnchantmentLocationBasedEffect>, MapCodec<? extends EnchantmentLocationBasedEffect>> registerLocationBasedEffect(String name, MapCodec<? extends EnchantmentLocationBasedEffect> locationEffect) {
        return LOCATION_EFFECTS.register(name, () -> locationEffect);
    }
}