package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public class OverdrawData {

    public static final Codec<OverdrawData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.FLOAT.fieldOf("overdraw").forGetter(c -> c.overdraw)
    ).apply(obj, OverdrawData::new));

    public static final StreamCodec<ByteBuf, OverdrawData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private float overdraw;

    public OverdrawData() {
    }

    public OverdrawData(float overdraw) {
        this.overdraw = overdraw;
    }

    public void increment(float drawSpeed) {
        overdraw += drawSpeed;
    }

    public float getOverdraw() {
        return overdraw;
    }


}
