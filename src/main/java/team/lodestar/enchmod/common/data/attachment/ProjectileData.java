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
import team.lodestar.enchmod.common.network.payloads.SyncProjectileData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

import java.util.ArrayList;
import java.util.List;

public class ProjectileData {
    public static final Codec<ProjectileData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            ProjectileDataType.CODEC.listOf().fieldOf("data").forGetter(c -> c.dataTypes),
            Codec.INT.fieldOf("ricochetCounter").forGetter(c -> c.ricochetCounter),
            Codec.DOUBLE.fieldOf("growthDistance").forGetter(c -> c.growthDistance),
            Codec.INT.fieldOf("growthCounter").forGetter(c -> c.growthCounter),
            Codec.INT.fieldOf("bubbleCounter").forGetter(c -> c.bubbleCounter),
            Codec.INT.fieldOf("bubbleTimer").forGetter(c -> c.bubbleTimer),
            Codec.INT.fieldOf("bombTimer").forGetter(c -> c.bombTimer),
            Codec.BOOL.fieldOf("isHeavy").forGetter(c -> c.isHeavy),
            Codec.BOOL.fieldOf("isNailing").forGetter(c -> c.isNailing),
            Codec.BOOL.fieldOf("isBubble").forGetter(c -> c.isBubble),
            Codec.BOOL.fieldOf("isBomb").forGetter(c -> c.isBomb)
    ).apply(obj, ProjectileData::new));

    public static final StreamCodec<ByteBuf, ProjectileData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private List<ProjectileDataType> dataTypes = new ArrayList<>();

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

    public ProjectileDataType bombCountdown = addDataType("bombCountdown", 0.0f);
    public ProjectileDataType bombDamage = addDataType("bombDamage", 0.0f);

    public int ricochetCounter;

    public double growthDistance;
    public int growthCounter;

    public int bubbleCounter;
    public int bubbleTimer;

    public int bombTimer;

    public boolean isHeavy;
    public boolean isNailing;
    public boolean isBubble;
    public boolean isBomb;


    public boolean isDirty;

    public ProjectileData() {
    }

    public ProjectileData(List<ProjectileDataType> dataTypes,
                          int ricochetCounter,
                          double growthDistance, int growthCounter,
                          int bubbleCounter, int bubbleTimer,
                          int bombTimer,
                          boolean isHeavy, boolean isNailing,
                          boolean isBubble, boolean isBomb) {
        syncDataTypes(dataTypes);
        this.dataTypes = dataTypes;
        this.ricochetCounter = ricochetCounter;
        this.growthDistance = growthDistance;
        this.growthCounter = growthCounter;
        this.bubbleCounter = bubbleCounter;
        this.bubbleTimer = bubbleTimer;
        this.bombTimer = bombTimer;
        this.isHeavy = isHeavy;
        this.isNailing = isNailing;
        this.isBubble = isBubble;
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
        markDirty();
    }

    public void incrementBubbleTimer() {
        bubbleTimer++;
    }

    public void setHeavy() {
        isHeavy = true;
        markDirty();
    }

    public void setNailing() {
        isNailing = true;
        markDirty();
    }

    @SuppressWarnings("UnstableApiUsage")
    public static void sync(Entity entity, PacketAndPayloadAcceptor<ClientGamePacketListener> acceptor) {
        if (!(entity instanceof AbstractArrow arrow)) return;
        if (!arrow.hasData(ModAttachmentTypes.PROJECTILE_DATA)) return;

        var data = arrow.getData(ModAttachmentTypes.PROJECTILE_DATA);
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

    private void syncDataTypes(List<ProjectileDataType> inbound) {
        for (ProjectileDataType type : dataTypes) {
            for (ProjectileDataType inboundType : inbound) {
                if (type.getType().equals(inboundType.getType())) {
                    type.setValue(inboundType.getValue());
                }
            }
        }
    }
    private ProjectileDataType addDataType(String name, float defaultValue) {
        var data = new ProjectileDataType(name, defaultValue);
        dataTypes.add(data);
        return data;
    }

    public void markDirty() {
        isDirty = true;
    }
}
