package team.lodestar.enchmod.datagen.enchantment.database.display;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.enchantment.effects.*;
import team.lodestar.enchmod.common.enchanting.value_display.DisplayedEntityEffect;
import team.lodestar.enchmod.common.enchanting.value_display.math.ComparisonType;
import team.lodestar.enchmod.common.enchanting.value_display.math.OperationType;
import team.lodestar.enchmod.datagen.enchantment.database.dataentry.display.EntityEffectDisplayEntryJsonBody;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentEffects;

import static team.lodestar.enchmod.datagen.enchantment.EnchantmentDatagenSystemCommons.*;

public class EnchantmentEntityEffectDisplayDatagenData {

    public static void init() {
        //VANILLA

        // Apply Mob Effect
        addEntityDisplay(ApplyMobEffect.CODEC)
                .valueReader(vr -> vr.id("enchmod:min_effect_duration"), "Minimum Duration")
                .valueReader(vr -> vr.id("enchmod:max_effect_duration"), "Maximum Duration")
                .valueReader(vr -> vr.id("enchmod:min_effect_amplifier"), "Minimum Potency")
                .valueReader(vr -> vr.id("enchmod:max_effect_amplifier"), "Maximum Potency")
                .valueReader(vr -> vr.id("enchmod:effect_duration"), "Effect Duration")
                .valueReader(vr -> vr.id("enchmod:effect_amplifier"), "Effect Potency")
                .valueCondenser(c -> c.updatedName("enchmod:effect_duration").indices(0, 1).type(ComparisonType.EQUAL))
                .valueCondenser(c -> c.updatedName("enchmod:effect_amplifier").indices(2, 3).type(ComparisonType.EQUAL));

        // Damage Entity
        addEntityDisplay(DamageEntity.CODEC)
                .valueReader(vr -> vr.id("enchmod:min_effect_damage"), "Minimum Effect Damage")
                .valueReader(vr -> vr.id("enchmod:max_effect_damage"), "Maximum Effect Damage")
                .valueReader(vr -> vr.id("enchmod:effect_damage"), "Effect Damage")
                .valueCondenser(c -> c.updatedName("enchmod:effect_damage").indices(0, 1).type(ComparisonType.EQUAL));

        // Ignite
        addEntityDisplay(Ignite.CODEC)
                .valueReader(vr -> vr.id("enchmod:ignite_duration"), "Ignite Duration");

        // Explode
        addEntityDisplay(ExplodeEffect.CODEC)
                .valueReader(vr -> vr.id("enchmod:explosion_knockback"), "Blast Knockback")
                .valueReader(vr -> vr.id("enchmod:explosion_radius"), "Blast Radius");

        // Generic

        addEntityDisplay(ModEnchantmentEffects.REPAIR_ITEM)
                .valueReader(r -> r.id("enchmod:mending_interval"), "Mending Interval")
                .valueReader(r -> r.id("enchmod:mending_restoration"), "Mended Durability");

        addEntityDisplay(ModEnchantmentEffects.APPLY_STACKING_EFFECT)
                .valueReader(r -> r.id("enchmod:stacking_effect_duration"), "Effect Duration")
                .valueReader(r -> r.id("enchmod:stacking_effect_limit"), "Effect Stack Limit");

        addEntityDisplay(ModEnchantmentEffects.DEAL_EFFECT_BASED_DAMAGE)
                .valueReader(r -> r.id("enchmod:damage_per_stack"), "Damage Per Stack");

        // Protections

        // Aspects

        // Projectile Modifiers
        addEntityDisplay(ModEnchantmentEffects.MODIFY_PROJECTILE_GRAVITY)
                .valueReader(r -> r.id("enchmod:projectile_gravity").type(OperationType.MULTIPLY).base(1), "Projectile Gravity");

        addEntityDisplay(ModEnchantmentEffects.MODIFY_PROJECTILE_RICOCHET)
                .valueReader(r -> r.id("enchmod:ricochet_count"), "Ricochets")
                .valueReader(r -> r.id("enchmod:ricochet_damage_gain"), "Damage Gain");

        addEntityDisplay(ModEnchantmentEffects.MODIFY_PROJECTILE_GROWTH)
                .valueReader(r -> r.id("enchmod:growth_damage_gain"), "Damage Gain")
                .valueReader(r -> r.id("enchmod:growth_limit"), "Maximum Gain")
                .valueReader(r -> r.id("enchmod:growth_interval"), "Gain Interval");

        // Arrow Modifiers
        addEntityDisplay(ModEnchantmentEffects.CREATE_BOMB_ARROW)
                .valueReader(r -> r.id("enchmod:detonation_countdown"), "Detonation Delay")
                .valueReader(r -> r.id("enchmod:detonation_damage"), "Explosion Damage")
                .valueReader(r -> r.id("enchmod:detonation_radius"), "Explosion Radius");

        addEntityDisplay(ModEnchantmentEffects.CREATE_NAILING_ARROW)
                .valueReader(r -> r.id("enchmod:carry_duration"), "Carry Duration")
                .valueReader(r -> r.id("enchmod:pin_duration"), "Pin Duration");

        addEntityDisplay(ModEnchantmentEffects.CREATE_ACID_RAIN_ARROW)
                .valueReader(r -> r.id("enchmod:droplet_limit"), "Droplet Limit")
                .valueReader(r -> r.id("enchmod:droplet_interval"), "Droplet Interval");

        // Bubble Enchantments
        addEntityDisplay(ModEnchantmentEffects.SPAWN_BUBBLES)
                .valueReader(r -> r.id("enchmod:bubble_count"))
                .valueReader(r -> r.id("enchmod:bubble_damage"))
                .valueReader(r -> r.id("enchmod:bubble_lifetime"));

        addEntityDisplay(ModEnchantmentEffects.ADD_BUBBLE_TRAIL)
                .valueReader(r -> r.id("enchmod:bubble_interval"))
                .valueReader(r -> r.id("enchmod:bubble_damage"))
                .valueReader(r -> r.id("enchmod:bubble_lifetime"))
                .valueReader(r -> r.id("enchmod:bubble_limit"));

        addEntityDisplay(ModEnchantmentEffects.PUT_ITEM_IN_BUBBLE)
                .valueReader(r -> r.id("enchmod:bubble_lifetime"))
                .valueReader(r -> r.id("enchmod:bubble_speed"));

        addEntityDisplay(ModEnchantmentEffects.CREATE_BUBBLE_ARROW)
                .valueReader(r -> r.id("enchmod:bubble_count"))
                .valueReader(r -> r.id("enchmod:bubble_damage"))
                .valueReader(r -> r.id("enchmod:bubble_lifetime"));

        // Healing Enchantments
        addEntityDisplay(ModEnchantmentEffects.TICK_HEALING_AURA)
                .valueReader(r -> r.id("enchmod:healing_amount"))
                .valueReader(r -> r.id("enchmod:healing_interval"));

        // Stealth Enchantments
        addEntityDisplay(ModEnchantmentEffects.TICK_STEALTH)
                .valueReader(r -> r.id("enchmod:sneak_time"))
                .valueReader(r -> r.id("enchmod:cloak_duration"));

        addEntityDisplay(ModEnchantmentEffects.ENTER_STEALTH)
                .valueReader(r -> r.id("enchmod:cloak_duration"));

        // Enchantment Specific
        addEntityDisplay(ModEnchantmentEffects.APPLY_COUNTER)
                .valueReader(r -> r.id("enchmod:counter_timing"), "Counter Timing");

        addEntityDisplay(ModEnchantmentEffects.TRIGGER_COUNTER)
                .valueReader(r -> r.id("enchmod:counter_damage").type(OperationType.MULTIPLY).base(1).baseAttribute(Attributes.ATTACK_DAMAGE), "Added Damage");

        addEntityDisplay(ModEnchantmentEffects.CHARGE_WHIRLWIND)
                .valueReader(r -> r.id("enchmod:whirlwind_threshold"), "Whirlwind Hit Threshold");

        addEntityDisplay(ModEnchantmentEffects.TRIGGER_WHIRLWIND)
                .valueReader(r -> r.id("enchmod:whirlwind_size"), "Whirlwind Radius")
                .valueReader(r -> r.id("enchmod:whirlwind_damage").type(OperationType.MULTIPLY).base(1).baseAttribute(Attributes.ATTACK_DAMAGE), "Whirlwind Damage");

        addEntityDisplay(ModEnchantmentEffects.RECHARGE_PULL_HOP)
                .valueReader(r -> r.id("enchmod:pull_hop_activations"), "Consecutive Hops")
                .valueReader(r -> r.id("enchmod:pull_hop_velocity"), "Hop Velocity");

        addEntityDisplay(ModEnchantmentEffects.RECHARGE_PIROUETTE)
                .valueReader(r -> r.id("enchmod:pirouette_activations"), "Available Sidesteps")
                .valueReader(r -> r.id("enchmod:pirouette_velocity"), "Sidestep Velocity")
                .valueReader(r -> r.id("enchmod:pirouette_timeframe"), "Sidestep Timeframe");

        addEntityDisplay(ModEnchantmentEffects.TRIGGER_SAFETY_SHELL)
                .valueReader(r -> r.id("enchmod:shell_cooldown"), "Shell Cooldown");

        addEntityDisplay(ModEnchantmentEffects.TRIGGER_MAGIC_BARRIER)
                .valueReader(r -> r.id("enchmod:barrier_cooldown"), "Barrier Cooldown")
                .valueReader(r -> r.id("enchmod:barrier_effectiveness"), "Barrier Effectiveness");

        addEntityDisplay(ModEnchantmentEffects.APPLY_STUN)
                .valueReader(r -> r.id("enchmod:stun_duration"), "Stun Duration");

        addEntityDisplay(ModEnchantmentEffects.APPLY_SUPLEX)
                .valueReader(r -> r.id("enchmod:suplex_force"), "Suplex Force")
                .valueReader(r -> r.id("enchmod:suplex_influence_duration"), "");

        addEntityDisplay(ModEnchantmentEffects.TICK_MARATHON)
                .valueReader(r -> r.id("enchmod:warm_up_duration"), "Warm Up Time")
                .valueReader(r -> r.id("enchmod:marathon_sprint_speed").type(OperationType.MULTIPLY).base(10).baseAttribute(Attributes.MOVEMENT_SPEED), "Marathon Sprint Speed")
                .valueReader(r -> r.id("enchmod:marathon_punt_damage"), "Marathon Punt Damage")
                .valueReader(r -> r.id("enchmod:marathon_punt_force"), "Marathon Punt Force");

        addEntityDisplay(ModEnchantmentEffects.TRIGGER_PERIL)
                .valueReader(r -> r.id("enchmod:peril_damage"), "Base Peril Damage");

        addEntityDisplay(ModEnchantmentEffects.TRIGGER_RIPPER)
                .valueReader(r -> r.id("enchmod:spike_count"), "Power Spike Count");

        addEntityDisplay(ModEnchantmentEffects.TRIGGER_WIND_UP)
                .valueReader(r -> r.id("enchmod:wind_up_duration"), "Effect Duration");

        addEntityDisplay(ModEnchantmentEffects.TRIGGER_METEOR)
                .valueReader(r -> r.id("enchmod:meteor_radius"), "Impact Radius")
                .valueReader(r -> r.id("enchmod:meteor_damage"), "Impact Damage")
                .valueReader(r -> r.id("enchmod:meteor_cooldown"), "Meteor Cooldown");

        addEntityDisplay(ModEnchantmentEffects.TICK_HEAD_STOMPER)
                .valueReader(r -> r.id("enchmod:base_stomp_damage"), "Stomp Damage")
                .valueReader(r -> r.id("enchmod:stomp_damage_per_fallen_block"), "Stomp Damage Gain")
                .valueReader(r -> r.id("enchmod:stomp_knockback_force"), "Knockback Force");

        addEntityDisplay(ModEnchantmentEffects.TRIGGER_SHOCKWAVE)
                .valueReader(r -> r.id("enchmod:shockwave_force"), "Shockwave Force")
                .valueReader(r -> r.id("enchmod:shockwave_launch"), "Shockwave Launch");

        addEntityDisplay(ModEnchantmentEffects.TRIGGER_SOUL_EATER)
                .valueReader(r -> r.id("enchmod:restored_health"), "Health Gain")
                .valueReader(r -> r.id("enchmod:restored_hunger"), "Hunger Gain");

        addEntityDisplay(ModEnchantmentEffects.TRIGGER_SHIELD_BASH)
                .valueReader(r -> r.id("enchmod:bash_damage"), "Bash Damage")
                .valueReader(r -> r.id("enchmod:bash_force"), "Bash Force")
                .valueReader(r -> r.id("enchmod:bash_cooldown"), "Bash Cooldown");

        addEntityDisplay(ModEnchantmentEffects.TRIGGER_SOUL_RUPTURE)
                .valueReader(r -> r.id("enchmod:soul_rupture_damage"), "Rupture Damage")
                .valueReader(r -> r.id("enchmod:soul_rupture_radius"), "Rupture Radius")
                .valueReader(r -> r.id("enchmod:soul_rupture_delay"), "Rupture Delay");

        addEntityDisplay(ModEnchantmentEffects.TICK_PETRIFYING_GAZE)
                .valueReader(r -> r.id("enchmod:potency"), "Potency")
                .valueReader(r -> r.id("enchmod:range"), "Range");

        addEntityDisplay(ModEnchantmentEffects.TRIGGER_COUNTER_PULSE)
                .valueReader(r -> r.id("enchmod:pulse_knockback"), "Pulse Knockback")
                .valueReader(r -> r.id("enchmod:pulse_radius"), "Pulse Radius");

        addEntityDisplay(ModEnchantmentEffects.TRIGGER_SOMERSAULT_FLIP)
                .valueReader(r -> r.id("enchmod:somersault_launch"), "Somersault Launch")
                .valueReader(r -> r.id("enchmod:somersault_recoil"), "Somersault Recoil");
    }

    public static EntityEffectDisplayEntryJsonBody addEntityDisplay(MapCodec<? extends EnchantmentEntityEffect> codec) {
        return addEntityDisplay(DisplayedEntityEffect.getComponentId(codec));
    }

    public static EntityEffectDisplayEntryJsonBody addEntityDisplay(Holder<MapCodec<? extends EnchantmentEntityEffect>> codec) {
        return addEntityDisplay(codec.value());
    }

    public static EntityEffectDisplayEntryJsonBody addEntityDisplay(ResourceLocation key) {
        return addData(key, EntityEffectDisplayEntryJsonBody::new);
    }
}