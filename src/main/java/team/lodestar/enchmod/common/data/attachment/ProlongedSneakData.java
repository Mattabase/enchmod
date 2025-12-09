package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public class ProlongedSneakData {

    public static final Codec<ProlongedSneakData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.INT.fieldOf("sneakTime").forGetter(c -> c.sneakTime)
    ).apply(obj, ProlongedSneakData::new));

    public static final StreamCodec<ByteBuf, ProlongedSneakData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private int sneakTime;

    public ProlongedSneakData() {
    }

    public ProlongedSneakData(int sneakTime) {
        this.sneakTime = sneakTime;
    }

    public void increment() {
        sneakTime ++;
    }

    public void reset() {
        sneakTime = 0;
    }

    public int getSneakTime() {
        return sneakTime;
    }


}
