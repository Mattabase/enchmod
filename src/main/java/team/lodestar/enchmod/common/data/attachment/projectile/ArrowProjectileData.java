package team.lodestar.enchmod.common.data.attachment.projectile;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.phys.Vec2;
import team.lodestar.enchmod.common.data.attachment.AbstractProjectileData;
import team.lodestar.enchmod.common.data.attachment.ProjectileDataType;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ArrowProjectileData extends AbstractProjectileData {
    public static final Codec<ArrowProjectileData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            ProjectileDataType.CODEC.listOf().fieldOf("data").forGetter(c -> c.dataTypes),
            Codec.INT.fieldOf("bubbleCounter").forGetter(c -> c.bubbleCounter),
            Codec.INT.fieldOf("bubbleTimer").forGetter(c -> c.bubbleTimer),
            Codec.INT.fieldOf("bombTimer").forGetter(c -> c.bombTimer),
            Codec.DOUBLE.fieldOf("acidRainDistance").forGetter(c -> c.acidRainDistance),
            Codec.INT.fieldOf("acidRainCounter").forGetter(c -> c.acidRainCounter),
            Codec.BOOL.fieldOf("isHeavy").forGetter(c -> c.isHeavy),
            Codec.BOOL.fieldOf("isNailing").forGetter(c -> c.isNailing),
            Codec.BOOL.fieldOf("isSplintering").forGetter(c -> c.isSplintering),
            Codec.BOOL.fieldOf("isBubble").forGetter(c -> c.isBubble),
            Codec.BOOL.fieldOf("isAcid").forGetter(c -> c.isAcid),
            Codec.BOOL.fieldOf("isBomb").forGetter(c -> c.isBomb)
    ).apply(obj, ArrowProjectileData::new));

    public static final StreamCodec<ByteBuf, ArrowProjectileData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    public ProjectileDataType bombCountdown = addDataType("bombCountdown", 0.0f);
    public ProjectileDataType bombDamage = addDataType("bombDamage", 0.0f);

    public ProjectileDataType bubbleCount = addDataType("bubbleCount", 0.0f);
    public ProjectileDataType bubbleDamage = addDataType("bubbleDamage", 0.0f);
    public ProjectileDataType bubbleDuration = addDataType("bubbleDuration", 0.0f);

    public ProjectileDataType acidLimit = addDataType("acidLimit", 0.0f);
    public ProjectileDataType acidDuration = addDataType("acidDuration", 0.0f);

    public ProjectileDataType nailingCarryDuration = addDataType("nailingCarryDuration", 0.0f);
    public ProjectileDataType nailingPinDuration = addDataType("nailingPinDuration", 0.0f);

    public int bombTimer;

    public int bubbleCounter;
    public int bubbleTimer;

    public double acidRainDistance;
    public int acidRainCounter;
    public Set<Vec2> acidCoveredArea;

    public boolean isHeavy;
    public boolean isNailing;
    public boolean isSplintering;

    public boolean isBubble;
    public boolean isAcid;
    public boolean isBomb;

    public ArrowProjectileData() {
    }

    public ArrowProjectileData(List<ProjectileDataType> dataTypes,
                               int bombTimer,
                               int bubbleCounter, int bubbleTimer,
                               double acidRainDistance, int acidRainCounter,
                               boolean isHeavy, boolean isNailing, boolean isSplintering,
                               boolean isBubble, boolean isAcid, boolean isBomb) {
        super(dataTypes);
        this.bombTimer = bombTimer;
        this.bubbleCounter = bubbleCounter;
        this.bubbleTimer = bubbleTimer;
        this.acidRainDistance = acidRainDistance;
        this.acidRainCounter = acidRainCounter;

        this.isHeavy = isHeavy;
        this.isNailing = isNailing;
        this.isBubble = isBubble;
        this.isAcid = isAcid;
        this.isBomb = isBomb;
    }

    public void incrementBubbleCounter() {
        bubbleCounter++;
    }

    public void increaseAcidRainCounter() {
        acidRainCounter++;
    }

    public boolean checkAcid(int x, int z) {
        if (acidCoveredArea == null) {
            acidCoveredArea = new HashSet<>();
        }
        Vec2 pos = new Vec2(x, z);
        if (!acidCoveredArea.contains(pos)) {
            acidCoveredArea.add(pos);
            return true;
        }
        return false;
    }

    public void setHeavy() {
        isHeavy = true;
    }

    public void setNailing() {
        isNailing = true;
    }

    public void setBubble(float bubbleCount, float bubbleDamage, float bubbleLifetime) {
        this.bubbleCount.setValue(bubbleCount);
        this.bubbleDamage.setValue(bubbleDamage);
        this.bubbleDuration.setDuration(bubbleLifetime);
        isBubble = true;
    }

    public void setAcid(float acidLimit, float acidDuration) {
        this.acidLimit.setValue(acidLimit);
        this.acidDuration.setDuration(acidDuration);
        isAcid = true;
    }

    public void setBomb(float bombCountdown, float bombDamage) {
        this.bombCountdown.setDuration(bombCountdown);
        this.bombDamage.setValue(bombDamage);
        isBomb = true;
    }
}
