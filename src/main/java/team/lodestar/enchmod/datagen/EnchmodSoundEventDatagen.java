package team.lodestar.enchmod.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.SoundDefinition;
import net.neoforged.neoforge.common.data.SoundDefinitionsProvider;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.registry.ModSoundEvents;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class EnchmodSoundEventDatagen extends SoundDefinitionsProvider {

    public EnchmodSoundEventDatagen(PackOutput packOutput, ExistingFileHelper existingFileHelper) {
        super(packOutput, EnchMod.MODID, existingFileHelper);
    }

    @Override
    public void registerSounds() {
        this.add(ModSoundEvents.ENCHANTMENT_TABLE_OPEN, s -> definition(s).with(sounds("ui/open", 4)));
        this.add(ModSoundEvents.ENCHANTMENT_TABLE_REROLL, s -> definition(s).with(sounds("ui/reroll", 3)));
        this.add(ModSoundEvents.ENCHANTMENT_TABLE_UPGRADE, s -> definition(s).with(sound("ui/upgrade")));
        this.add(ModSoundEvents.ENCHANTMENT_TABLE_CLOSE, s -> definition(s).with(sounds("ui/close", 2)));
        this.add(ModSoundEvents.ENCHANTMENT_TABLE_FILL, s -> definition(s).with(sound("ui/fill")));
        this.add(ModSoundEvents.NO, s -> definition(s).with(sounds("minecraft:mob/villager/no", 3)));

        this.add(ModSoundEvents.BLAST_PROTECTION_RETALIATION, s -> definition(s).with(sounds("enchant/explode", 4, se -> se.pitch(1.2f))));

        this.add(ModSoundEvents.GROWTH, s -> definition(s).with(sound("enchant/growth/growth")));
        this.add(ModSoundEvents.SHOCKWAVE, s -> definition(s).with(sounds("minecraft:entity/player/attack/sweep", 7, se -> se.pitch(1.75f))));
        this.add(ModSoundEvents.WHIRLWIND, s -> definition(s).with(sounds("enchant/whirlwind/whirlwind", 1)));
        this.add(ModSoundEvents.HEAD_STOMP, s -> definition(s).with(sounds("enchant/head_stomper/stomp", 3)));
        this.add(ModSoundEvents.SHIELD_BASH, s -> definition(s).with(sounds("enchant/shield_bash/bash", 4)));
        this.add(ModSoundEvents.METEOR_SLAM, s -> definition(s).with(sounds("minecraft:random/explode", 4, se -> se.pitch(0.75f))));
        this.add(ModSoundEvents.SKULL_BREAKER, s -> definition(s).with(sounds("enchant/skull_breaker/stun", 6)));
        this.add(ModSoundEvents.RICOCHET_BOUNCE, s -> definition(s).with(sounds("enchant/ricochet/bounce", 1)));
        this.add(ModSoundEvents.STEALTH_CLOAKING, s -> definition(s).with(sounds("minecraft:mob/phantom/flap", 6, se -> se.pitch(0.6f))));
        this.add(ModSoundEvents.SOUL_EATER_CONSUME, s -> definition(s).with(sounds("minecraft:mob/goat/eat", 3, se -> se.pitch(0.6f))));
        this.add(ModSoundEvents.BOMB_ARROW_DETONATION, s -> definition(s).with(sounds("enchant/explode", 4, se -> se.pitch(1.4f))));
        this.add(ModSoundEvents.SOUL_RUPTURE, s -> definition(s).with(sounds("enchant/explode", 4, se -> se.pitch(1.0f))));

        this.add(ModSoundEvents.MARATHON_LIGHT_PUNT, s -> definition(s).with(sounds("enchant/marathon/punt_light", 3)));
        this.add(ModSoundEvents.MARATHON_LIGHT_IMPACT, s -> definition(s).with(sounds("enchant/marathon/impact_light", 3)));
        this.add(ModSoundEvents.MARATHON_HEAVY_PUNT, s -> definition(s).with(sounds("enchant/marathon/punt_heavy", 3)));
        this.add(ModSoundEvents.MARATHON_HEAVY_IMPACT, s -> definition(s).with(sounds("enchant/marathon/impact_heavy", 3)));

        this.add(ModSoundEvents.COUNTER_BLOCK, s -> definition(s).with(sounds("enchant/counter_attack/counter", 3)));
        this.add(ModSoundEvents.COUNTER_ATTACK, s -> definition(s).with(sounds("enchant/counter_attack/attack", 5)));

        this.add(ModSoundEvents.DRAGONS_DREAM_SCAN, s -> definition(s).with(sounds("enchant/vector_reading/scan", 3)));
        this.add(ModSoundEvents.DRAGONS_DREAM_DAMAGE, s -> definition(s).with(sounds("enchant/vector_reading/hit", 6)));
        this.add(ModSoundEvents.DRAGONS_DREAM_INDICATE, s -> definition(s).with(sounds("enchant/vector_reading/indicate", 2)));

        this.add(ModSoundEvents.POWER_SPIKE_BOUNCE_EXTRA_LIGHT, s -> definition(s).with(sound("entity/power_spike/bounce_extra_light")));
        this.add(ModSoundEvents.POWER_SPIKE_BOUNCE_LIGHT, s -> definition(s).with(sound("entity/power_spike/bounce_light")));
        this.add(ModSoundEvents.POWER_SPIKE_BOUNCE_MEDIUM, s -> definition(s).with(sound("entity/power_spike/bounce_medium")));
        this.add(ModSoundEvents.POWER_SPIKE_BOUNCE_HEAVY, s -> definition(s).with(sound("entity/power_spike/bounce_heavy")));

        this.add(ModSoundEvents.WIND_UP_READY, s -> definition(s).with(sounds("enchant/wind_up/charge", 3)));
//        this.add(ModSoundEvents.WIND_UP_ACTIVATES, s -> definition(s).with(sounds("enchant/wind_up/discharge", 3)));

        this.add(ModSoundEvents.SOFT_AND_WET_POP, s -> definition(s).with(sounds("enchant/bubble_arrows/pop", 3)));
//        this.add(ModSoundEvents.SOFT_AND_WET_EXPLODE, s -> definition(s).with(sounds("enchant/bubble_arrows/explode", 3)));

        this.add(ModSoundEvents.ACID_RAIN_DRIP, s -> definition(s).with(sounds("enchant/acid_rain/drip", 4)));
//        this.add(ModSoundEvents.ACID_RAIN_SIZZLE, s -> definition(s).with(sounds("enchant/acid_rain/sizzle", 4)));
    }

    protected SoundDefinition definition(SoundEvent soundEvent) {
        return SoundDefinition.definition().subtitle(enchmodSubtitle(soundEvent));
    }

    public void add(final Supplier<SoundEvent> soundEvent, final Function<SoundEvent, SoundDefinition> definition) {
        add(soundEvent, definition.apply(soundEvent.get()));
    }

    public static SoundDefinition.Sound sound(String name) {
        return sound(name.contains(":") ? ResourceLocation.parse(name) : EnchMod.path(name));
    }

    public SoundDefinition.Sound[] sounds(String name, int variants) {
        SoundDefinition.Sound[] sounds = new SoundDefinition.Sound[variants];
        for (int i = 0; i < variants; i++) {
            var resourceLocation = name.contains(":") ? ResourceLocation.parse(name + (i + 1)) : EnchMod.path(name + (i + 1));
            sounds[i] = sound(resourceLocation);
        }
        return sounds;
    }

    public SoundDefinition.Sound[] sounds(String name, int variants, Consumer<SoundDefinition.Sound> modifier) {
        var sounds = sounds(name, variants);
        for (SoundDefinition.Sound sound : sounds) {
            modifier.accept(sound);
        }
        return sounds;
    }

    public String enchmodSubtitle(SoundEvent soundEvent) {
        return enchmodSubtitle(soundEvent.getLocation());
    }

    public String enchmodSubtitle(ResourceLocation id) {
        return EnchMod.MODID + ".subtitle." + id.getPath();
    }
}
