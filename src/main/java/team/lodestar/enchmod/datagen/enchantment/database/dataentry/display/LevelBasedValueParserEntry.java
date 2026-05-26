package team.lodestar.enchmod.datagen.enchantment.database.dataentry.display;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;
import team.lodestar.enchmod.client.tooltip.enchantment.EnchantmentTooltipHelper;
import team.lodestar.enchmod.datagen.EnchmodLangDatagen;
import team.lodestar.enchmod.datagen.enchantment.builder.LevelBasedValueReaderBuilder;
import team.lodestar.enchmod.datagen.enchantment.database.dataentry.WaywardDatagenDatabaseEntry;
import team.lodestar.enchmod.datagen.enchantment.builder.ArbitraryValueCondenserBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public abstract class LevelBasedValueParserEntry extends WaywardDatagenDatabaseEntry {

    protected final List<LevelBasedValueReaderBuilder> valueReaders = new ArrayList<>();
    protected final List<ArbitraryValueCondenserBuilder> valueCondensers = new ArrayList<>();
    protected final List<String> translations = new ArrayList<>();
    protected final List<VariantEntry> variantEntries = new ArrayList<>();
    private String translation;

    public LevelBasedValueParserEntry(ResourceLocation id) {
        super(id);
    }

    public LevelBasedValueParserEntry valueReader(Consumer<LevelBasedValueReaderBuilder> consumer, String translation) {
        translations.add(translation);
        return valueReader(consumer);
    }

    public LevelBasedValueParserEntry valueReader(Consumer<LevelBasedValueReaderBuilder> consumer) {
        LevelBasedValueReaderBuilder builder = new LevelBasedValueReaderBuilder();
        consumer.accept(builder);
        valueReaders.add(builder);
        return this;
    }

    public LevelBasedValueParserEntry valueCondenser(Consumer<ArbitraryValueCondenserBuilder> consumer) {
        ArbitraryValueCondenserBuilder builder = new ArbitraryValueCondenserBuilder();
        consumer.accept(builder);
        valueCondensers.add(builder);
        return this;
    }

    public LevelBasedValueParserEntry translation(String translation) {
        this.translation = translation;
        return this;
    }

    public LevelBasedValueParserEntry variant(ResourceKey<Enchantment> enchantment, String translation) {
        variantEntries.add(new VariantEntry(enchantment, translation));
        return this;
    }

    public abstract EnchantmentTooltipHelper.DisplayType getDisplayType();

    @Override
    public void addLang(EnchmodLangDatagen langDatagen) {
        var displayType = getDisplayType();
        addTranslation(langDatagen, displayType, translation);
        for (VariantEntry variantEntry : variantEntries) {
            langDatagen.addModifierKey(id.toString(), variantEntry);
        }
        for (int i = 0; i < translations.size(); i++) {
            valueReaders.get(i).addTranslation(langDatagen, displayType, translations.get(i));
        }

    }

    public record VariantEntry(ResourceKey<Enchantment> enchantment, String translation) {

    }
}
