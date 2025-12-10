package team.lodestar.enchmod.common.enchanting.modifier.reader;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import team.lodestar.enchmod.common.enchanting.modifier.data.*;
import team.lodestar.lodestone.systems.enchanting.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static net.minecraft.core.registries.Registries.ENCHANTMENT_ENTITY_EFFECT_TYPE;

public record EnchantmentEntityEffectReader(MapCodec<? extends EnchantmentEntityEffect> effectType,
                                            List<LevelBasedValueReader> valueReaders, List<ArbitraryEnchantmentValueCondenser> condensers) {

    public static final Codec<MapCodec<? extends EnchantmentEntityEffect>> EFFECT_CODEC = BuiltInRegistries.ENCHANTMENT_ENTITY_EFFECT_TYPE.byNameCodec();

    public static final Codec<EnchantmentEntityEffectReader> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            EFFECT_CODEC.fieldOf("effect_type").forGetter(EnchantmentEntityEffectReader::effectType),
            LevelBasedValueReader.CODEC.listOf().fieldOf("value_readers").forGetter(EnchantmentEntityEffectReader::valueReaders),
            ArbitraryEnchantmentValueCondenser.CODEC.listOf().optionalFieldOf("value_condensers", Collections.emptyList()).forGetter(EnchantmentEntityEffectReader::condensers)
    ).apply(instance, EnchantmentEntityEffectReader::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, EnchantmentEntityEffectReader> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.registry(ENCHANTMENT_ENTITY_EFFECT_TYPE), EnchantmentEntityEffectReader::effectType,
                    LevelBasedValueReader.LIST_STREAM_CODEC, EnchantmentEntityEffectReader::valueReaders,
                    ArbitraryEnchantmentValueCondenser.LIST_STREAM_CODEC, EnchantmentEntityEffectReader::condensers,
                    EnchantmentEntityEffectReader::new
            );

    public static final StreamCodec<RegistryFriendlyByteBuf, List<EnchantmentEntityEffectReader>> LIST_STREAM_CODEC =
            STREAM_CODEC.apply(ByteBufCodecs.list());


    public Optional<DisplayedEnchantmentValues> getModifiers(EnchantmentModifierDataStack.Args dataStack, LocatedEnchantmentEffect<?> effect) {
        if (!effect.isPresent()) {
            return Optional.empty();
        }
        Holder<Enchantment> enchantment = effect.getEnchantment();
        int enchantmentLevel = effect.getLevel();
        var values = LodestoneEnchantmentEntityEffectHelper.findEntityEffectValues(effect.getEffect());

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