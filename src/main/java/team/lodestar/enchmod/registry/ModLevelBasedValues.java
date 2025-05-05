package team.lodestar.enchmod.registry;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import team.lodestar.enchmod.EnchMod;

public class ModLevelBasedValues {

    public static final DeferredRegister<MapCodec<? extends LevelBasedValue>> LEVEL_BASED_VALUES = DeferredRegister.create(BuiltInRegistries.ENCHANTMENT_LEVEL_BASED_VALUE_TYPE, EnchMod.MOD_ID);

    public static DeferredHolder<MapCodec<? extends LevelBasedValue>, MapCodec<Exponentiation>> EXPONENTIATION = LEVEL_BASED_VALUES.register("exponentiation", () -> Exponentiation.CODEC);

    public static record Exponentiation(LevelBasedValue base, LevelBasedValue exponent) implements LevelBasedValue {
        public static final MapCodec<Exponentiation> CODEC = RecordCodecBuilder.mapCodec((p_344815_) -> p_344815_.group(LevelBasedValue.CODEC.fieldOf("base").forGetter(Exponentiation::base), LevelBasedValue.CODEC.fieldOf("exponent").forGetter(Exponentiation::exponent)).apply(p_344815_, Exponentiation::new));

        public Exponentiation(LevelBasedValue base, LevelBasedValue exponent) {
            this.base = base;
            this.exponent = exponent;
        }

        public float calculate(int level) {
            return (float) Math.pow(this.base.calculate(level), this.exponent.calculate(level));
        }

        public MapCodec<Exponentiation> codec() {
            return CODEC;
        }

        public LevelBasedValue base() {
            return this.base;
        }

        public LevelBasedValue exponent() {
            return this.exponent;
        }
    }
}
