package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;
import io.netty.buffer.*;
import net.minecraft.network.codec.*;
import net.minecraft.util.Mth;

import java.util.*;

public class ProjectileDataType {

    public static final Codec<ProjectileDataType> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.STRING.fieldOf("type").forGetter(ProjectileDataType::getType),
            Codec.FLOAT.fieldOf("value").forGetter(ProjectileDataType::getValue),
            Codec.BOOL.fieldOf("isDirty").forGetter(ProjectileDataType::isDirty)
    ).apply(obj, ProjectileDataType::new));

    public static final Codec<List<ProjectileDataType>> LIST_CODEC = CODEC.listOf();

    public static final StreamCodec<ByteBuf, List<ProjectileDataType>> LIST_STREAM_CODEC = ByteBufCodecs.fromCodec(LIST_CODEC);

    private final String type;
    private float value;
    private boolean isDirty;

    public ProjectileDataType(String type, float value, boolean isDirty) {
        this.type = type;
        this.value = value;
        this.isDirty = isDirty;
    }

    public ProjectileDataType(String type, float value) {
        this.type = type;
        this.value = value;
    }

    public ProjectileDataType(ProjectileDataType other) {
        this(other.getType(), other.getValue());
    }

    public String getType() {
        return type;
    }

    public int asDuration() {
        return Mth.floor(value * 20);
    }

    public int asInteger() {
        return Mth.floor(value);
    }

    public float getValue() {
        return value;
    }

    public void multiplyValue(float factor) {
        setValue(this.value * factor);
    }

    public void setDuration(float value) {
        setValue(value * 20);
    }

    public void setValue(float value) {
        this.value = value;
        this.isDirty = true;
    }

    public boolean isDirty() {
        return isDirty;
    }
}