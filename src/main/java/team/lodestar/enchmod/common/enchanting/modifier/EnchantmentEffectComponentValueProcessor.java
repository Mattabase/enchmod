package team.lodestar.enchmod.common.enchanting.modifier;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import team.lodestar.enchmod.common.ModUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public record EnchantmentEffectComponentValueProcessor(MapCodec<? extends EnchantmentEntityEffect> effectType,
                                                       List<Optional<TagKey<Item>>> filters, List<LevelBasedValueReader> valueReaders, List<ArbitraryEnchantmentValueCondenser> condensers) {

    public static final Codec<MapCodec<? extends EnchantmentEntityEffect>> EFFECT_CODEC = BuiltInRegistries.ENCHANTMENT_ENTITY_EFFECT_TYPE.byNameCodec();

    public static final Codec<EnchantmentEffectComponentValueProcessor> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            EFFECT_CODEC.fieldOf("effect_type").forGetter(EnchantmentEffectComponentValueProcessor::effectType),
            ModUtils.optionalCodec(TagKey.codec(Registries.ITEM)).listOf().optionalFieldOf("effect_filter", Collections.emptyList()).forGetter(EnchantmentEffectComponentValueProcessor::filters),
            LevelBasedValueReader.CODEC.listOf().fieldOf("value_readers").forGetter(EnchantmentEffectComponentValueProcessor::valueReaders),
            ArbitraryEnchantmentValueCondenser.CODEC.listOf().optionalFieldOf("value_condensers", Collections.emptyList()).forGetter(EnchantmentEffectComponentValueProcessor::condensers)
    ).apply(instance, EnchantmentEffectComponentValueProcessor::new));

    public Optional<DisplayedEnchantmentValues> getModifiers(EnchantmentModifierDataStack.Args dataStack, Holder<Enchantment> enchantment, List<LevelBasedValue> values, int enchantmentLevel) {
        ArrayList<DisplayedEnchantmentValue> displayedValues = new ArrayList<>();
        int size = Math.min(values.size(), valueReaders.size());
        for (int i = 0; i < size; i++) {
            var value = values.get(i);
            var interpreter = valueReaders.get(i);
            displayedValues.add(interpreter.process(dataStack, enchantment, value, enchantmentLevel));
        }
        if (!condensers().isEmpty()) {
            var condensed = new ArrayList<DisplayedEnchantmentValue>();
            var toRemove = new ArrayList<DisplayedEnchantmentValue>();
            for (ArbitraryEnchantmentValueCondenser condenser : condensers()) {
                var optional = condenser.reduce(displayedValues);
                if (optional.isPresent()) {
                    var fusedValue = optional.get();
                    condensed.add(fusedValue);
                    for (int index : condenser.indices()) {
                        toRemove.add(displayedValues.get(index));
                    }
                }
            }
            displayedValues.removeAll(toRemove);
            displayedValues.addAll(condensed);
        }
        DisplayedEnchantmentValues result = new DisplayedEnchantmentValues(displayedValues);
        return Optional.of(result);
    }
}