package team.lodestar.enchmod.common.enchanting.effect.projectile.aspect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import team.lodestar.enchmod.common.data.attachment.projectile.data.aspect.FireAspectData;
import team.lodestar.enchmod.common.data.attachment.projectile.data.aspect.FrostAspectData;

public record DefineFrostAspectEffect(LevelBasedValue effectDuration, LevelBasedValue statueDamage, LevelBasedValue statueDuration) {

    public static final Codec<DefineFrostAspectEffect> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            LevelBasedValue.CODEC.fieldOf("effectDuration").forGetter(c -> c.effectDuration),
            LevelBasedValue.CODEC.fieldOf("statueDamage").forGetter(c -> c.statueDamage),
            LevelBasedValue.CODEC.fieldOf("statueDuration").forGetter(c -> c.statueDuration)
    ).apply(obj, DefineFrostAspectEffect::new));

    public FrostAspectData create(int enchantmentLevel) {
        return new FrostAspectData(
                effectDuration.calculate(enchantmentLevel),
                statueDamage.calculate(enchantmentLevel),
                statueDuration.calculate(enchantmentLevel)
        );
    }
}