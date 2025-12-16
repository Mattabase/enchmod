package team.lodestar.enchmod.common.enchanting.effect.projectile.aspect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import team.lodestar.enchmod.common.data.attachment.projectile.data.aspect.FluxAspectData;
import team.lodestar.enchmod.common.data.attachment.projectile.data.aspect.FrostAspectData;

public record DefineFluxAspectEffect(LevelBasedValue effectDuration, LevelBasedValue effectDamage, LevelBasedValue damageChainRadius) {

    public static final Codec<DefineFluxAspectEffect> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            LevelBasedValue.CODEC.fieldOf("effectDuration").forGetter(c -> c.effectDuration),
            LevelBasedValue.CODEC.fieldOf("effectDamage").forGetter(c -> c.effectDamage),
            LevelBasedValue.CODEC.fieldOf("damageChainRadius").forGetter(c -> c.damageChainRadius)
    ).apply(obj, DefineFluxAspectEffect::new));

    public FluxAspectData create(int enchantmentLevel) {
        return new FluxAspectData(
                effectDuration.calculate(enchantmentLevel),
                effectDamage.calculate(enchantmentLevel),
                damageChainRadius.calculate(enchantmentLevel)
        );
    }
}