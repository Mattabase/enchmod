package team.lodestar.enchmod.registry;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.JukeboxSong;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import team.lodestar.enchmod.EnchMod;

public class ModSoundEvents {

    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, EnchMod.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> DEPRECATED_ENCHANTMENT_TABLE_OPEN = register(SoundEvent.createVariableRangeEvent(EnchMod.path("enchantment_table_opened")));
    public static final DeferredHolder<SoundEvent, SoundEvent> DEPRECATED_ENCHANTMENT_TABLE_REROLL = register(SoundEvent.createVariableRangeEvent(EnchMod.path("enchantments_rerolled")));
    public static final DeferredHolder<SoundEvent, SoundEvent> DEPRECATED_ENCHANTMENT_TABLE_UPGRADE = register(SoundEvent.createVariableRangeEvent(EnchMod.path("item_enchantments_upgraded")));
    public static final DeferredHolder<SoundEvent, SoundEvent> DEPRECATED_ENCHANTMENT_TABLE_CLOSE = register(SoundEvent.createVariableRangeEvent(EnchMod.path("enchantment_table_closed")));
    public static final DeferredHolder<SoundEvent, SoundEvent> DEPRECATED_ENCHANTMENT_TABLE_FILL = register(SoundEvent.createVariableRangeEvent(EnchMod.path("item_enchantments_fill")));


    public static final DeferredHolder<SoundEvent, SoundEvent> ENCHANTMENT_BOOK_CLOSED = register(SoundEvent.createVariableRangeEvent(EnchMod.path("enchantment_book_closed")));

    public static final DeferredHolder<SoundEvent, SoundEvent> RUNE_INSERT = register(SoundEvent.createVariableRangeEvent(EnchMod.path("rune_inserted")));
    public static final DeferredHolder<SoundEvent, SoundEvent> RUNE_EXTRACT = register(SoundEvent.createVariableRangeEvent(EnchMod.path("rune_extracted")));
    public static final DeferredHolder<SoundEvent, SoundEvent> RUNE_SWEETENER = register(SoundEvent.createVariableRangeEvent(EnchMod.path("rune_sweetener")));

    public static final DeferredHolder<SoundEvent, SoundEvent> FLUX_ASPECT_APPLY = register(SoundEvent.createVariableRangeEvent(EnchMod.path("flux_aspect_reverberates")));
    public static final DeferredHolder<SoundEvent, SoundEvent> FLUX_ASPECT_CHAIN = register(SoundEvent.createVariableRangeEvent(EnchMod.path("flux_aspect_chains")));


    public static final DeferredHolder<SoundEvent, SoundEvent> BLAST_PROTECTION_RETALIATION = register(SoundEvent.createVariableRangeEvent(EnchMod.path("blast_protection_retaliates")));


