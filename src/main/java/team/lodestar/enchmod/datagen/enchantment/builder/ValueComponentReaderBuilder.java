package team.lodestar.enchmod.datagen.enchantment.builder;

import com.google.gson.JsonObject;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.Item;
import team.lodestar.enchmod.client.tooltip.enchantment.EnchantmentTooltipHelper;
import team.lodestar.enchmod.common.enchanting.value_display.DisplayedValueComponent;
import team.lodestar.enchmod.common.enchanting.value_display.math.OperationType;
import team.lodestar.enchmod.common.enchanting.value_display.reader.ValuePostProcessor;
import team.lodestar.enchmod.datagen.EnchmodLangDatagen;

public final class ValueComponentReaderBuilder {
    private String id;
    private String translation;
    private TagKey<Item> filter;
    private Holder<Attribute> baseAttribute;
    private DataComponentType<?> baseComponent;
    private ValuePostProcessor postProcessor;
    private boolean effectivelyAnAttribute;
    private float baseValue;

    public ValueComponentReaderBuilder name(String id, String translation) {
        this.id = id;
        this.translation = translation;
        return this;
    }

    public ValueComponentReaderBuilder filter(TagKey<Item> filter) {
        this.filter = filter;
        return this;
    }

    public ValueComponentReaderBuilder baseAttribute(Holder<Attribute> baseAttribute) {
        this.baseAttribute = baseAttribute;
        return this;
    }

    public ValueComponentReaderBuilder baseComponent(DataComponentType<?> baseComponent) {
        this.baseComponent = baseComponent;
        return this;
    }

    public ValueComponentReaderBuilder postProcessor(Holder<Attribute> attribute, OperationType type) {
        this.postProcessor = new ValuePostProcessor(attribute, type);
        return this;
    }

    public ValueComponentReaderBuilder effectivelyAnAttribute(boolean value) {
        this.effectivelyAnAttribute = value;
        return this;
    }

    public ValueComponentReaderBuilder baseValue(float value) {
        this.baseValue = value;
        return this;
    }

    public void addTranslation(EnchmodLangDatagen langDatagen, EnchantmentTooltipHelper.DisplayType displayType) {
        if (id != null) {
            langDatagen.addModifierKey(id, displayType, translation);
        }
    }

    public JsonObject build() {
        JsonObject json = new JsonObject();

        if (id != null) {
            json.addProperty("id", id);
        }
        if (filter != null) {
            json.addProperty("filter", filter.location().toString());
        }
        if (baseAttribute != null) {
            json.addProperty("base_attribute", baseAttribute.getKey().location().toString());
        }
        if (baseComponent != null) {
            json.addProperty("base_component", DisplayedValueComponent.getComponentId(baseComponent).toString());
        }
        if (postProcessor != null) {
            JsonObject postProcessor = new JsonObject();
            postProcessor.addProperty("attribute", this.postProcessor.attribute().getKey().location().toString());
            postProcessor.addProperty("type", this.postProcessor.type().getSerializedName());
            json.add("post_processor", postProcessor);
        }
        if (effectivelyAnAttribute) {
            json.addProperty("effectively_an_attribute", true);
        }
        if (baseValue != 0) {
            json.addProperty("base_value", baseValue);
        }

        return json;
    }
}
