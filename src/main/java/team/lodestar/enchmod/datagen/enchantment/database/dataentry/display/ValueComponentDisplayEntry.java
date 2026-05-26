package team.lodestar.enchmod.datagen.enchantment.database.dataentry.display;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import team.lodestar.enchmod.client.tooltip.enchantment.EnchantmentTooltipHelper;
import team.lodestar.enchmod.core.listeners.value_display.EnchantmentValueComponentDisplayDataReloadListener;
import team.lodestar.enchmod.datagen.EnchmodLangDatagen;
import team.lodestar.enchmod.datagen.enchantment.EnchantmentEverythingDatagen;
import team.lodestar.enchmod.datagen.enchantment.builder.ArbitraryValueCondenserBuilder;
import team.lodestar.enchmod.datagen.enchantment.builder.LevelBasedValueReaderBuilder;
import team.lodestar.enchmod.datagen.enchantment.builder.ValueComponentReaderBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ValueComponentDisplayEntry extends LevelBasedValueParserEntry {
    private final List<ValueComponentReaderBuilder> readers = new ArrayList<>();

    public ValueComponentDisplayEntry(ResourceLocation component) {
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

    public ValueComponentDisplayEntry reader(Consumer<ValueComponentReaderBuilder> consumer) {
        ValueComponentReaderBuilder builder = new ValueComponentReaderBuilder();
        consumer.accept(builder);
        readers.add(builder);
        return this;
    }

    @Override
    public ValueComponentDisplayEntry translation(String translation) {
        return (ValueComponentDisplayEntry) super.translation(translation);
    }

    @Override
    public void addLang(EnchmodLangDatagen langDatagen) {
        for (ValueComponentReaderBuilder interpreter : readers) {
            interpreter.addTranslation(langDatagen, getDisplayType());
        }
        super.addLang(langDatagen);
    }

    @Override
    public JsonObject build(EnchantmentEverythingDatagen datagen) {
        JsonObject json = new JsonObject();
        json.addProperty("component", id.toString());

        if (!readers.isEmpty() && !valueReaders.isEmpty()) {
            throw new UnsupportedOperationException("Value Component Display cannot utilize both a value effect reader and a enchantment definition reader at once");
        }
        if (!readers.isEmpty()) {
            JsonArray simple = new JsonArray();
            for (ValueComponentReaderBuilder reader : readers) {
                simple.add(reader.build());
            }
            json.add("simple_display", simple);
        } else if (!valueReaders.isEmpty()) {
            JsonObject complex = new JsonObject();

            JsonArray valueReaderArray = new JsonArray();
            for (LevelBasedValueReaderBuilder reader : valueReaders) {
                valueReaderArray.add(reader.build());
            }
            complex.add("value_readers", valueReaderArray);

            JsonArray condenserArray = new JsonArray();
            for (ArbitraryValueCondenserBuilder condenser : valueCondensers) {
                condenserArray.add(condenser.build());
            }
            complex.add("value_condensers", condenserArray);

            json.add("complex_display", complex);
        }
        return json;
    }
}