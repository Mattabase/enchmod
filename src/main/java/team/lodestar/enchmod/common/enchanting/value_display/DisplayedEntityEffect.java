package team.lodestar.enchmod.common.enchanting.value_display;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import team.lodestar.enchmod.common.enchanting.value_display.data.DisplayedEnchantmentValue;
import team.lodestar.enchmod.common.enchanting.value_display.data.DisplayedEnchantmentValues;
import team.lodestar.enchmod.common.enchanting.value_display.data.EnchantmentModifierDataStack;
import team.lodestar.enchmod.common.enchanting.value_display.reader.EnchantmentEntityEffectValueCondenser;
import team.lodestar.enchmod.common.enchanting.value_display.reader.LevelBasedValueReader;
import team.lodestar.lodestone.systems.enchanting.LocatedEnchantmentEffect;
import team.lodestar.lodestone.systems.enchanting.LodestoneEnchantmentEntityEffectHelper;

import java.util.*;

import static net.minecraft.core.registries.Registries.ENCHANTMENT_ENTITY_EFFECT_TYPE;

public record DisplayedEntityEffect(MapCodec<? extends EnchantmentEntityEffect> entityEffect,
                                    List<LevelBasedValueReader> valueReaders, List<EnchantmentEntityEffectValueCondenser> condensers) {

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
            LevelBasedValueReader.CODEC.listOf().fieldOf("value_readers").forGetter(DisplayedEntityEffect::valueReaders),
            EnchantmentEntityEffectValueCondenser.CODEC.listOf().optionalFieldOf("value_condensers", Collections.emptyList()).forGetter(DisplayedEntityEffect::condensers)
    ).apply(inst, DisplayedEntityEffect::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, DisplayedEntityEffect> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.registry(ENCHANTMENT_ENTITY_EFFECT_TYPE), DisplayedEntityEffect::entityEffect,
                    LevelBasedValueReader.LIST_STREAM_CODEC, DisplayedEntityEffect::valueReaders,
                    EnchantmentEntityEffectValueCondenser.LIST_STREAM_CODEC, DisplayedEntityEffect::condensers,
                    DisplayedEntityEffect::new
            );

    public static final StreamCodec<RegistryFriendlyByteBuf, List<DisplayedEntityEffect>> LIST_STREAM_CODEC =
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
            for (EnchantmentEntityEffectValueCondenser condenser : condensers()) {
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
