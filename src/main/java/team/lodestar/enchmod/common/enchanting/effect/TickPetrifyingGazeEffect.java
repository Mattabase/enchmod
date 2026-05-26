package team.lodestar.enchmod.common.enchanting.effect;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.common.data.attachment.MarathonData;
import team.lodestar.enchmod.common.data.attachment.StunEffectData;
import team.lodestar.enchmod.common.effect.stun.StunnedEffect;
import team.lodestar.enchmod.common.network.effects.marathon.MarathonPuntParticleEffect;
import team.lodestar.enchmod.core.handlers.KnockbackHandler;
import team.lodestar.enchmod.core.handlers.PetrifyingGazeHandler;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.enchmod.registry.ModDamageTypeKeys;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.lodestone.helpers.DamageTypeHelper;
import team.lodestar.lodestone.helpers.SoundHelper;
import team.lodestar.lodestone.modules.core.easing.Easing;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;

public record TickPetrifyingGazeEffect(LevelBasedValue effectPotency, LevelBasedValue effectRange) implements EnchantmentEntityEffect {

    public static final MapCodec<TickPetrifyingGazeEffect> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("effectPotency").forGetter(TickPetrifyingGazeEffect::effectPotency),
            LevelBasedValue.CODEC.fieldOf("effectRange").forGetter(TickPetrifyingGazeEffect::effectRange)
    ).apply(obj, TickPetrifyingGazeEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        LivingEntity theLooker = item.owner();
        if (theLooker == null) {
            return;
        }
        float effectPotency = effectPotency().calculate(enchantmentLevel);
        float effectRange = effectRange().calculate(enchantmentLevel);
        PetrifyingGazeHandler.handleGaze(level, theLooker, effectPotency, effectRange);
    }
    @Override
    public MapCodec<? extends EnchantmentEntityEffect> codec() {
        return CODEC;
    }
}