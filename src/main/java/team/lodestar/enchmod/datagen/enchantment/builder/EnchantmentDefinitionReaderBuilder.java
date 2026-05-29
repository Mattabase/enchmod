package team.lodestar.enchmod.datagen.enchantment.builder;

import team.lodestar.enchmod.client.tooltip.enchantment.EnchantmentTooltipHelper;
import team.lodestar.enchmod.common.enchanting.value_display.EnchantmentDefinitionReader;
import team.lodestar.enchmod.common.enchanting.value_display.reader.EnchantmentEffectValueCondenser;
import team.lodestar.enchmod.datagen.EnchmodLangDatagen;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class EnchantmentDefinitionReaderBuilder {

    private List<LevelBasedValueReaderBuilder> valueReaders = new ArrayList<>();
    private List<EnchantmentEffectValueCondenser> condensers = new ArrayList<>();

    public void addReader(Consumer<LevelBasedValueReaderBuilder> consumer) {
        LevelBasedValueReaderBuilder builder = new LevelBasedValueReaderBuilder();
        consumer.accept(builder);
        valueReaders.add(builder);
    }

    public void addCondenser(Consumer<ArbitraryValueCondenserBuilder> consumer) {
        ArbitraryValueCondenserBuilder builder = new ArbitraryValueCondenserBuilder();
        consumer.accept(builder);
        condensers.add(builder.build());
    }

    public boolean isEmpty() {
        return valueReaders.isEmpty();
    }

    public void addLang(EnchmodLangDatagen langDatagen, EnchantmentTooltipHelper.DisplayType displayType, List<String> translations) {
        for (int i = 0; i < translations.size(); i++) {
            valueReaders.get(i).addTranslation(langDatagen, displayType, translations.get(i));
        }
    }

    public EnchantmentDefinitionReader build() {
        return new EnchantmentDefinitionReader(valueReaders.stream().map(LevelBasedValueReaderBuilder::build).toList(), condensers);
    }
}