package team.lodestar.enchmod.common.data.attachment.projectile.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public class GrowthProjectileData {

    public static final Codec<GrowthProjectileData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.FLOAT.fieldOf("damage").forGetter(c -> c.damage),
            Codec.FLOAT.fieldOf("interval").forGetter(c -> c.interval),
            Codec.INT.fieldOf("limit").forGetter(c -> c.limit),
            Codec.DOUBLE.fieldOf("coveredDistance").forGetter(c -> c.coveredDistance),
            Codec.INT.fieldOf("growthStacks").forGetter(c -> c.growthStacks)
    ).apply(obj, GrowthProjectileData::new));

    public final float damage;
    public final float interval;
    public final int limit;

    public double coveredDistance;
    public int growthStacks;

    public GrowthProjectileData(float damage, float interval, int limit,
                                double coveredDistance, int growthStacks) {
        this.damage = damage;
        this.interval = interval;
        this.limit = limit;
        this.coveredDistance = coveredDistance;
        this.growthStacks = growthStacks;
    }

    public GrowthProjectileData(float damage, float interval, int limit) {
        this(damage, interval, limit, 0.0D, 0);
    }
}