package team.lodestar.enchmod.datagen.enchantment.database.dataentry.display;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import team.lodestar.enchmod.client.tooltip.enchantment.EnchantmentTooltipHelper;
import team.lodestar.enchmod.core.listeners.value_display.EnchantmentEntityEffectDisplayDataReloadListener;
import team.lodestar.enchmod.datagen.enchantment.EnchantmentEverythingDatagen;
import team.lodestar.enchmod.datagen.enchantment.builder.ArbitraryValueCondenserBuilder;
import team.lodestar.enchmod.datagen.enchantment.builder.LevelBasedValueReaderBuilder;

import java.util.function.Consumer;

public class EntityEffectDisplayEntry extends LevelBasedValueParserEntry {

    public EntityEffectDisplayEntry(ResourceLocation component) {
        super(component);
    }

    @Override
    public LevelBasedValueParserEntry valueReader(Consumer<LevelBasedValueReaderBuilder> consumer, String translation) {
        return super.valueReader(consumer, translation);
    }

    @Override
    public String getDataLocation() {
        return EnchantmentEntityEffectDisplayDataReloadListener.DIRECTORY;
    }

    @Override
    public EnchantmentTooltipHelper.DisplayType getDisplayType() {
        return EnchantmentTooltipHelper.DisplayType.ENTITY_COMPONENT;
    }

    @Override
    public JsonObject build(EnchantmentEverythingDatagen datagen) {
        JsonObject json = new JsonObject();
        json.addProperty("effect_type", id.toString());

        JsonObject display = new JsonObject();
        JsonArray valueReaderArray = new JsonArray();
        for (LevelBasedValueReaderBuilder reader : valueReaders) {
            valueReaderArray.add(reader.build());
        }
        display.add("value_readers", valueReaderArray);

        JsonArray condenserArray = new JsonArray();
        for (ArbitraryValueCondenserBuilder condenser : valueCondensers) {
            condenserArray.add(condenser.build());
        }
        display.add("value_condensers", condenserArray);
        json.add("display", display);
        return json;
    }
}