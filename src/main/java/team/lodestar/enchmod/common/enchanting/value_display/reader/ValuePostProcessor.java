package team.lodestar.enchmod.common.enchanting.value_display.reader;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.ai.attributes.Attribute;
import team.lodestar.enchmod.common.enchanting.value_display.data.EnchantmentModifierDataStack;
import team.lodestar.enchmod.common.enchanting.value_display.math.OperationType;

import java.util.List;

public record ValuePostProcessor(Holder<Attribute> attribute, OperationType type) {

    public static final Codec<ValuePostProcessor> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Attribute.CODEC.fieldOf("attribute").forGetter(ValuePostProcessor::attribute),
            OperationType.CODEC.fieldOf("type").forGetter(ValuePostProcessor::type)
    ).apply(instance, ValuePostProcessor::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ValuePostProcessor> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.holderRegistry(Registries.ATTRIBUTE), ValuePostProcessor::attribute,
                    OperationType.STREAM_CODEC, ValuePostProcessor::type,
                    ValuePostProcessor::new
            );

    public static final StreamCodec<RegistryFriendlyByteBuf, List<ValuePostProcessor>> LIST_STREAM_CODEC = STREAM_CODEC.apply(ByteBufCodecs.list());

    public float apply(EnchantmentModifierDataStack.Args dataStack, float value) {
        return type().apply(value, dataStack.getBaseValueOrDefault(attribute()));
    }
}
