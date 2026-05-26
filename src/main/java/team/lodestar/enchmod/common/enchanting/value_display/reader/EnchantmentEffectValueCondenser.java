package team.lodestar.enchmod.common.enchanting.value_display.reader;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import team.lodestar.enchmod.common.enchanting.value_display.EnchantmentDefinitionReader;
import team.lodestar.enchmod.common.enchanting.value_display.math.ComparisonType;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public record EnchantmentEffectValueCondenser(String newId, List<Integer> indices, ComparisonType type) {

    public static final Codec<EnchantmentEffectValueCondenser> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("updated_name").forGetter(EnchantmentEffectValueCondenser::newId),
            Codec.INT.listOf(2, 2).fieldOf("indices").forGetter(EnchantmentEffectValueCondenser::indices),
            ComparisonType.CODEC.optionalFieldOf("condition", ComparisonType.EQUAL).forGetter(EnchantmentEffectValueCondenser::type)
    ).apply(instance, EnchantmentEffectValueCondenser::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, EnchantmentEffectValueCondenser> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8, EnchantmentEffectValueCondenser::newId,
                    ByteBufCodecs.collection(ArrayList::new, ByteBufCodecs.VAR_INT), EnchantmentEffectValueCondenser::indices,
                    ComparisonType.STREAM_CODEC, EnchantmentEffectValueCondenser::type,
                    EnchantmentEffectValueCondenser::new
            );

    public static final StreamCodec<RegistryFriendlyByteBuf, List<EnchantmentEffectValueCondenser>> LIST_STREAM_CODEC = STREAM_CODEC.apply(ByteBufCodecs.list());

    public Optional<EnchantmentDefinitionReader.Data> reduce(List<EnchantmentDefinitionReader.Data> values) {
        int first = indices.getFirst();
        int second = indices.getLast();
        var firstValue = values.get(first);
        var secondValue = values.get(second);
        if (type.apply(firstValue.value(), secondValue.value()) && type.apply(firstValue.baseValue(), secondValue.baseValue())) {
            return Optional.of(new EnchantmentDefinitionReader.Data(firstValue.enchantment(), newId, firstValue.baseValue(), firstValue.value()));
        }
        return Optional.empty();
    }
}
