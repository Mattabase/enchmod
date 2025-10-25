package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public class WhirlwindData {
    public static final Codec<WhirlwindData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.INT.fieldOf("charges").forGetter(c -> c.charges),
            Codec.BOOL.fieldOf("isReady").forGetter(c -> c.isReady)
    ).apply(obj, WhirlwindData::new));

    public static final StreamCodec<ByteBuf, WhirlwindData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private int charges;
    private boolean isReady;
    public WhirlwindData() {
    }

    public WhirlwindData(int charges, boolean isReady) {
        this.charges = charges;
        this.isReady = isReady;
    }

    public void incrementCharges(int hitThreshold) {
        if (isReady) {
            return;
        }
        if (charges++ >= hitThreshold-1) {
            charges = 0;
            isReady = true;
        }
    }

    public boolean consumeWhirlwindCharges() {
        if (isReady) {
            isReady = false;
            return true;
        }
        return false;
    }
}
