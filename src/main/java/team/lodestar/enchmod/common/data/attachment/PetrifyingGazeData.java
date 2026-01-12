package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public class PetrifyingGazeData {
    public static final Codec<PetrifyingGazeData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.BOOL.fieldOf("watched").forGetter(c -> c.watched)
    ).apply(obj, PetrifyingGazeData::new));

    public static final StreamCodec<ByteBuf, PetrifyingGazeData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private boolean watched;

    public PetrifyingGazeData() {
    }

    public PetrifyingGazeData(boolean watched) {
        this.watched = watched;
    }

    public boolean isWatched() {
        return watched;
    }
}
