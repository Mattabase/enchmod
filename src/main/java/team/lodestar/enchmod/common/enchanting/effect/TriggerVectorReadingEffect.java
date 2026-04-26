package team.lodestar.enchmod.common.enchanting.effect;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.core.handlers.VectorReadingHandler;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentEffects;

import team.lodestar.lodestone.helpers.SoundHelper;
import team.lodestar.lodestone.modules.core.easing.*;
import team.lodestar.lodestone.modules.toolkit.enchanting.*;

import static team.lodestar.lodestone.modules.toolkit.enchanting.LodestoneEnchantmentEffectCommonsHelper.disableShield;
import static team.lodestar.lodestone.modules.toolkit.enchanting.LodestoneEnchantmentEntityEffectHelper.hasEnchantmentEffect;

public record TriggerVectorReadingEffect(LevelBasedValue damage, LevelBasedValue range, LevelBasedValue duration, LevelBasedValue cooldown) implements EnchantmentEntityEffect {

    public static final MapCodec<TriggerVectorReadingEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("damage").forGetter(TriggerVectorReadingEffect::damage),
            LevelBasedValue.CODEC.fieldOf("range").forGetter(TriggerVectorReadingEffect::range),
            LevelBasedValue.CODEC.fieldOf("duration").forGetter(TriggerVectorReadingEffect::duration),
            LevelBasedValue.CODEC.fieldOf("cooldown").forGetter(TriggerVectorReadingEffect::cooldown)
    ).apply(obj, TriggerVectorReadingEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        LivingEntity shieldUser = item.owner();
        if (shieldUser == null) {
            return;
        }
        var shield = item.itemStack();
        int cooldown = Mth.floor(cooldown().calculate(enchantmentLevel) * 20);
        if (disableShield(shieldUser, shield, cooldown)) {
            float damage = damage().calculate(enchantmentLevel);
            float range = range().calculate(enchantmentLevel);
            int duration = Mth.floor(duration().calculate(enchantmentLevel) * 20);

            if (hasEnchantmentEffect(shield, LodestoneEntityEnchantmentEffectFilter.byRegistry(ModEnchantmentEffects.TRIGGER_SHIELD_BASH))) {
                VectorReadingHandler.triggerDirectionalPulse(level, shieldUser, shield, damage, duration);
            }
            else {
                VectorReadingHandler.triggerRadialPulse(level, shieldUser, damage, range, duration);
            }
            float pitch = Easing.SINE_IN_OUT.asWeighedRandom(level.random, 0.9f, 1.1f);
            SoundHelper.playSound(shieldUser, ModSoundEvents.DRAGONS_DREAM_SCAN.get(), shieldUser.getSoundSource(), 1.0f, pitch);
        }
    }

    @Override
    public MapCodec<TriggerVectorReadingEffect> codec() {
        return CODEC;
    }
}

