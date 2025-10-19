package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.neoforged.neoforge.network.bundle.PacketAndPayloadAcceptor;
import team.lodestar.enchmod.common.network.payloads.projectile.SyncProjectileData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

import java.util.List;

public class ArrowProjectileData extends AbstractProjectileData{
    public static final Codec<ArrowProjectileData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            ProjectileDataType.CODEC.listOf().fieldOf("data").forGetter(c -> c.dataTypes),
            Codec.INT.fieldOf("ricochetCounter").forGetter(c -> c.ricochetCounter),
            Codec.DOUBLE.fieldOf("growthDistance").forGetter(c -> c.growthDistance),
            Codec.INT.fieldOf("growthCounter").forGetter(c -> c.growthCounter),
            Codec.INT.fieldOf("bubbleCounter").forGetter(c -> c.bubbleCounter),
            Codec.INT.fieldOf("bubbleTimer").forGetter(c -> c.bubbleTimer),
            Codec.INT.fieldOf("bombTimer").forGetter(c -> c.bombTimer),
            Codec.DOUBLE.fieldOf("growthDistance").forGetter(c -> c.growthDistance),
            Codec.INT.fieldOf("growthCounter").forGetter(c -> c.growthCounter),
            Codec.BOOL.fieldOf("isHeavy").forGetter(c -> c.isHeavy),
            Codec.BOOL.fieldOf("isNailing").forGetter(c -> c.isNailing),
            Codec.BOOL.fieldOf("isBubble").forGetter(c -> c.isBubble),
            Codec.BOOL.fieldOf("isAcid").forGetter(c -> c.isAcid),
            Codec.BOOL.fieldOf("isBomb").forGetter(c -> c.isBomb)
    ).apply(obj, ArrowProjectileData::new));

    public static final StreamCodec<ByteBuf, ArrowProjectileData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    public ProjectileDataType gravity = addDataType("gravity", 1.0f);

    public ProjectileDataType growthDamageGain = addDataType("growthDamageGain", 0.0f);
    public ProjectileDataType growthGainInterval = addDataType("growthGainInterval", 0.0f);
    public ProjectileDataType growthGainLimit = addDataType("growthGainLimit", 0.0f);

    public ProjectileDataType ricochetDamageGain = addDataType("ricochetDamageGain", 0.0f);
    public ProjectileDataType ricochetLimit = addDataType("ricochetLimit", 0.0f);

    public ProjectileDataType nailingCarryDuration = addDataType("nailingCarryDuration", 0.0f);
    public ProjectileDataType nailingPinDuration = addDataType("nailingPinDuration", 0.0f);

    public ProjectileDataType bubbleCount = addDataType("bubbleCount", 0.0f);
    public ProjectileDataType bubbleDamage = addDataType("bubbleDamage", 0.0f);
    public ProjectileDataType bubbleLifetime = addDataType("bubbleLifetime", 0.0f);

    public ProjectileDataType bombCountdown = addDataType("bombCountdown", 0.0f);
    public ProjectileDataType bombDamage = addDataType("bombDamage", 0.0f);

    public ProjectileDataType acidDropletInterval = addDataType("acidDropletInterval", 0.0f);
    public ProjectileDataType acidDropletLimit = addDataType("acidDropletLimit", 0.0f);

    public int ricochetCounter;

    public double growthDistance;
    public int growthCounter;

    public int bubbleCounter;
    public int bubbleTimer;

    public int bombTimer;

    public double acidRainDistance;
    public int acidRainCounter;

    public boolean isHeavy;
    public boolean isNailing;

    public boolean isBubble;
    public boolean isAcid;
    public boolean isBomb;

    public ArrowProjectileData() {
    }

    public ArrowProjectileData(List<ProjectileDataType> dataTypes,
                               int ricochetCounter,
                               double acidRainDistance, int acidRainCounter,
                               int bubbleCounter, int bubbleTimer,
                               int bombTimer,
                               double growthDistance, int growthCounter,
                               boolean isHeavy, boolean isNailing,
                               boolean isBubble, boolean isAcid, boolean isBomb) {
        super(dataTypes);
        this.ricochetCounter = ricochetCounter;
        this.growthDistance = growthDistance;
        this.growthCounter = growthCounter;
        this.bubbleCounter = bubbleCounter;
        this.bubbleTimer = bubbleTimer;
        this.bombTimer = bombTimer;
        this.acidRainDistance = acidRainDistance;
        this.acidRainCounter = acidRainCounter;
        this.isHeavy = isHeavy;
        this.isNailing = isNailing;
        this.isBubble = isBubble;
        this.isAcid = isAcid;
        this.isBomb = isBomb;
    }

    public boolean canRicochet() {
        return ricochetCounter < (int) ricochetLimit.getValue();
    }

    public float getRicochetFactor() {
        return (float) ricochetCounter / ricochetLimit.getValue();
    }

    public void increaseGrowthCounter() {
        growthCounter++;
        markDirty();
    }

    public void incrementRicochetCounter() {
        ricochetCounter++;
        markDirty();
    }

    public void incrementBubbleCounter() {
        bubbleCounter++;
    }

    public void increaseAcidRainCounter() {
        acidRainCounter++;
        markDirty();
    }

    public void setHeavy() {
        isHeavy = true;
        markDirty();
    }

    public void setNailing() {
        isNailing = true;
        markDirty();
    }

    public void setBubble() {
        isBubble = true;
        markDirty();
    }

    public void setAcid() {
        isAcid = true;
        markDirty();
    }

    public void setBomb() {
        isBomb = true;
        markDirty();
    }

    @SuppressWarnings("UnstableApiUsage")
    public static void sync(Entity entity, PacketAndPayloadAcceptor<ClientGamePacketListener> acceptor) {
        if (!(entity instanceof AbstractArrow arrow)) return;
        if (!arrow.hasData(ModAttachmentTypes.ARROW_PROJECTILE_DATA)) return;

        var data = arrow.getData(ModAttachmentTypes.ARROW_PROJECTILE_DATA);
        var dirty = data.dataTypes.stream().filter(ProjectileDataType::isDirty).toList();
        if (dirty.isEmpty() && !data.isDirty) return;

        var payload = new SyncProjectileData.SyncProjectilePayloadData(dirty, data.ricochetCounter, data.isHeavy, data.isNailing);
        acceptor.accept(new SyncProjectileData(arrow.getId(), payload));
        data.isDirty = false;
    }

    public void sync(SyncProjectileData.SyncProjectilePayloadData payloadData) {
        syncDataTypes(payloadData.data());
        ricochetCounter = payloadData.ricochetCounter();
        isHeavy = payloadData.isHeavy();
        isNailing = payloadData.isNailing();
        isDirty = false;
    }

    public void markDirty() {
        isDirty = true;
    }
}
