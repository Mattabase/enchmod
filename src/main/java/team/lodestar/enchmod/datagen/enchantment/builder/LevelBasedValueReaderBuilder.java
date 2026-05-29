package team.lodestar.enchmod.datagen.enchantment.builder;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import team.lodestar.enchmod.client.tooltip.enchantment.EnchantmentTooltipHelper;
import team.lodestar.enchmod.common.enchanting.value_display.math.OperationType;
import team.lodestar.enchmod.common.enchanting.value_display.reader.LevelBasedValueReader;
import team.lodestar.enchmod.datagen.EnchmodLangDatagen;

import java.util.Optional;

public final class LevelBasedValueReaderBuilder {
    private String id;
    private OperationType type = OperationType.ADD;
    private float base;
    private boolean selfComparisonOnly = true;
    private Holder<Attribute> baseAttribute;

    public LevelBasedValueReaderBuilder id(String id) {
        this.id = id;
        return this;
    }

    public LevelBasedValueReaderBuilder type(OperationType type) {
        this.type = type;
        return this;
    }

    public LevelBasedValueReaderBuilder base(float base) {
        this.base = base;
        return this;
    }

    public LevelBasedValueReaderBuilder selfComparisonOnly(boolean selfComparisonOnly) {
        this.selfComparisonOnly = selfComparisonOnly;
        return this;
    }

    public LevelBasedValueReaderBuilder baseAttribute(Holder<Attribute> baseAttribute) {
        this.baseAttribute = baseAttribute;
        return this;
    }

    public void addTranslation(EnchmodLangDatagen langDatagen, EnchantmentTooltipHelper.DisplayType displayType, String translation) {
        langDatagen.addModifierKey(id, displayType, translation);
    }

    public LevelBasedValueReader build() {
        return new LevelBasedValueReader(id, type, base, selfComparisonOnly, Optional.ofNullable(baseAttribute));
    }
}