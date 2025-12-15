package team.lodestar.enchmod.common.data.attachment.projectile;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.Vec2;
import team.lodestar.enchmod.common.data.attachment.AbstractProjectileData;
import team.lodestar.enchmod.common.data.attachment.ProjectileDataType;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class VisualArrowProjectileData {
    public static final Codec<VisualArrowProjectileData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.BOOL.fieldOf("isHeavy").forGetter(c -> c.isHeavy),
            Codec.BOOL.fieldOf("isNailing").forGetter(c -> c.isNailing),
            Codec.BOOL.fieldOf("isSplintering").forGetter(c -> c.isSplintering),
            Codec.BOOL.fieldOf("isBubble").forGetter(c -> c.isBubble),
            Codec.BOOL.fieldOf("isAcid").forGetter(c -> c.isAcid),
            Codec.BOOL.fieldOf("isBomb").forGetter(c -> c.isBomb),
            Codec.LONG.fieldOf("bombDetonationTimestamp").forGetter(c -> c.bombDetonationTimestamp)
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
