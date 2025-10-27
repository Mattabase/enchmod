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
            Codec.INT.fieldOf("ricochetCounter").forGetter(c -> c.ricochetCounter),
            Codec.DOUBLE.fieldOf("growthDistance").forGetter(c -> c.growthDistance),
            Codec.INT.fieldOf("growthCounter").forGetter(c -> c.growthCounter)
    ).apply(obj, CommonProjectileData::new));

    public static final StreamCodec<ByteBuf, CommonProjectileData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    public ProjectileDataType gravity = addDataType("gravity", 1.0f);

    public ProjectileDataType growthDamageGain = addDataType("growthDamageGain", 0.0f);
    public ProjectileDataType growthGainInterval = addDataType("growthGainInterval", 0.0f);
    public ProjectileDataType growthGainLimit = addDataType("growthGainLimit", 0.0f);

    public ProjectileDataType ricochetDamageGain = addDataType("ricochetDamageGain", 0.0f);
    public ProjectileDataType ricochetLimit = addDataType("ricochetLimit", 0.0f);

    public int ricochetCounter;

    public double growthDistance;
    public int growthCounter;

    public CommonProjectileData() {
    }

    public CommonProjectileData(List<ProjectileDataType> dataTypes,
                                int ricochetCounter,
                                double growthDistance, int growthCounter) {
        super(dataTypes);
        this.ricochetCounter = ricochetCounter;
        this.growthDistance = growthDistance;
        this.growthCounter = growthCounter;
    }

    public boolean canRicochet() {
        return ricochetCounter < (int) ricochetLimit.getValue();
    }

    public float getRicochetFactor() {
        return (float) ricochetCounter / ricochetLimit.getValue();
    }

    public void incrementRicochetCounter() {
        ricochetCounter++;
    }

    public void increaseGrowthCounter() {
        growthCounter++;
    }
}
