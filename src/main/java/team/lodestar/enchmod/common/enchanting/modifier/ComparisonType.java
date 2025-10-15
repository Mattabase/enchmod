package team.lodestar.enchmod.common.enchanting.modifier;

import it.unimi.dsi.fastutil.floats.FloatBinaryOperator;
import net.minecraft.util.StringRepresentable;

import java.util.function.BiPredicate;

public enum ComparisonType implements StringRepresentable {
    EQUAL("equal", Float::equals);

    private final String name;
    private final BiPredicate<Float, Float> condition;

    ComparisonType(String name, BiPredicate<Float, Float> condition) {
        this.name = name;
        this.condition = condition;
    }

    public boolean apply(float a, float b) {
        return condition.test(a, b);
    }

    public static final EnumCodec<ComparisonType> CODEC = StringRepresentable.fromEnum(ComparisonType::values);

    @Override
    public String getSerializedName() {
        return name;
    }
}
