package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;

public class HeadStomperData {
    public static final Codec<HeadStomperData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.FLOAT.fieldOf("squish").forGetter(c -> c.squish)
    ).apply(obj, HeadStomperData::new));

    public static final StreamCodec<ByteBuf, HeadStomperData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    public float oldSquish;
    public float squish;
    public int timer;

    public HeadStomperData() {
        this(0.5f);
    }

    public HeadStomperData(float squish) {
        this.squish = squish;
        this.oldSquish = 1.0f;
        timer = 0;
    }

    public boolean updateSquish() {
        oldSquish = squish;
        squish = Mth.lerp(0.2f, squish, 1.0f);
        return Mth.abs(1f - squish) < 0.01f;
    }

    public void updateTimer() {
        timer++;
        squish = Mth.lerp(0.2f, squish, 1.0f);
    }

    public float getSquish(float partialTicks) {
        return Mth.lerp(partialTicks, oldSquish, squish);
    }
}
