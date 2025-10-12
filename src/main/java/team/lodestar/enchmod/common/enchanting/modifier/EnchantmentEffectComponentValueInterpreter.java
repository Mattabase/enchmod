package team.lodestar.enchmod.common.enchanting.modifier;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.floats.FloatBinaryOperator;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public record EnchantmentEffectComponentValueInterpreter(MapCodec<? extends EnchantmentEntityEffect> effectType, List<LevelBasedValueInterpreter> valueMap) {

    public static final Codec<MapCodec<? extends EnchantmentEntityEffect>> EFFECT_CODEC = BuiltInRegistries.ENCHANTMENT_ENTITY_EFFECT_TYPE.byNameCodec();

    public static final Codec<EnchantmentEffectComponentValueInterpreter> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            EFFECT_CODEC.fieldOf("effect_type").forGetter(EnchantmentEffectComponentValueInterpreter::effectType),
            LevelBasedValueInterpreter.CODEC.listOf().fieldOf("value_map").forGetter(EnchantmentEffectComponentValueInterpreter::valueMap)
    ).apply(instance, EnchantmentEffectComponentValueInterpreter::new));

    public enum OperationType implements StringRepresentable {
        ADD("add", (a, b) -> a + b),
        SUBTRACT("subtract", (a, b) -> a - b),
        MULTIPLY("multiply", (a, b) -> a * b),
        DIVIDE("divide", (a, b) -> a / b);

        private final String name;
        private final FloatBinaryOperator operation;

        OperationType(String name, FloatBinaryOperator operation) {
            this.name = name;
            this.operation = operation;
        }

        public float apply(float a, float b) {
            return operation.apply(a, b);
        }

        public static final StringRepresentable.EnumCodec<OperationType> CODEC = StringRepresentable.fromEnum(OperationType::values);


        @Override
        public String getSerializedName() {
            return name;
        }
    }

    public Optional<ArbitraryEnchantmentValues> getModifiers(Player player, ItemStack stack, Holder<Enchantment> enchantment, List<LevelBasedValue> values, int enchantmentLevel) {
        if (values.size() != valueMap.size()) {
            return Optional.empty();
        }
        ArrayList<ArbitraryEnchantmentValues.ArbitraryEnchantmentValue> result = new ArrayList<>();
        for (int i = 0; i < valueMap.size(); i++) {
            var value = values.get(i);
            var interpreter = valueMap.get(i);
            result.add(interpreter.process(player, stack, enchantment, value, enchantmentLevel));
        }
        return Optional.of(new ArbitraryEnchantmentValues(result));
    }
}