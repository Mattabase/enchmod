package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public class PullHopData {

    public static final Codec<PullHopData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.INT.fieldOf("availableHops").forGetter(c -> c.availableHops)
    ).apply(obj, PullHopData::new));

    public static final StreamCodec<ByteBuf, PullHopData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private int availableHops;

    public PullHopData() {
    }

    public PullHopData(int availableHops) {
        this.availableHops = availableHops;
    }

    public boolean tryHop() {
        if (availableHops > 0) {
            availableHops--;
            return true;
        }
        return false;
    }

    public void reset(int availableHops) {
        this.availableHops = availableHops;
    }
}
