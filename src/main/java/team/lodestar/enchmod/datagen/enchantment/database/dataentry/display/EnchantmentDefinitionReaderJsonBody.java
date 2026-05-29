package team.lodestar.enchmod.datagen.enchantment.database.dataentry.display;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;
import team.lodestar.enchmod.client.tooltip.enchantment.EnchantmentTooltipHelper;
import team.lodestar.enchmod.common.enchanting.value_display.EnchantmentDefinitionReader;
import team.lodestar.enchmod.datagen.EnchmodLangDatagen;
import team.lodestar.enchmod.datagen.enchantment.builder.EnchantmentDefinitionReaderBuilder;
import team.lodestar.enchmod.datagen.enchantment.builder.LevelBasedValueReaderBuilder;
import team.lodestar.enchmod.datagen.enchantment.builder.ArbitraryValueCondenserBuilder;
import team.lodestar.enchmod.datagen.enchantment.database.dataentry.WaywardDatagenJsonBody;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public abstract class EnchantmentDefinitionReaderJsonBody<T> extends WaywardDatagenJsonBody<T> {

    protected final EnchantmentDefinitionReaderBuilder definitionBuilder = new EnchantmentDefinitionReaderBuilder();
    protected final List<String> translations = new ArrayList<>();
    protected final List<VariantEntry> variantEntries = new ArrayList<>();

    public EnchantmentDefinitionReaderJsonBody(ResourceLocation id) {
        super(id);
    }

    public EnchantmentDefinitionReaderJsonBody<T> valueReader(Consumer<LevelBasedValueReaderBuilder> consumer, String translation) {
        translations.add(translation);
        return valueReader(consumer);
    }

    public EnchantmentDefinitionReaderJsonBody<T> valueReader(Consumer<LevelBasedValueReaderBuilder> consumer) {
        definitionBuilder.addReader(consumer);
        return this;
    }

    public EnchantmentDefinitionReaderJsonBody<T> valueCondenser(Consumer<ArbitraryValueCondenserBuilder> consumer) {
        definitionBuilder.addCondenser(consumer);
        return this;
    }

    public EnchantmentDefinitionReaderJsonBody<T> variant(ResourceKey<Enchantment> enchantment, String translation) {
        variantEntries.add(new VariantEntry(enchantment, translation));
        return this;
    }

    public abstract EnchantmentTooltipHelper.DisplayType getDisplayType();

    @Override
    public void addLang(EnchmodLangDatagen langDatagen) {
        for (VariantEntry variantEntry : variantEntries) {
            langDatagen.addModifierKey(id.toString(), variantEntry);
        }
        definitionBuilder.addLang(langDatagen, getDisplayType(), translations);
    }

    public record VariantEntry(ResourceKey<Enchantment> enchantment, String translation) {

    }
}
