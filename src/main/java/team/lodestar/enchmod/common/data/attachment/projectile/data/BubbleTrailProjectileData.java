package team.lodestar.enchmod.common.data.attachment.projectile.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public class BubbleTrailProjectileData {

    public static final Codec<BubbleTrailProjectileData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.FLOAT.fieldOf("damage").forGetter(c -> c.damage),
            Codec.FLOAT.fieldOf("interval").forGetter(c -> c.interval),
            Codec.INT.fieldOf("lifetime").forGetter(c -> c.lifetime),
            Codec.FLOAT.fieldOf("limit").forGetter(c -> c.limit),
            Codec.DOUBLE.fieldOf("coveredDistance").forGetter(c -> c.coveredDistance),
            Codec.INT.fieldOf("spawnedBubbles").forGetter(c -> c.spawnedBubbles)
    ).apply(obj, BubbleTrailProjectileData::new));

    public final float damage;
    public final float interval;
    public final int lifetime;
    public final float limit;

    public double coveredDistance;
    public int spawnedBubbles;

    public BubbleTrailProjectileData(float damage, float interval, int lifetime, float limit,
                                     double coveredDistance, int spawnedBubbles) {
        this.damage = damage;
        this.interval = interval;
        this.lifetime = lifetime;
        this.limit = limit;
        this.coveredDistance = coveredDistance;
        this.spawnedBubbles = spawnedBubbles;
    }

    public BubbleTrailProjectileData(float damage, float interval, int lifetime, float limit) {
        this(damage, interval, lifetime, limit, 0.0D, 0);
    }
}