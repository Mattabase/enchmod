package team.lodestar.enchmod.datagen.enchantment.builder;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import team.lodestar.enchmod.common.enchanting.value_display.math.ComparisonType;
import team.lodestar.enchmod.common.enchanting.value_display.reader.EnchantmentEffectValueCondenser;

import java.util.ArrayList;
import java.util.List;

public final class ArbitraryValueCondenserBuilder {
    private String updatedName;
    private List<Integer> indices = new ArrayList<>();
    private ComparisonType type = ComparisonType.EQUAL;

    public ArbitraryValueCondenserBuilder updatedName(String updatedName) {
        this.updatedName = updatedName;
        return this;
    }

    public ArbitraryValueCondenserBuilder indices(int first, int second) {
        this.indices = List.of(first, second);
        return this;
    }

    public ArbitraryValueCondenserBuilder type(ComparisonType type) {
        this.type = type;
        return this;
    }

    public EnchantmentEffectValueCondenser build() {
        return new EnchantmentEffectValueCondenser(updatedName, indices, type);
    }
}
