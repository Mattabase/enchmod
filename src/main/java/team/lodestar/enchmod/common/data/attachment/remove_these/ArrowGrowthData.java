package team.lodestar.enchmod.common.data.attachment.remove_these;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;
import io.netty.buffer.*;
import net.minecraft.network.codec.*;

public class ArrowGrowthData {
    public static final Codec<ArrowGrowthData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.FLOAT.fieldOf("multiplier").forGetter(c -> c.growth)
    ).apply(obj, ArrowGrowthData::new));

    public static final StreamCodec<ByteBuf, ArrowGrowthData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private float growth = 1.0f;
    private boolean isDirty;

    public ArrowGrowthData() {

    }

    public ArrowGrowthData(float growth) {
        this.growth = growth;
    }

    public void addMultiplier(float multiplier) {
        this.growth *= multiplier;
        this.isDirty = true;
    }

    public float getGrowth() {
        return growth;
    }

    public boolean isDirty() {
        return isDirty;
    }

    public void setDirty(boolean dirty) {
        isDirty = dirty;
    }
}
