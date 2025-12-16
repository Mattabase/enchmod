package team.lodestar.enchmod.datagen.enchantment.value_display;

import com.google.gson.JsonObject;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import team.lodestar.enchmod.common.enchanting.value_display.math.OperationType;

public final class LevelBasedValueBuilder {
    private String name;
    private OperationType type = OperationType.ADD;
    private float base;
    private boolean selfComparisonOnly = true;
    private Holder<Attribute> baseAttribute;

    public LevelBasedValueBuilder name(String name) {
        this.name = name;
        return this;
    }

    public LevelBasedValueBuilder type(OperationType type) {
        this.type = type;
        return this;
    }

    public LevelBasedValueBuilder base(float base) {
        this.base = base;
        return this;
    }

    public LevelBasedValueBuilder selfComparisonOnly(boolean selfComparisonOnly) {
        this.selfComparisonOnly = selfComparisonOnly;
        return this;
    }

    public LevelBasedValueBuilder baseAttribute(Holder<Attribute> baseAttribute) {
        this.baseAttribute = baseAttribute;
        return this;
    }

    public JsonObject build() {
        JsonObject json = new JsonObject();
        json.addProperty("name", name);
        json.addProperty("type", type.getSerializedName());
        json.addProperty("base", base);
        json.addProperty("self_comparison_only", selfComparisonOnly);
        if (baseAttribute != null) {
            json.addProperty("base_attribute", baseAttribute.getKey().location().toString());
        }
        return json;
    }
}
