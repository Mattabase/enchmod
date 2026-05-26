package team.lodestar.enchmod.common.enchanting.value_display;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import team.lodestar.enchmod.common.enchanting.value_display.data.EnchantmentModifierDataStack;
import team.lodestar.enchmod.common.enchanting.value_display.reader.EnchantmentEffectValueCondenser;
import team.lodestar.enchmod.common.enchanting.value_display.reader.LevelBasedValueReader;
import team.lodestar.lodestone.modules.toolkit.enchanting.LocatedEnchantmentEffect;
import team.lodestar.lodestone.modules.toolkit.enchanting.LodestoneEnchantmentDataHelper;
import team.lodestar.lodestone.modules.toolkit.enchanting.LodestoneEnchantmentEntityEffectHelper;
import team.lodestar.lodestone.modules.toolkit.enchanting.LodestoneEntityEnchantmentEffectFilter;

import javax.annotation.Nonnull;
import java.util.*;

public record EnchantmentDefinitionReader(List<LevelBasedValueReader> valueReaders, List<EnchantmentEffectValueCondenser> condensers) {

    public static final Codec<EnchantmentDefinitionReader> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            LevelBasedValueReader.CODEC.listOf().fieldOf("value_readers").forGetter(EnchantmentDefinitionReader::valueReaders),
            EnchantmentEffectValueCondenser.CODEC.listOf().optionalFieldOf("value_condensers", Collections.emptyList()).forGetter(EnchantmentDefinitionReader::condensers)
    ).apply(inst, EnchantmentDefinitionReader::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, EnchantmentDefinitionReader> STREAM_CODEC =
            StreamCodec.composite(
                    LevelBasedValueReader.LIST_STREAM_CODEC, EnchantmentDefinitionReader::valueReaders,
                    EnchantmentEffectValueCondenser.LIST_STREAM_CODEC, EnchantmentDefinitionReader::condensers,
                    EnchantmentDefinitionReader::new
            );

    @Nonnull
    public ArrayList<Data> getValueComponentInterpretation(EnchantmentModifierDataStack.Args dataStack, ItemStack item, DisplayedValueComponent data) {
        var effect = LodestoneEnchantmentDataHelper.findSpecialComponent(item, data.valueComponent());
        return getModifiers(dataStack, effect);
    }

    @Nonnull
    public ArrayList<Data> getEntityEffectInterpretation(EnchantmentModifierDataStack.Args dataStack, ItemStack item, DisplayedEntityEffect data) {
        var filter = LodestoneEntityEnchantmentEffectFilter.byRegistry(data.entityEffect())
                .withEnchantmentFilter(dataStack.getFilter())
                .withComparisonBroker(dataStack.getEnchantedStack());
        var effect = LodestoneEnchantmentEntityEffectHelper.findEnchantmentEffect(item, filter);
        return getModifiers(dataStack, effect);
    }


    public ArrayList<Data> getModifiers(EnchantmentModifierDataStack.Args dataStack, LocatedEnchantmentEffect<?> effect) {
        ArrayList<Data> result = new ArrayList<>();
        if (!effect.isPresent()) {
            return result;
        }
        Holder<Enchantment> enchantment = effect.getEnchantment();
        int enchantmentLevel = effect.getLevel();
        var values = LodestoneEnchantmentDataHelper.findLevelBasedValues(effect.getEffect());

        int size = Math.min(values.size(), valueReaders.size());
        for (int i = 0; i < size; i++) {
            var value = values.get(i);
            var interpreter = valueReaders.get(i);
            result.add(interpreter.process(dataStack, enchantment, value, enchantmentLevel));
        }
        if (!condensers().isEmpty()) {
            var condensed = new ArrayList<Data>();
            var toRemove = new ArrayList<Data>();
            for (EnchantmentEffectValueCondenser condenser : condensers()) {
                var optional = condenser.reduce(result);
                if (optional.isPresent()) {
                    var fusedValue = optional.get();
                    condensed.add(fusedValue);
                    for (int index : condenser.indices()) {
                        toRemove.add(result.get(index));
                    }
                }
            }
            result.removeAll(toRemove);
            result.addAll(condensed);
        }
        return result;
    }

    public record Data(Holder<Enchantment> enchantment, String id, float baseValue, float value) {

    }
}
