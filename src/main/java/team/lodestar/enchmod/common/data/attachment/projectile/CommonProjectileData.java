package team.lodestar.enchmod.common.data.attachment.projectile;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import team.lodestar.enchmod.common.data.attachment.AbstractProjectileData;
import team.lodestar.enchmod.common.data.attachment.ProjectileDataType;

import java.util.List;

public class CommonProjectileData extends AbstractProjectileData {
    public static final Codec<CommonProjectileData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            ProjectileDataType.CODEC.listOf().fieldOf("data").forGetter(c -> c.dataTypes),
            Codec.DOUBLE.fieldOf("growthDistance").forGetter(c -> c.growthDistance),
            Codec.INT.fieldOf("growthCounter").forGetter(c -> c.growthCounter),
            Codec.DOUBLE.fieldOf("bubbleTrailDistance").forGetter(c -> c.bubbleTrailDistance),
            Codec.INT.fieldOf("bubbleTrailCounter").forGetter(c -> c.bubbleTrailCounter),
            Codec.INT.fieldOf("ricochetCounter").forGetter(c -> c.ricochetCounter)
            ).apply(obj, CommonProjectileData::new));

    public static final StreamCodec<ByteBuf, CommonProjectileData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    public ProjectileDataType gravity = addDataType("gravity", 1.0f);

    public ProjectileDataType growthDamageGain = addDataType("growthDamageGain", 0.0f);
    public ProjectileDataType growthGainInterval = addDataType("growthGainInterval", 0.0f);
    public ProjectileDataType growthGainLimit = addDataType("growthGainLimit", 0.0f);

    public ProjectileDataType bubbleTrailInterval = addDataType("bubbleTrailInterval", 0.0f);
    public ProjectileDataType bubbleTrailBubbleDamage = addDataType("bubbleTrailBubbleDamage", 0.0f);
    public ProjectileDataType bubbleTrailBubbleDuration = addDataType("bubbleTrailBubbleDuration", 0.0f);
    public ProjectileDataType bubbleTrailBubbleLimit = addDataType("bubbleTrailBubbleLimit", 0.0f);

    public ProjectileDataType ricochetDamageGain = addDataType("ricochetDamageGain", 0.0f);
    public ProjectileDataType ricochetLimit = addDataType("ricochetLimit", 0.0f);

    public double growthDistance;
    public int growthCounter;

    public double bubbleTrailDistance;
    public int bubbleTrailCounter;

    public int ricochetCounter;

    public CommonProjectileData() {
    }

    public CommonProjectileData(List<ProjectileDataType> dataTypes,
                                double growthDistance, int growthCounter,
                                double bubbleTrailDistance, int bubbleTrailCounter,
                                int ricochetCounter) {
        super(dataTypes);
        this.growthDistance = growthDistance;
        this.growthCounter = growthCounter;
        this.bubbleTrailDistance = bubbleTrailDistance;
        this.bubbleTrailCounter = bubbleTrailCounter;
        this.ricochetCounter = ricochetCounter;
    }

    public void setBubbleTrail(float bubbleTrailInterval, float bubbleTrailBubbleDamage, float bubbleTrailBubbleDuration, int bubbleTrailBubbleLimit) {
        this.bubbleTrailInterval.setValue(bubbleTrailInterval);
        this.bubbleTrailBubbleDamage.setValue(bubbleTrailBubbleDamage);
        this.bubbleTrailBubbleDuration.setDuration(bubbleTrailBubbleDuration);
        this.bubbleTrailBubbleLimit.setValue(bubbleTrailBubbleLimit);
    }

    public void increaseGrowthCounter() {
        growthCounter++;
    }

    public void increaseBubbleTrailCounter() {
        bubbleTrailCounter++;
    }

    public void incrementRicochetCounter() {
        ricochetCounter++;
    }

    public boolean canRicochet() {
        return ricochetCounter < (int) ricochetLimit.getValue();
    }

    public float getRicochetFactor() {
        return (float) ricochetCounter / ricochetLimit.getValue();
    }
}
