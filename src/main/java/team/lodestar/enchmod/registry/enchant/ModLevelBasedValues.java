package team.lodestar.enchmod.registry.enchant;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.enchanting.values.*;

public class ModLevelBasedValues {

    public static final DeferredRegister<MapCodec<? extends LevelBasedValue>> LEVEL_BASED_VALUES = DeferredRegister.create(BuiltInRegistries.ENCHANTMENT_LEVEL_BASED_VALUE_TYPE, EnchMod.MOD_ID);

    public static DeferredHolder<MapCodec<? extends LevelBasedValue>, MapCodec<ExponentialValue>> EXPONENTIAL = LEVEL_BASED_VALUES.register("exponential", () -> ExponentialValue.CODEC);


}
