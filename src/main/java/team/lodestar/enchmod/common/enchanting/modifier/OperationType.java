package team.lodestar.enchmod.common.enchanting.modifier;

import it.unimi.dsi.fastutil.floats.FloatBinaryOperator;
import net.minecraft.util.StringRepresentable;

public enum OperationType implements StringRepresentable {
    ADD("add", (a, b) -> a + b),
    SUBTRACT("subtract", (a, b) -> a - b),
    MULTIPLY("multiply", (a, b) -> a * b),
    DIVIDE("divide", (a, b) -> a / b);

    private final String name;
    private final FloatBinaryOperator operation;

    OperationType(String name, FloatBinaryOperator operation) {
        this.name = name;
        this.operation = operation;
    }

    public float apply(float a, float b) {
        return operation.apply(a, b);
    }

    public static final EnumCodec<OperationType> CODEC = StringRepresentable.fromEnum(OperationType::values);


    @Override
    public String getSerializedName() {
        return name;
    }
}
