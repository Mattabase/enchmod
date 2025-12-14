package team.lodestar.enchmod.common.enchanting.modifier.reader;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryOps;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import team.lodestar.enchmod.common.data.attachment.BubbleItemData;
import team.lodestar.enchmod.common.enchanting.modifier.*;
import team.lodestar.enchmod.common.enchanting.modifier.data.*;
import team.lodestar.lodestone.network.ExtraStreamCodecs;

import java.util.List;
import java.util.Optional;

import static net.minecraft.core.registries.BuiltInRegistries.*;

public record EnchantmentValueEffectReader(Optional<String> name, Optional<TagKey<Item>> filter,
                                           Optional<Holder<Attribute>> baseAttribute,
                                           Optional<DataComponentType<?>> baseComponent,
                                           Optional<ValuePostProcessor> postProcessor,
                                           boolean effectivelyAnAttribute, float baseValue) {

    public static final Codec<EnchantmentValueEffectReader> CODEC =
            RecordCodecBuilder.create(inst -> inst.group(
                    Codec.STRING.optionalFieldOf("name").forGetter(EnchantmentValueEffectReader::name),
                    TagKey.codec(Registries.ITEM).optionalFieldOf("filter").forGetter(EnchantmentValueEffectReader::filter),
                    Attribute.CODEC.optionalFieldOf("base_attribute").forGetter(EnchantmentValueEffectReader::baseAttribute),
                    EnchantmentEffectComponents.COMPONENT_CODEC.optionalFieldOf("base_component").forGetter(EnchantmentValueEffectReader::baseComponent),
                    ValuePostProcessor.CODEC.optionalFieldOf("post_processor").forGetter(EnchantmentValueEffectReader::postProcessor),
                    Codec.BOOL.optionalFieldOf("effectively_an_attribute", false).forGetter(EnchantmentValueEffectReader::effectivelyAnAttribute),
                    Codec.FLOAT.optionalFieldOf("base_value", 0.0F).forGetter(EnchantmentValueEffectReader::baseValue)
            ).apply(inst, EnchantmentValueEffectReader::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, EnchantmentValueEffectReader> STREAM_CODEC =
            NeoForgeStreamCodecs.composite(
                    ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs::optional), EnchantmentValueEffectReader::name,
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


    //TODO: This can just be a codec
    public static EnchantmentValueEffectReader create(RegistryOps<JsonElement> context, JsonObject json) {
        var name = Codec.STRING.parse(context, json.get("name")).result();
        var filter = TagKey.codec(Registries.ITEM).parse(context, json.get("filter")).result();
        var baseAttribute = Attribute.CODEC.parse(context, json.get("base_attribute")).result();
        var baseComponent = EnchantmentEffectComponents.COMPONENT_CODEC.parse(context, json.get("base_component")).result();
        var postProcessor = ValuePostProcessor.CODEC.parse(context, json.get("post_processor")).result();
        var effectivelyAnAttribute = baseAttribute.isPresent() && json.has("effectively_an_attribute") && json.get("effectively_an_attribute").getAsBoolean();
        var baseValue = json.has("base_value") ? json.get("base_value").getAsFloat() : 0;
        return new EnchantmentValueEffectReader(name, filter, baseAttribute, baseComponent, postProcessor, effectivelyAnAttribute, baseValue);
    }

    public float applyPostProcessor(EnchantmentModifierDataStack.Args dataStack, float value) {
        if (postProcessor().isPresent()) {
            var postProcessor = postProcessor().get();
            return postProcessor.type.apply(value, dataStack.getBaseValueOrDefault(postProcessor.attribute));
        }
        return value;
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
