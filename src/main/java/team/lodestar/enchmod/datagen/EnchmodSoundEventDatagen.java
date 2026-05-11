package team.lodestar.enchmod.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.SoundDefinition;
import net.neoforged.neoforge.common.data.SoundDefinitionsProvider;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.lodestone.modules.datagen.providers.sound.LodestoneSoundEventSystem;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class EnchmodSoundEventDatagen extends LodestoneSoundEventSystem {

    public EnchmodSoundEventDatagen(PackOutput packOutput, ExistingFileHelper existingFileHelper) {
        super(packOutput, EnchMod.MODID, existingFileHelper);
    }

    @Override
    public void registerSounds() {
        add(ModSoundEvents.ENCHANTMENT_TABLE_OPEN, s -> s.with(allSounds("ui/open")));
        add(ModSoundEvents.ENCHANTMENT_TABLE_REROLL, s -> s.with(allSounds("ui/reroll")));
        add(ModSoundEvents.ENCHANTMENT_TABLE_UPGRADE, s -> s.with(sound("ui/upgrade")));
        add(ModSoundEvents.ENCHANTMENT_TABLE_CLOSE, s -> s.with(allSounds("ui/close")));
        add(ModSoundEvents.ENCHANTMENT_TABLE_FILL, s -> s.with(sound("ui/fill")));
        add(ModSoundEvents.NO, s -> s.with(allSounds("minecraft:mob/villager/no")));

        add(ModSoundEvents.BLAST_PROTECTION_RETALIATION, s -> s.with(allSounds("enchant/explode", se -> se.pitch(1.2f))));

        add(ModSoundEvents.GROWTH, s -> s.with(sound("enchant/growth/growth")));
        add(ModSoundEvents.SHOCKWAVE, s -> s.with(allSounds("minecraft:entity/player/attack/sweep", se -> se.pitch(1.75f))));
        add(ModSoundEvents.WHIRLWIND, s -> s.with(allSounds("enchant/whirlwind/whirlwind")));
        add(ModSoundEvents.HEAD_STOMP, s -> s.with(allSounds("enchant/head_stomper/stomp")));
        add(ModSoundEvents.SHIELD_BASH, s -> s.with(allSounds("enchant/shield_bash/bash")));
        add(ModSoundEvents.METEOR_SLAM, s -> s.with(allSounds("minecraft:random/explode", se -> se.pitch(0.75f))));
        add(ModSoundEvents.SKULL_BREAKER, s -> s.with(allSounds("enchant/skull_breaker/stun")));
        add(ModSoundEvents.RICOCHET_BOUNCE, s -> s.with(allSounds("enchant/ricochet/bounce")));
        add(ModSoundEvents.STEALTH_CLOAKING, s -> s.with(allSounds("minecraft:mob/phantom/flap", se -> se.pitch(0.6f))));
        add(ModSoundEvents.BOMB_ARROW_DETONATION, s -> s.with(allSounds("enchant/explode", se -> se.pitch(1.4f))));
        add(ModSoundEvents.SOUL_RUPTURE, s -> s.with(allSounds("enchant/explode", se -> se.pitch(1.0f))));

        add(ModSoundEvents.PETRIFYING_GAZE_CAST, s -> s.with(allSounds("enchant/petrifying_gaze/cast")));
        add(ModSoundEvents.PETRIFYING_GAZE_LOOP, s -> s.with(sound("enchant/petrifying_gaze/loop")));
        add(ModSoundEvents.PETRIFYING_GAZE_LOOP_STEREO, s -> s.with(sound("enchant/petrifying_gaze/loop_stereo")));

        add(ModSoundEvents.TRIGGER_TWIN_CATCH, s -> s.with(allSounds("enchant/twin_catch/lucky")));
        add(ModSoundEvents.TRIGGER_PULL_HOOK, s -> s.with(allSounds("enchant/pull_hook/pull")));


        add(ModSoundEvents.PULL_HOP_DASH, s -> s.with(allSounds("enchant/pull_hop/dash")));
        //add(ModSoundEvents.PULL_HOP_CHARGE, s -> s.with(allSounds("enchant/pull_hop/charge")));

        add(ModSoundEvents.SOUL_EATER_ABSORB, s -> s.with(allSounds("enchant/soul_eater/absorb")));
        add(ModSoundEvents.SOUL_EATER_RELEASE, s -> s.with(allSounds("enchant/soul_eater/release")));

        add(ModSoundEvents.FLUX_ASPECT_ZAP, s -> s.with(allSounds("enchant/flux_aspect/zap")));
        add(ModSoundEvents.FLUX_ASPECT_CHAIN, s -> s.with(allSounds("enchant/flux_aspect/chain")));

        add(ModSoundEvents.MARATHON_LIGHT_PUNT, s -> s.with(allSounds("enchant/marathon/punt_light")));
        add(ModSoundEvents.MARATHON_LIGHT_IMPACT, s -> s.with(allSounds("enchant/marathon/impact_light")));
        add(ModSoundEvents.MARATHON_HEAVY_PUNT, s -> s.with(allSounds("enchant/marathon/punt_heavy")));
        add(ModSoundEvents.MARATHON_HEAVY_IMPACT, s -> s.with(allSounds("enchant/marathon/impact_heavy")));

        add(ModSoundEvents.COUNTER_BLOCK, s -> s.with(allSounds("enchant/counter_attack/counter")));
        add(ModSoundEvents.COUNTER_ATTACK, s -> s.with(allSounds("enchant/counter_attack/attack")));

        add(ModSoundEvents.DRAGONS_DREAM_SCAN, s -> s.with(allSounds("enchant/vector_reading/scan")));
        add(ModSoundEvents.DRAGONS_DREAM_DAMAGE, s -> s.with(allSounds("enchant/vector_reading/hit")));
        add(ModSoundEvents.DRAGONS_DREAM_INDICATE, s -> s.with(allSounds("enchant/vector_reading/indicate")));

        add(ModSoundEvents.POWER_SPIKE_BOUNCE_LIGHT, s -> s.with(sound("entity/power_spike/bounce_light")));
        add(ModSoundEvents.POWER_SPIKE_BOUNCE_MEDIUM, s -> s.with(sound("entity/power_spike/bounce_medium")));
        add(ModSoundEvents.POWER_SPIKE_BOUNCE_HEAVY, s -> s.with(sound("entity/power_spike/bounce_heavy")));
        add(ModSoundEvents.POWER_SPIKE_PICKUP, s -> s.with(allSounds("entity/power_spike/pickup")));

        add(ModSoundEvents.WIND_UP_CHARGE, s -> s.with(allSounds("enchant/wind_up/charge")));
        add(ModSoundEvents.WIND_UP_DISCHARGE, s -> s.with(allSounds("enchant/wind_up/discharge")));

        add(ModSoundEvents.SOFT_AND_WET_POP, s -> s.with(allSounds("enchant/bubble_arrows/pop")));
//        add(ModSoundEvents.SOFT_AND_WET_EXPLODE, s -> s.with(allSounds("enchant/bubble_arrows/explode", 3)));

        add(ModSoundEvents.ACID_RAIN_DRIP, s -> s.with(allSounds("enchant/acid_rain/drip")));
//        add(ModSoundEvents.ACID_RAIN_SIZZLE, s -> s.with(allSounds("enchant/acid_rain/sizzle", 4)));
    }
}
