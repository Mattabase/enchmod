package team.lodestar.enchmod.common.data.attachment.projectile;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import team.lodestar.enchmod.common.data.attachment.projectile.data.BubbleTrailProjectileData;
import team.lodestar.enchmod.common.data.attachment.projectile.data.GrowthProjectileData;
import team.lodestar.enchmod.common.data.attachment.projectile.data.RicochetProjectileData;

import java.util.Optional;

public class CommonProjectileData {
    public static final Codec<CommonProjectileData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            GrowthProjectileData.CODEC.optionalFieldOf("growthData").forGetter(c -> Optional.ofNullable(c.growthData)),
            BubbleTrailProjectileData.CODEC.optionalFieldOf("bubbleTrailData").forGetter(c -> Optional.ofNullable(c.bubbleTrailData)),
            RicochetProjectileData.CODEC.optionalFieldOf("ricochetData").forGetter(c -> Optional.ofNullable(c.ricochetData)),
            Codec.FLOAT.optionalFieldOf("gravity", 1f).forGetter(c -> c.gravity)
            ).apply(obj, CommonProjectileData::new));

    public static final StreamCodec<ByteBuf, CommonProjectileData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    public GrowthProjectileData growthData;
    public BubbleTrailProjectileData bubbleTrailData;
    public RicochetProjectileData ricochetData;

    public float gravity = 1.0f;

    public CommonProjectileData() {
    }

    @SuppressWarnings("OptionalUsedAsFieldOrParameterType")
    public CommonProjectileData(Optional<GrowthProjectileData> growthData,
                                Optional<BubbleTrailProjectileData> bubbleTrailData,
                                Optional<RicochetProjectileData> ricochetData,
                                float gravity) {
        this.growthData = growthData.orElse(null);
        this.bubbleTrailData = bubbleTrailData.orElse(null);
        this.ricochetData = ricochetData.orElse(null);
        this.gravity = gravity;
    }

    public void setGrowth(float damage, float interval, float limit) {
        this.growthData = new GrowthProjectileData(damage, interval, Mth.floor(limit));
    }

    public void setBubbleTrail(float damage, float interval, float lifetime, float limit) {
        this.bubbleTrailData = new BubbleTrailProjectileData(damage, interval, Mth.floor(lifetime*20), Mth.floor(limit));
    }

    public void setRicochet(float damage, float limit) {
        this.ricochetData = new RicochetProjectileData(damage, Mth.floor(limit));
    }
}
