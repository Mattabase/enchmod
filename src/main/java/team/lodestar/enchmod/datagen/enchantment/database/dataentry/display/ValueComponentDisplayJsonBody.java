package team.lodestar.enchmod.datagen.enchantment.database.dataentry.display;

import com.mojang.serialization.Codec;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import team.lodestar.enchmod.client.tooltip.enchantment.EnchantmentTooltipHelper;
import team.lodestar.enchmod.common.enchanting.value_display.DisplayedValueComponent;
import team.lodestar.enchmod.core.listeners.value_display.EnchantmentValueComponentDisplayDataReloadListener;
import team.lodestar.enchmod.datagen.EnchmodLangDatagen;
import team.lodestar.enchmod.datagen.enchantment.EnchantmentEverythingDatagen;
import team.lodestar.enchmod.datagen.enchantment.builder.ValueComponentReaderBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class ValueComponentDisplayJsonBody extends EnchantmentDefinitionReaderJsonBody<DisplayedValueComponent> {

    private final List<ValueComponentReaderBuilder> componentReaders = new ArrayList<>();
    private String translation;

    public ValueComponentDisplayJsonBody(ResourceLocation component) {
        super(component);
    }

    @Override
    public String getDataLocation() {
        return EnchantmentValueComponentDisplayDataReloadListener.DIRECTORY;
    }

    @Override
    public EnchantmentTooltipHelper.DisplayType getDisplayType() {
        return EnchantmentTooltipHelper.DisplayType.VALUE_COMPONENT;
    }

    @Override
    public Codec<DisplayedValueComponent> getCodec() {
        return DisplayedValueComponent.DIRECT_CODEC;
    }

    public ValueComponentDisplayJsonBody reader(Consumer<ValueComponentReaderBuilder> consumer) {
        var builder = new ValueComponentReaderBuilder();
        consumer.accept(builder);
        componentReaders.add(builder);
        return this;
    }

    public ValueComponentDisplayJsonBody translation(String translation) {
        this.translation = translation;
        return this;
    }

    @Override
    public void addLang(EnchmodLangDatagen langDatagen) {
        for (ValueComponentReaderBuilder interpreter : componentReaders) {
            interpreter.addTranslation(langDatagen, getDisplayType());
        }
        addTranslation(langDatagen, getDisplayType(), translation);
        super.addLang(langDatagen);
    }

    @Override
    public DisplayedValueComponent build(EnchantmentEverythingDatagen datagen, HolderLookup.Provider provider) {
        var dataComponentType = BuiltInRegistries.ENCHANTMENT_EFFECT_COMPONENT_TYPE.get(id);
        if (!componentReaders.isEmpty() && !definitionBuilder.isEmpty()) {
            throw new UnsupportedOperationException("Value Component Display cannot utilize both a value effect reader and an enchantment definition reader at once");
        }
        if (!componentReaders.isEmpty()) {
            var list = Optional.of(componentReaders.stream().map(ValueComponentReaderBuilder::build).collect(Collectors.toList()));
            return new DisplayedValueComponent(dataComponentType, list, Optional.empty());
        } else {
            return new DisplayedValueComponent(dataComponentType, Optional.empty(), Optional.of(definitionBuilder.build()));
        }
    }
}