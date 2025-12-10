package team.lodestar.enchmod.common.enchanting.modifier;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import team.lodestar.enchmod.common.enchanting.category.EnchantmentCategory;
import team.lodestar.enchmod.common.enchanting.modifier.reader.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static net.minecraft.core.registries.Registries.*;

public class DisplayTypes {

    public record DisplayedAttribute(Holder<Attribute> attribute, Optional<Holder<Attribute>> baseAttribute) {

        public static final Codec<DisplayedAttribute> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Attribute.CODEC.fieldOf("attribute").forGetter(DisplayedAttribute::attribute),
                Attribute.CODEC.optionalFieldOf("base_attribute").forGetter(DisplayedAttribute::baseAttribute)
        ).apply(inst, DisplayedAttribute::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, DisplayedAttribute> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.holderRegistry(Registries.ATTRIBUTE),
                        DisplayedAttribute::attribute,
                        ByteBufCodecs.optional(ByteBufCodecs.holderRegistry(Registries.ATTRIBUTE)),
                        DisplayedAttribute::baseAttribute,
                        DisplayedAttribute::new
                );

        public static final StreamCodec<RegistryFriendlyByteBuf, List<DisplayedAttribute>> LIST_STREAM_CODEC =
                STREAM_CODEC.apply(ByteBufCodecs.list());

        public static DisplayedAttribute create(RegistryOps<JsonElement> context, JsonObject json) {
            var attribute = Attribute.CODEC.parse(context, json.get("attribute")).result().orElseThrow();
            var baseAttribute = Attribute.CODEC.parse(context, json.get("base_attribute")).result();
            return new DisplayTypes.DisplayedAttribute(attribute, baseAttribute);
        }
    }

    public record DisplayedValueComponent(DataComponentType<?> valueComponent, String componentName, List<EnchantmentValueEffectReader> interpreters) {

        public static final Codec<DisplayedValueComponent> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                EnchantmentEffectComponents.COMPONENT_CODEC.fieldOf("component").forGetter(DisplayedValueComponent::valueComponent),
                Codec.STRING.fieldOf("component_name").forGetter(DisplayedValueComponent::componentName),
                EnchantmentValueEffectReader.CODEC.listOf().fieldOf("interpreters").forGetter(DisplayedValueComponent::interpreters)
        ).apply(inst, DisplayedValueComponent::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, DisplayedValueComponent> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.registry(ENCHANTMENT_EFFECT_COMPONENT_TYPE), DisplayedValueComponent::valueComponent,
                        ByteBufCodecs.STRING_UTF8, DisplayedValueComponent::componentName,
                        EnchantmentValueEffectReader.LIST_STREAM_CODEC, DisplayedValueComponent::interpreters,
                        DisplayedValueComponent::new
                );

        public static final StreamCodec<RegistryFriendlyByteBuf, List<DisplayedValueComponent>> LIST_STREAM_CODEC =
                STREAM_CODEC.apply(ByteBufCodecs.list());


        public EnchantmentValueEffectReader findMatching(ItemStack stack) {
            if (interpreters.size() == 1) {
                return interpreters.getFirst();
            }
            for (EnchantmentValueEffectReader interpreter : interpreters) {
                if (interpreter.filter().isPresent()) {
                    if (stack.is(interpreter.filter().get())) {
                        return interpreter;
                    }
                }
                else {
                    return interpreter;
                }
            }
            throw new UnsupportedOperationException("Value display does not have any fitting value interpreters");
        }

        public static DisplayedValueComponent create(RegistryOps<JsonElement> context, JsonObject json) {
            var component = json.get("component");
            var value = EnchantmentEffectComponents.COMPONENT_CODEC.parse(context, component).result().orElseThrow();
            var name = component.getAsString();
            List<EnchantmentValueEffectReader> interpreters = new ArrayList<>();
            if (json.has("display")) {
                var array = json.get("display").getAsJsonArray();
                for (JsonElement jsonElement : array) {
                    var object = jsonElement.getAsJsonObject();
                    interpreters.add(EnchantmentValueEffectReader.create(context, object));
                }
            }
            else {
                interpreters.add(EnchantmentValueEffectReader.create(context, json));
            }
            return new DisplayTypes.DisplayedValueComponent(value, name, interpreters);
        }

    }

    public record DisplayedEntityEffect(MapCodec<? extends EnchantmentEntityEffect> entityEffect, EnchantmentEntityEffectReader reader) {

        public static final Codec<DisplayedEntityEffect> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                EnchantmentEntityEffectReader.CODEC.fieldOf("reader").forGetter(DisplayedEntityEffect::reader)
        ).apply(inst, reader -> new DisplayedEntityEffect(reader.effectType(), reader)));

        public static final StreamCodec<RegistryFriendlyByteBuf, DisplayedEntityEffect> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.registry(ENCHANTMENT_ENTITY_EFFECT_TYPE), DisplayedEntityEffect::entityEffect,
                        EnchantmentEntityEffectReader.STREAM_CODEC, DisplayedEntityEffect::reader,
                        DisplayedEntityEffect::new
                );

        public static final StreamCodec<RegistryFriendlyByteBuf, List<DisplayedEntityEffect>> LIST_STREAM_CODEC =
                STREAM_CODEC.apply(ByteBufCodecs.list());

        public static DisplayedEntityEffect create(RegistryOps<JsonElement> context, JsonObject json) {
            var interpreter = EnchantmentEntityEffectReader.CODEC.parse(context, json).result().orElseThrow();
            var effectType = interpreter.effectType();
            return new DisplayTypes.DisplayedEntityEffect(effectType, interpreter);
        }
    }
}
