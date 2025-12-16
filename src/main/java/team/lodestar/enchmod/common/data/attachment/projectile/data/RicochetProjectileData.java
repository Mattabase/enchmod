package team.lodestar.enchmod.common.data.attachment.projectile.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public class RicochetProjectileData {

    public static final Codec<RicochetProjectileData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.FLOAT.fieldOf("damage").forGetter(c -> c.damage),
            Codec.INT.fieldOf("limit").forGetter(c -> c.limit),
            Codec.INT.fieldOf("bounces").forGetter(c -> c.bounces)
    ).apply(obj, RicochetProjectileData::new));

    public final float damage;
    public final int limit;

    public int bounces;

    public RicochetProjectileData(float damage, int limit, int bounces) {
        this.damage = damage;
        this.limit = limit;
        this.bounces = bounces;
    }

    public RicochetProjectileData(float damage, int limit) {
        this(damage, limit, 0);
    }

    public boolean canRicochet() {
        return bounces < limit;
    }
}