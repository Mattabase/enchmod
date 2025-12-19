package team.lodestar.enchmod.common.data.attachment.projectile;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public class VisualArrowProjectileData {
    public static final Codec<VisualArrowProjectileData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.BOOL.optionalFieldOf("isHeavy", false).forGetter(c -> c.isHeavy),
            Codec.BOOL.optionalFieldOf("isNailing", false).forGetter(c -> c.isNailing),
            Codec.BOOL.optionalFieldOf("isSplintering", false).forGetter(c -> c.isSplintering),
            Codec.BOOL.optionalFieldOf("isBubble", false).forGetter(c -> c.isBubble),
            Codec.BOOL.optionalFieldOf("isAcid", false).forGetter(c -> c.isAcid),
            Codec.BOOL.optionalFieldOf("isBomb", false).forGetter(c -> c.isBomb),
            Codec.LONG.optionalFieldOf("bombDetonationTimestamp", 0L).forGetter(c -> c.bombDetonationTimestamp)
    ).apply(obj, VisualArrowProjectileData::new));

    public static final StreamCodec<ByteBuf, VisualArrowProjectileData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    public boolean isHeavy;
    public boolean isNailing;
    public boolean isSplintering;

    public boolean isBubble;
    public boolean isAcid;
    public boolean isBomb;

    public long bombDetonationTimestamp;

    public VisualArrowProjectileData() {
    }

    public VisualArrowProjectileData(boolean isHeavy, boolean isNailing, boolean isSplintering, boolean isBubble, boolean isAcid, boolean isBomb, long bombDetonationTimestamp) {
        this.isHeavy = isHeavy;
        this.isNailing = isNailing;
        this.isSplintering = isSplintering;
        this.isBubble = isBubble;
        this.isAcid = isAcid;
        this.isBomb = isBomb;
        this.bombDetonationTimestamp = bombDetonationTimestamp;
    }

    public VisualArrowProjectileData copy() {
        return new VisualArrowProjectileData(isHeavy, isNailing, isSplintering, isBubble, isAcid, isBomb, bombDetonationTimestamp);
    }

    public void setHeavy() {
        isHeavy = true;
    }

    public void setNailing() {
        isNailing = true;
    }

    public void setBubble() {
        isBubble = true;
    }

    public void removeBubble() {
        isBubble = false;
    }

    public void setAcid() {
        isAcid = true;
    }

    public void setBomb(long bombDetonationTimestamp) {
        isBomb = true;
        this.bombDetonationTimestamp = bombDetonationTimestamp;
    }

    public void removeBomb() {
        isBomb = false;
        this.bombDetonationTimestamp = 0;
    }
}
