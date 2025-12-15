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

public class ArrowProjectileData extends AbstractProjectileData {
    public static final Codec<ArrowProjectileData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            ProjectileDataType.CODEC.listOf().fieldOf("data").forGetter(c -> c.dataTypes),
            VisualArrowProjectileData.CODEC.optionalFieldOf("visualData", new VisualArrowProjectileData()).forGetter(c -> c.visualData),
            Codec.INT.optionalFieldOf("bubbleCounter", 0).forGetter(c -> c.bubbleCounter),
            Codec.INT.optionalFieldOf("bubbleTimer", 0).forGetter(c -> c.bubbleTimer),
            Codec.INT.optionalFieldOf("bombTimer", 0).forGetter(c -> c.bombTimer),
            Codec.DOUBLE.optionalFieldOf("acidRainDistance", 0.0).forGetter(c -> c.acidRainDistance),
            Codec.INT.optionalFieldOf("acidRainCounter", 0).forGetter(c -> c.acidRainCounter)
    ).apply(obj, ArrowProjectileData::new));

    public static final StreamCodec<ByteBuf, ArrowProjectileData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    public ProjectileDataType bombDetonationCountdown = addDataType("bombDetonationCountdown", 0.0f);
    public ProjectileDataType bombDetonationDamage = addDataType("bombDetonationDamage", 0.0f);
    public ProjectileDataType bombDetonationRadius = addDataType("bombDetonationRadius", 0.0f);

    public ProjectileDataType bubbleCount = addDataType("bubbleCount", 0.0f);
    public ProjectileDataType bubbleDamage = addDataType("bubbleDamage", 0.0f);
    public ProjectileDataType bubbleDuration = addDataType("bubbleDuration", 0.0f);

    public ProjectileDataType acidLimit = addDataType("acidLimit", 0.0f);
    public ProjectileDataType acidDuration = addDataType("acidDuration", 0.0f);

    public ProjectileDataType nailingCarryDuration = addDataType("nailingCarryDuration", 0.0f);
    public ProjectileDataType nailingPinDuration = addDataType("nailingPinDuration", 0.0f);

    public VisualArrowProjectileData visualData = new VisualArrowProjectileData();

    public int bombTimer;

    public int bubbleCounter;
    public int bubbleTimer;

    public double acidRainDistance;
    public int acidRainCounter;
    public Set<Vec2> acidCoveredArea;

    public ArrowProjectileData() {
    }

    public ArrowProjectileData(List<ProjectileDataType> dataTypes, VisualArrowProjectileData visualData,
                               int bombTimer,
                               int bubbleCounter, int bubbleTimer,
                               double acidRainDistance, int acidRainCounter) {
        super(dataTypes);
        this.visualData = visualData;
        this.bombTimer = bombTimer;
        this.bubbleCounter = bubbleCounter;
        this.bubbleTimer = bubbleTimer;
        this.acidRainDistance = acidRainDistance;
        this.acidRainCounter = acidRainCounter;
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
        visualData.setHeavy();
    }

    public void setNailing() {
        visualData.setNailing();
    }

    public void setBubble(float bubbleCount, float bubbleDamage, float bubbleLifetime) {
        this.bubbleCount.setValue(bubbleCount);
        this.bubbleDamage.setValue(bubbleDamage);
        this.bubbleDuration.setDuration(bubbleLifetime);
        visualData.setBubble();
    }

    public void setAcid(float acidLimit, float acidDuration) {
        this.acidLimit.setValue(acidLimit);
        this.acidDuration.setDuration(acidDuration);
        visualData.setAcid();
    }

    public void setBomb(AbstractArrow arrow, float bombDetonationCountdown, float bombDetonationDamage, float bombDetonationRadius) {
        this.bombDetonationCountdown.setDuration(bombDetonationCountdown);
        this.bombDetonationDamage.setValue(bombDetonationDamage);
        this.bombDetonationRadius.setValue(bombDetonationRadius);
        visualData.setBomb(arrow.level().getGameTime() + this.bombDetonationCountdown.floor());
    }

    public void removeBomb() {
        bombTimer = -1;
        bombDetonationCountdown.clear();
        bombDetonationDamage.clear();
        bombDetonationRadius.clear();
        visualData.removeBomb();
    }
}