    public static final DeferredHolder<SoundEvent, SoundEvent> GROWTH = register(SoundEvent.createVariableRangeEvent(EnchMod.path("growth")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SHOCKWAVE = register(SoundEvent.createVariableRangeEvent(EnchMod.path("shockwave")));
    public static final DeferredHolder<SoundEvent, SoundEvent> WHIRLWIND = register(SoundEvent.createVariableRangeEvent(EnchMod.path("whirlwind")));
    public static final DeferredHolder<SoundEvent, SoundEvent> HEAD_STOMP = register(SoundEvent.createVariableRangeEvent(EnchMod.path("head_stomp")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SHIELD_BASH = register(SoundEvent.createVariableRangeEvent(EnchMod.path("shield_bash")));
    public static final DeferredHolder<SoundEvent, SoundEvent> METEOR_SLAM = register(SoundEvent.createVariableRangeEvent(EnchMod.path("meteor_slam")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SKULL_BREAKER = register(SoundEvent.createVariableRangeEvent(EnchMod.path("skull_breaker")));
    public static final DeferredHolder<SoundEvent, SoundEvent> RICOCHET_BOUNCE = register(SoundEvent.createVariableRangeEvent(EnchMod.path("arrow_bounces")));
    public static final DeferredHolder<SoundEvent, SoundEvent> STEALTH_CLOAKING = register(SoundEvent.createVariableRangeEvent(EnchMod.path("stealth_activates")));
    public static final DeferredHolder<SoundEvent, SoundEvent> BOMB_ARROW_DETONATION = register(SoundEvent.createVariableRangeEvent(EnchMod.path("bomb_arrow_detonation")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUL_RUPTURE = register(SoundEvent.createVariableRangeEvent(EnchMod.path("soul_rupture")));

    public static final DeferredHolder<SoundEvent, SoundEvent> PETRIFYING_GAZE_CAST = register(SoundEvent.createVariableRangeEvent(EnchMod.path("petrifying_gaze_cast")));
    public static final DeferredHolder<SoundEvent, SoundEvent> PETRIFYING_GAZE_LOOP = register(SoundEvent.createVariableRangeEvent(EnchMod.path("petrifying_gaze_loop")));
    public static final DeferredHolder<SoundEvent, SoundEvent> PETRIFYING_GAZE_LOOP_STEREO = register(SoundEvent.createVariableRangeEvent(EnchMod.path("petrifying_gaze_loop_stereo")));

    public static final DeferredHolder<SoundEvent, SoundEvent> TRIGGER_TWIN_CATCH = register(SoundEvent.createVariableRangeEvent(EnchMod.path("lucky_twin_catch")));
    public static final DeferredHolder<SoundEvent, SoundEvent> TRIGGER_PULL_HOOK = register(SoundEvent.createVariableRangeEvent(EnchMod.path("pull_hook_pulls")));

    public static final DeferredHolder<SoundEvent, SoundEvent> PULL_HOP_DASH = register(SoundEvent.createVariableRangeEvent(EnchMod.path("pull_hop_dash")));
    //public static final DeferredHolder<SoundEvent, SoundEvent> PULL_HOP_CHARGE = register(SoundEvent.createVariableRangeEvent(EnchMod.path("pull_hop_charge")));

    public static final DeferredHolder<SoundEvent, SoundEvent> SOUL_EATER_ABSORB = register(SoundEvent.createVariableRangeEvent(EnchMod.path("soul_exhumed")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUL_EATER_RELEASE = register(SoundEvent.createVariableRangeEvent(EnchMod.path("soul_released")));

    public static final DeferredHolder<SoundEvent, SoundEvent> MARATHON_LIGHT_PUNT = register(SoundEvent.createVariableRangeEvent(EnchMod.path("light_marathon_punt")));
    public static final DeferredHolder<SoundEvent, SoundEvent> MARATHON_LIGHT_IMPACT = register(SoundEvent.createVariableRangeEvent(EnchMod.path("light_marathon_impact")));
    public static final DeferredHolder<SoundEvent, SoundEvent> MARATHON_HEAVY_PUNT = register(SoundEvent.createVariableRangeEvent(EnchMod.path("heavy_marathon_punt")));
    public static final DeferredHolder<SoundEvent, SoundEvent> MARATHON_HEAVY_IMPACT = register(SoundEvent.createVariableRangeEvent(EnchMod.path("heavy_marathon_impact")));

    public static final DeferredHolder<SoundEvent, SoundEvent> COUNTER_BLOCK = register(SoundEvent.createVariableRangeEvent(EnchMod.path("counter_attack_primed")));
    public static final DeferredHolder<SoundEvent, SoundEvent> COUNTER_ATTACK = register(SoundEvent.createVariableRangeEvent(EnchMod.path("counter_attack_unleashed")));

    public static final DeferredHolder<SoundEvent, SoundEvent> DRAGONS_DREAM_SCAN = register(SoundEvent.createVariableRangeEvent(EnchMod.path("vector_reading_envelops")));
    public static final DeferredHolder<SoundEvent, SoundEvent> DRAGONS_DREAM_DAMAGE = register(SoundEvent.createVariableRangeEvent(EnchMod.path("vector_reading_resonates")));
    public static final DeferredHolder<SoundEvent, SoundEvent> DRAGONS_DREAM_INDICATE = register(SoundEvent.createVariableRangeEvent(EnchMod.path("vector_reading_indicates_direction")));

    public static final DeferredHolder<SoundEvent, SoundEvent> POWER_SPIKE_BOUNCE_LIGHT = register(SoundEvent.createVariableRangeEvent(EnchMod.path("power_spike_bounce_light")));
    public static final DeferredHolder<SoundEvent, SoundEvent> POWER_SPIKE_BOUNCE_MEDIUM = register(SoundEvent.createVariableRangeEvent(EnchMod.path("power_spike_bounce_medium")));
    public static final DeferredHolder<SoundEvent, SoundEvent> POWER_SPIKE_BOUNCE_HEAVY = register(SoundEvent.createVariableRangeEvent(EnchMod.path("power_spike_bounce_heavy")));
    public static final DeferredHolder<SoundEvent, SoundEvent> POWER_SPIKE_PICKUP = register(SoundEvent.createVariableRangeEvent(EnchMod.path("power_spike_pickup")));

    public static final DeferredHolder<SoundEvent, SoundEvent> WIND_UP_CHARGE = register(SoundEvent.createVariableRangeEvent(EnchMod.path("tool_winds_up")));
    public static final DeferredHolder<SoundEvent, SoundEvent> WIND_UP_DISCHARGE = register(SoundEvent.createVariableRangeEvent(EnchMod.path("tool_discharges")));

    public static final DeferredHolder<SoundEvent, SoundEvent> SOFT_AND_WET_POP = register(SoundEvent.createVariableRangeEvent(EnchMod.path("bubble_pops")));
    public static final DeferredHolder<SoundEvent, SoundEvent> SOFT_AND_WET_EXPLODE = register(SoundEvent.createVariableRangeEvent(EnchMod.path("bubble_explodes")));

    public static final DeferredHolder<SoundEvent, SoundEvent> ACID_RAIN_DRIP = register(SoundEvent.createVariableRangeEvent(EnchMod.path("acid_drips")));
    public static final DeferredHolder<SoundEvent, SoundEvent> ACID_RAIN_SIZZLE = register(SoundEvent.createVariableRangeEvent(EnchMod.path("acid_sizzles")));

    public static DeferredHolder<SoundEvent, SoundEvent> register(SoundEvent soundEvent) {
        return SOUNDS.register(soundEvent.getLocation().getPath(), () -> soundEvent);
    }

    public static ResourceKey<JukeboxSong> register(String name){
        return ResourceKey.create(Registries.JUKEBOX_SONG, EnchMod.path(name));
    }
}