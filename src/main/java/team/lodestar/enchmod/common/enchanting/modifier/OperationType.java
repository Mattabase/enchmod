package team.lodestar.enchmod.common.enchanting.modifier;

import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.floats.FloatBinaryOperator;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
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

    public static final StreamCodec<ByteBuf, OperationType> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    @Override
    public String getSerializedName() {
        return name;
    }
}
