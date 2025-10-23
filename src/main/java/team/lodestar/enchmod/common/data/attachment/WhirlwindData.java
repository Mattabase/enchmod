package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public class WhirlwindData {
    public static final Codec<WhirlwindData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.INT.fieldOf("charges").forGetter(c -> c.charges)
    ).apply(obj, WhirlwindData::new));

    public static final StreamCodec<ByteBuf, WhirlwindData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private int charges;

    public WhirlwindData() {
    }

    public WhirlwindData(int charges) {
        this.charges = charges;
    }

    public boolean incrementCharges() {
        this.charges++;
        if (this.charges >= 3) {
            this.charges = 0;
            return true;
        }
        return false;
    }
}
