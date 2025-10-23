package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public class SomersaultData {
    public static final Codec<SomersaultData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.INT.fieldOf("airtime").forGetter(c -> c.airtime)
    ).apply(obj, SomersaultData::new));

    public static final StreamCodec<ByteBuf, SomersaultData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private int airtime = 0;

    public SomersaultData() {
    }

    public SomersaultData(int airtime) {
        this.airtime = airtime;
    }

    public void incrementAirtime() {
        airtime++;
    }

    public int getAirtime() {
        return airtime;
    }
}
