package team.lodestar.enchmod.common.enchanting.modifier.reader;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import team.lodestar.enchmod.common.enchanting.modifier.*;
import team.lodestar.enchmod.common.enchanting.modifier.data.*;

import java.util.List;
import java.util.Optional;

public record ArbitraryEnchantmentValueCondenser(String newId, List<Integer> indices, ComparisonType type) {

    public static final Codec<ArbitraryEnchantmentValueCondenser> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("new_id").forGetter(ArbitraryEnchantmentValueCondenser::newId),
            Codec.INT.listOf(2, 2).fieldOf("indices").forGetter(ArbitraryEnchantmentValueCondenser::indices),
            ComparisonType.CODEC.optionalFieldOf("condition", ComparisonType.EQUAL).forGetter(ArbitraryEnchantmentValueCondenser::type)
    ).apply(instance, ArbitraryEnchantmentValueCondenser::new));


    public Optional<DisplayedEnchantmentValue> reduce(List<DisplayedEnchantmentValue> values) {
        int first = indices.getFirst();
        int second = indices.getLast();
        var firstValue = values.get(first);
        var secondValue = values.get(second);
        if (type.apply(firstValue.value(), secondValue.value()) && type.apply(firstValue.baseValue(), secondValue.baseValue())) {
            return Optional.of(new DisplayedEnchantmentValue(firstValue.enchantment(), newId, firstValue.baseValue(), firstValue.value()));
        }
        return Optional.empty();
    }
}
