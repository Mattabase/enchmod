package team.lodestar.enchmod.common.enchanting.value_display;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import team.lodestar.enchmod.common.enchanting.value_display.reader.EnchantmentValueEffectReader;

import java.util.*;

import static net.minecraft.core.registries.Registries.ENCHANTMENT_EFFECT_COMPONENT_TYPE;

public record DisplayedValueComponent(DataComponentType<?> valueComponent,
                                      Optional<List<EnchantmentValueEffectReader>> simpleDisplay,
                                      Optional<DisplayedLevelBasedValues> complexDisplay) {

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
            EnchantmentValueEffectReader.CODEC.listOf().optionalFieldOf("simple_display").forGetter(DisplayedValueComponent::simpleDisplay),
            DisplayedLevelBasedValues.CODEC.optionalFieldOf("complex_display").forGetter(DisplayedValueComponent::complexDisplay)
    ).apply(inst, DisplayedValueComponent::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, DisplayedValueComponent> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.registry(ENCHANTMENT_EFFECT_COMPONENT_TYPE), DisplayedValueComponent::valueComponent,
                    EnchantmentValueEffectReader.LIST_STREAM_CODEC.apply(ByteBufCodecs::optional), DisplayedValueComponent::simpleDisplay,
                    DisplayedLevelBasedValues.STREAM_CODEC.apply(ByteBufCodecs::optional), DisplayedValueComponent::complexDisplay,
                    DisplayedValueComponent::new
            );

    public static final StreamCodec<RegistryFriendlyByteBuf, List<DisplayedValueComponent>> LIST_STREAM_CODEC =
            STREAM_CODEC.apply(ByteBufCodecs.list());


    public Either<EnchantmentValueEffectReader, DisplayedLevelBasedValues> getDisplay(ItemStack stack) {
        if (complexDisplay.isPresent()) {
            return Either.right(complexDisplay.get());
        }
        if (simpleDisplay.isPresent()) {
            var display = simpleDisplay.get();
            if (display.size() == 1) {
                return Either.left(display.getFirst());
            }
            for (EnchantmentValueEffectReader reader : display) {
                if (reader.filter().isPresent()) {
                    if (stack.is(reader.filter().get())) {
                        return Either.left(reader);
                    }
                } else {
                    return Either.left(reader);
                }
            }
        }
        return Either.left(EnchantmentValueEffectReader.DEFAULT);
    }
}
