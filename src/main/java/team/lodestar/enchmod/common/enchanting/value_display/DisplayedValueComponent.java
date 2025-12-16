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
import team.lodestar.enchmod.common.enchanting.value_display.data.DisplayedEnchantmentValue;
import team.lodestar.enchmod.common.enchanting.value_display.data.EnchantmentModifierDataStack;
import team.lodestar.enchmod.common.enchanting.value_display.reader.EnchantmentValueEffectReader;
import team.lodestar.lodestone.systems.enchanting.LocatedEnchantmentEffect;
import team.lodestar.lodestone.systems.enchanting.LodestoneEnchantmentDataHelper;
import team.lodestar.lodestone.systems.enchanting.LodestoneEnchantmentValueEffectHelper;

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
            EnchantmentValueEffectReader.CODEC.listOf().optionalFieldOf("simpleDisplay").forGetter(DisplayedValueComponent::simpleDisplay),
            DisplayedLevelBasedValues.CODEC.optionalFieldOf("complexDisplay").forGetter(DisplayedValueComponent::complexDisplay)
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


    public Either<EnchantmentValueEffectReader, ArrayList<DisplayedEnchantmentValue>> getDisplay(ItemStack stack, EnchantmentModifierDataStack.Args dataStack, DataComponentType<?> component) {
        var effect = LodestoneEnchantmentDataHelper.findSpecialComponent(stack, component);
        return getDisplay(stack, dataStack, effect);
    }
    public Either<EnchantmentValueEffectReader, ArrayList<DisplayedEnchantmentValue>> getDisplay(ItemStack stack, EnchantmentModifierDataStack.Args dataStack, LocatedEnchantmentEffect<?> effect) {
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
            return Either.left(EnchantmentValueEffectReader.DEFAULT);
        }
        else {
            return Either.right(complexDisplay.map(c -> c.getModifiers(dataStack, effect)).orElse(new ArrayList<>()));
        }
    }

    public Optional<EnchantmentValueEffectReader> getSimpleDisplay(ItemStack stack) {
        if (simpleDisplay.isPresent()) {
            var display = simpleDisplay.get();
            if (display.size() == 1) {
                return Optional.ofNullable(display.getFirst());
            }
            for (EnchantmentValueEffectReader reader : display) {
                if (reader.filter().isPresent()) {
                    if (stack.is(reader.filter().get())) {
                        return Optional.of(reader);
                    }
                } else {
                    return Optional.of(reader);
                }
            }
            return Optional.of(EnchantmentValueEffectReader.DEFAULT);
        }
        return Optional.empty();
    }

    public ArrayList<DisplayedEnchantmentValue> getComplexDisplay(EnchantmentModifierDataStack.Args dataStack, LocatedEnchantmentEffect<?> effect) {
        return complexDisplay.map(c -> c.getModifiers(dataStack, effect)).orElse(new ArrayList<>());
    }
}
