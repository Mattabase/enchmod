package team.lodestar.enchmod.common.enchanting.modifier;

import it.unimi.dsi.fastutil.floats.FloatBinaryOperator;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;

import java.util.function.BiPredicate;

public enum ComparisonType implements StringRepresentable {
    EQUAL("equal", Float::equals);

    private final String name;
    private final BiPredicate<Float, Float> condition;

    public static final EnumCodec<ComparisonType> CODEC = StringRepresentable.fromEnum(ComparisonType::values);

    public static final StreamCodec<FriendlyByteBuf, ComparisonType> STREAM_CODEC = NeoForgeStreamCodecs.enumCodec(ComparisonType.class);

    ComparisonType(String name, BiPredicate<Float, Float> condition) {
        this.name = name;
        this.condition = condition;
    }

    public boolean apply(float a, float b) {
        return condition.test(a, b);
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
