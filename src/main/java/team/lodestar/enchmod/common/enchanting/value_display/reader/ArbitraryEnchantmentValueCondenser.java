package team.lodestar.enchmod.common.enchanting.value_display.reader;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import team.lodestar.enchmod.common.enchanting.value_display.data.*;
import team.lodestar.enchmod.common.enchanting.value_display.math.ComparisonType;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public record ArbitraryEnchantmentValueCondenser(String newId, List<Integer> indices, ComparisonType type) {

    public static final Codec<ArbitraryEnchantmentValueCondenser> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("updated_name").forGetter(ArbitraryEnchantmentValueCondenser::newId),
            Codec.INT.listOf(2, 2).fieldOf("indices").forGetter(ArbitraryEnchantmentValueCondenser::indices),
            ComparisonType.CODEC.optionalFieldOf("condition", ComparisonType.EQUAL).forGetter(ArbitraryEnchantmentValueCondenser::type)
    ).apply(instance, ArbitraryEnchantmentValueCondenser::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ArbitraryEnchantmentValueCondenser> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8, ArbitraryEnchantmentValueCondenser::newId,
                    ByteBufCodecs.collection(ArrayList::new, ByteBufCodecs.VAR_INT), ArbitraryEnchantmentValueCondenser::indices,
                    ComparisonType.STREAM_CODEC, ArbitraryEnchantmentValueCondenser::type,
                    ArbitraryEnchantmentValueCondenser::new
            );

    public static final StreamCodec<RegistryFriendlyByteBuf, List<ArbitraryEnchantmentValueCondenser>> LIST_STREAM_CODEC = STREAM_CODEC.apply(ByteBufCodecs.list());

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
