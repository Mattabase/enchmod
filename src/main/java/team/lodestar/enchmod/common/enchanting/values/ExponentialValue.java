package team.lodestar.enchmod.common.enchanting.values;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;
import net.minecraft.world.item.enchantment.*;

public record ExponentialValue(LevelBasedValue base, LevelBasedValue exponent) implements LevelBasedValue {
    public static final MapCodec<ExponentialValue> CODEC = RecordCodecBuilder.mapCodec((obj) -> obj.group(
            LevelBasedValue.CODEC.fieldOf("base").forGetter(ExponentialValue::base),
            LevelBasedValue.CODEC.fieldOf("exponent").forGetter(ExponentialValue::exponent)
    ).apply(obj, ExponentialValue::new));

    @Override
    public float calculate(int level) {
        return (float) Math.pow(this.base.calculate(level), this.exponent.calculate(level));
    }

    @Override
    public MapCodec<ExponentialValue> codec() {
        return CODEC;
    }

}