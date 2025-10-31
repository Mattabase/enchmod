package team.lodestar.enchmod.common.enchanting.modifier.reader;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import team.lodestar.enchmod.common.enchanting.modifier.*;
import team.lodestar.enchmod.common.enchanting.modifier.data.*;

import java.util.Optional;

public record EnchantmentValueEffectReader(Optional<String> name, Optional<TagKey<Item>> filter,
                                           Optional<Holder<Attribute>> baseAttribute,
                                           Optional<DataComponentType<?>> baseComponent,
                                           Optional<ValuePostProcessor> postProcessor,
                                           boolean effectivelyAnAttribute, float baseValue) {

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

    }
}
