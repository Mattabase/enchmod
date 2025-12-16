package team.lodestar.enchmod.common.data.attachment.projectile.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public class BombArrowData {

    public static final Codec<BombArrowData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.INT.fieldOf("delay").forGetter(c -> c.delay),
            Codec.FLOAT.fieldOf("damage").forGetter(c -> c.damage),
            Codec.FLOAT.fieldOf("radius").forGetter(c -> c.radius),
            Codec.INT.fieldOf("bombTimer").forGetter(c -> c.bombTimer)
    ).apply(obj, BombArrowData::new));

    public final int delay;
    public final float damage;
    public final float radius;
    public int bombTimer;

    public BombArrowData(int delay, float damage, float radius, int bombTimer) {
        this.delay = delay;
        this.damage = damage;
        this.radius = radius;
        this.bombTimer = bombTimer;
    }
    public BombArrowData(int delay, float damage, float radius) {
        this(delay, damage, radius, 0);
    }
}
