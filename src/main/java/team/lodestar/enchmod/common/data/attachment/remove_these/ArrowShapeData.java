package team.lodestar.enchmod.common.data.attachment.remove_these;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;
import io.netty.buffer.*;
import net.minecraft.network.codec.*;

public class ArrowShapeData {
    public static final Codec<ArrowShapeData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.BOOL.fieldOf("isHeavy").forGetter(c -> c.isHeavy),
            Codec.BOOL.fieldOf("isBallista").forGetter(c -> c.isBallista)
    ).apply(obj, ArrowShapeData::new));

    public static final StreamCodec<ByteBuf, ArrowShapeData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private boolean isHeavy;
    private boolean isBallista;

    public ArrowShapeData() {

    }

    public ArrowShapeData(boolean isHeavy, boolean isBallista) {
        this.isHeavy = isHeavy;
        this.isBallista = isBallista;
    }
}
