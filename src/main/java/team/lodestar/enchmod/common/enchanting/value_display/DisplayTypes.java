package team.lodestar.enchmod.common.enchanting.value_display;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import team.lodestar.enchmod.common.enchanting.value_display.reader.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static net.minecraft.core.registries.Registries.*;

public class DisplayTypes {

    public record DisplayedAttribute(Holder<Attribute> attribute, Optional<Holder<Attribute>> baseAttribute) {

        public static final Codec<DisplayedAttribute> DIRECT_CODEC = RecordCodecBuilder.create(inst -> inst.group(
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
    }

    public record DisplayedValueComponent(DataComponentType<?> valueComponent, List<EnchantmentValueEffectReader> interpreters) {

        public static ResourceLocation getComponentId(DataComponentType<?> component) {
            for (Map.Entry<ResourceKey<DataComponentType<?>>, DataComponentType<?>> entry : BuiltInRegistries.ENCHANTMENT_EFFECT_COMPONENT_TYPE.entrySet()) {
                if (entry.getValue().equals(component)) {
                    return entry.getKey().location();
                }
            }
            throw new UnsupportedOperationException();
        }

        public static final Codec<DisplayedValueComponent> DIRECT_CODEC = RecordCodecBuilder.create(inst -> inst.group(
                EnchantmentEffectComponents.COMPONENT_CODEC.fieldOf("component").forGetter(DisplayedValueComponent::valueComponent),
                EnchantmentValueEffectReader.CODEC.listOf().fieldOf("interpreters").forGetter(DisplayedValueComponent::interpreters)
        ).apply(inst, DisplayedValueComponent::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, DisplayedValueComponent> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.registry(ENCHANTMENT_EFFECT_COMPONENT_TYPE), DisplayedValueComponent::valueComponent,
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
    }

    public record DisplayedEntityEffect(MapCodec<? extends EnchantmentEntityEffect> entityEffect, EnchantmentEntityEffectReader reader) {

        public static ResourceLocation getComponentId(MapCodec<? extends EnchantmentEntityEffect> entityEffect) {
            for (Map.Entry<ResourceKey<MapCodec<? extends EnchantmentEntityEffect>>, MapCodec<? extends EnchantmentEntityEffect>> entry : BuiltInRegistries.ENCHANTMENT_ENTITY_EFFECT_TYPE.entrySet()) {
                if (entry.getValue().equals(entityEffect)) {
                    return entry.getKey().location();
                }
            }
            throw new UnsupportedOperationException();
        }

        public static final Codec<MapCodec<? extends EnchantmentEntityEffect>> EFFECT_CODEC = BuiltInRegistries.ENCHANTMENT_ENTITY_EFFECT_TYPE.byNameCodec();

        public static final Codec<DisplayedEntityEffect> DIRECT_CODEC = RecordCodecBuilder.create(inst -> inst.group(
                EFFECT_CODEC.fieldOf("effect_type").forGetter(DisplayedEntityEffect::entityEffect),
                EnchantmentEntityEffectReader.CODEC.fieldOf("reader").forGetter(DisplayedEntityEffect::reader)
        ).apply(inst, DisplayedEntityEffect::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, DisplayedEntityEffect> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.registry(ENCHANTMENT_ENTITY_EFFECT_TYPE), DisplayedEntityEffect::entityEffect,
                        EnchantmentEntityEffectReader.STREAM_CODEC, DisplayedEntityEffect::reader,
                        DisplayedEntityEffect::new
                );

        public static final StreamCodec<RegistryFriendlyByteBuf, List<DisplayedEntityEffect>> LIST_STREAM_CODEC =
                STREAM_CODEC.apply(ByteBufCodecs.list());
    }
}
