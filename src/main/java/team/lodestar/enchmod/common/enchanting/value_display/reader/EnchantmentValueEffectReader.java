package team.lodestar.enchmod.common.enchanting.value_display.reader;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import team.lodestar.enchmod.client.tooltip.enchantment.EnchantmentTooltipHelper;
import team.lodestar.enchmod.common.enchanting.value_display.data.*;
import team.lodestar.enchmod.common.enchanting.value_display.math.OperationType;
import team.lodestar.lodestone.network.ExtraStreamCodecs;

import java.util.List;
import java.util.Optional;

public record EnchantmentValueEffectReader(Optional<String> variant, Optional<TagKey<Item>> filter,
                                           Optional<Holder<Attribute>> baseAttribute,
                                           Optional<DataComponentType<?>> baseComponent,
                                           Optional<ValuePostProcessor> postProcessor,
                                           boolean effectivelyAnAttribute, float baseValue) {

    public static final EnchantmentValueEffectReader DEFAULT = new EnchantmentValueEffectReader(
            Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), false, 0
    );

    public static final Codec<EnchantmentValueEffectReader> CODEC =
            RecordCodecBuilder.create(inst -> inst.group(
                    Codec.STRING.optionalFieldOf("variant").forGetter(EnchantmentValueEffectReader::variant),
                    TagKey.codec(Registries.ITEM).optionalFieldOf("filter").forGetter(EnchantmentValueEffectReader::filter),
                    Attribute.CODEC.optionalFieldOf("base_attribute").forGetter(EnchantmentValueEffectReader::baseAttribute),
                    EnchantmentEffectComponents.COMPONENT_CODEC.optionalFieldOf("base_component").forGetter(EnchantmentValueEffectReader::baseComponent),
                    ValuePostProcessor.CODEC.optionalFieldOf("post_processor").forGetter(EnchantmentValueEffectReader::postProcessor),
                    Codec.BOOL.optionalFieldOf("effectively_an_attribute", false).forGetter(EnchantmentValueEffectReader::effectivelyAnAttribute),
                    Codec.FLOAT.optionalFieldOf("base_value", 0.0F).forGetter(EnchantmentValueEffectReader::baseValue)
            ).apply(inst, EnchantmentValueEffectReader::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, EnchantmentValueEffectReader> STREAM_CODEC =
            NeoForgeStreamCodecs.composite(
                    ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs::optional), EnchantmentValueEffectReader::variant,
                    ExtraStreamCodecs.tagStreamCodec(Registries.ITEM).apply(ByteBufCodecs::optional), EnchantmentValueEffectReader::filter,
                    Attribute.STREAM_CODEC.apply(ByteBufCodecs::optional), EnchantmentValueEffectReader::baseAttribute,
                    ByteBufCodecs.registry(Registries.ENCHANTMENT_EFFECT_COMPONENT_TYPE).apply(ByteBufCodecs::optional), EnchantmentValueEffectReader::baseComponent,
                    ValuePostProcessor.STREAM_CODEC.apply(ByteBufCodecs::optional), EnchantmentValueEffectReader::postProcessor,
                    ByteBufCodecs.BOOL, EnchantmentValueEffectReader::effectivelyAnAttribute,
                    ByteBufCodecs.FLOAT, EnchantmentValueEffectReader::baseValue,
                    EnchantmentValueEffectReader::new
            );

    public static final StreamCodec<RegistryFriendlyByteBuf, List<EnchantmentValueEffectReader>> LIST_STREAM_CODEC =
            STREAM_CODEC.apply(ByteBufCodecs.list());

    public float applyPostProcessor(EnchantmentModifierDataStack.Args dataStack, float value) {
        if (postProcessor().isPresent()) {
            var postProcessor = postProcessor().get();
            return postProcessor.type.apply(value, dataStack.getBaseValueOrDefault(postProcessor.attribute));
        }
        return value;
    }

    public String getLangKey(DataComponentType<?> component) {
        String valueDisplayLangKey = EnchantmentTooltipHelper.createValueDisplayLangKey(component);
        if (variant.isPresent()) {
            valueDisplayLangKey += "_" + variant.get();
        }
        return valueDisplayLangKey;
    }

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

    }
}
