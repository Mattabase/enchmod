package team.lodestar.enchmod.common.data.attachment.projectile.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public class BubbleArrowData {

    public static final Codec<BubbleArrowData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            Codec.INT.fieldOf("count").forGetter(c -> c.count),
            Codec.FLOAT.fieldOf("damage").forGetter(c -> c.damage),
            Codec.INT.fieldOf("lifetime").forGetter(c -> c.lifetime),
            Codec.INT.fieldOf("bubbleTimer").forGetter(c -> c.bubbleTimer),
            Codec.INT.fieldOf("spawnedBubbles").forGetter(c -> c.spawnedBubbles)
    ).apply(obj, BubbleArrowData::new));

    public final int count;
    public final float damage;
    public final int lifetime;
    public int bubbleTimer;
    public int spawnedBubbles;

    public BubbleArrowData(int count, float damage, int lifetime, int bubbleTimer, int spawnedBubbles) {
        this.count = count;
        this.damage = damage;
        this.lifetime = lifetime;
        this.bubbleTimer = bubbleTimer;
        this.spawnedBubbles = spawnedBubbles;
    }
    public BubbleArrowData(int count, float damage, int lifetime) {
        this(count, damage, lifetime, 0, 0);
    }
}
