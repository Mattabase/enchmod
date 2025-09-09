package team.lodestar.enchmod.common.data.attachment.projectile;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public class ArrowGravityData {
    public static final Codec<ArrowGravityData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.FLOAT.fieldOf("multiplier").forGetter(c -> c.multiplier)
    ).apply(obj, ArrowGravityData::new));

    public static final StreamCodec<ByteBuf, ArrowGravityData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private float multiplier = 1.0f;
    private boolean isDirty;

    public ArrowGravityData() {

    }

    public ArrowGravityData(float multiplier) {
        this.multiplier = multiplier;
    }

    public void addMultiplier(float multiplier) {
        this.multiplier *= multiplier;
        this.isDirty = true;
    }

    public float getMultiplier() {
        return multiplier;
    }

    public boolean isDirty() {
        return isDirty;
    }

    public void setDirty(boolean dirty) {
        isDirty = dirty;
    }
}
