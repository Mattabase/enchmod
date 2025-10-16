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

import java.util.List;

public class ProjectileData {
    public static final Codec<ProjectileData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            ProjectileDataType.CODEC.fieldOf("gravity").forGetter(c -> c.gravity),
            ProjectileDataType.CODEC.fieldOf("growthDamageGain").forGetter(c -> c.growthDamageGain),
            ProjectileDataType.CODEC.fieldOf("growthInterval").forGetter(c -> c.growthGainInterval),
            ProjectileDataType.CODEC.fieldOf("growthLimit").forGetter(c -> c.growthGainLimit),
            ProjectileDataType.CODEC.fieldOf("ricochetDamageGain").forGetter(c -> c.ricochetDamageGain),
            ProjectileDataType.CODEC.fieldOf("ricochetLimit").forGetter(c -> c.ricochetLimit),
            ProjectileDataType.CODEC.fieldOf("nailingCarryDuration").forGetter(c -> c.nailingCarryDuration),
            ProjectileDataType.CODEC.fieldOf("nailingPinDuration").forGetter(c -> c.nailingPinDuration),
            Codec.DOUBLE.fieldOf("growthDistance").forGetter(c -> c.growthDistance),
            Codec.INT.fieldOf("growthCounter").forGetter(c -> c.growthCounter),
            Codec.INT.fieldOf("ricochet_counter").forGetter(c -> c.ricochetCounter),
            Codec.BOOL.fieldOf("isHeavy").forGetter(c -> c.isHeavy),
            Codec.BOOL.fieldOf("isNailing").forGetter(c -> c.isNailing)
    ).apply(obj, ProjectileData::new));

    public static final StreamCodec<ByteBuf, ProjectileData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    public ProjectileDataType gravity = new ProjectileDataType("gravity", 1.0f);

    public ProjectileDataType growthDamageGain = new ProjectileDataType("growthDamageGain", 0.0f);
    public ProjectileDataType growthGainInterval = new ProjectileDataType("growthGainInterval", 0.0f);
    public ProjectileDataType growthGainLimit = new ProjectileDataType("growthGainLimit", 0.0f);

    public ProjectileDataType ricochetDamageGain = new ProjectileDataType("ricochetDamageGain", 0.0f);
    public ProjectileDataType ricochetLimit = new ProjectileDataType("ricochetLimit", 0.0f);

    public ProjectileDataType nailingCarryDuration = new ProjectileDataType("nailingCarryDuration", 0.0f);
    public ProjectileDataType nailingPinDuration = new ProjectileDataType("nailingPinDuration", 0.0f);


    private final List<ProjectileDataType> dataTypes;
    public int ricochetCounter;

    public double growthDistance;
    public int growthCounter;

    public boolean isHeavy;
    public boolean isNailing;
    public boolean isDirty;

    public ProjectileData() {
        dataTypes = List.of(gravity, growthDamageGain, growthGainInterval, growthGainLimit, ricochetDamageGain, ricochetLimit, nailingCarryDuration, nailingPinDuration);
    }

    public ProjectileData(ProjectileDataType gravity,
                          ProjectileDataType growthDamageGain, ProjectileDataType growthGainInterval, ProjectileDataType growthGainLimit,
                          ProjectileDataType ricochetDamageGain, ProjectileDataType ricochetLimit,
                          ProjectileDataType nailingCarryDuration, ProjectileDataType nailingPinDuration,
                          double growthDistance, int growthCounter, int ricochetCounter, boolean isHeavy, boolean isNailing) {
        this.gravity = gravity;
        this.growthDamageGain = growthDamageGain;
        this.growthGainInterval = growthGainInterval;
        this.growthGainLimit = growthGainLimit;
        this.ricochetDamageGain = ricochetDamageGain;
        this.ricochetLimit = ricochetLimit;
        this.nailingCarryDuration = nailingCarryDuration;
        this.nailingPinDuration = nailingPinDuration;
        this.ricochetCounter = ricochetCounter;
        this.isHeavy = isHeavy;
        this.isNailing = isNailing;
        this.growthDistance = growthDistance;
        this.growthCounter = growthCounter;
        dataTypes = List.of(gravity, growthDamageGain, growthGainInterval, growthGainLimit, ricochetDamageGain, ricochetLimit, nailingCarryDuration, nailingPinDuration);
    }

    public void increaseGrowthCounter() {
        growthCounter++;
        markDirty();
    }

    public boolean canRicochet() {
        return ricochetCounter < (int) ricochetLimit.getValue();
    }

    public float getRicochetFactor() {
        return (float) ricochetCounter / ricochetLimit.getValue();
    }

    public void incrementRicochetCounter() {
        ricochetCounter++;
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

    @SuppressWarnings("UnstableApiUsage")
    public static void sync(Entity entity, PacketAndPayloadAcceptor<ClientGamePacketListener> acceptor) {
        if (!(entity instanceof AbstractArrow arrow)) return;
        if (!arrow.hasData(ModAttachmentTypes.PROJECTILE_DATA)) return;

        var data = arrow.getData(ModAttachmentTypes.PROJECTILE_DATA);
        var dirty = data.dataTypes.stream().filter(ProjectileDataType::isDirty).toList();
        if (dirty.isEmpty() && !data.isDirty) return;

        var payload = new SyncProjectileData.SyncProjectilePayloadData(dirty, data.ricochetCounter, data.growthCounter, data.isHeavy, data.isNailing);
        acceptor.accept(new SyncProjectileData(arrow.getId(), payload));
        data.isDirty = false;
    }

    public void sync(SyncProjectileData.SyncProjectilePayloadData payloadData) {
        List<ProjectileDataType> inbound = payloadData.data();
        for (ProjectileDataType type : dataTypes) {
            for (ProjectileDataType inboundType : inbound) {
                if (type.getType().equals(inboundType.getType())) {
                    type.setValue(inboundType.getValue());
                }
            }
        }
        growthCounter = payloadData.growthCounter();
        ricochetCounter = payloadData.ricochetCounter();
        isHeavy = payloadData.isHeavy();
        isNailing = payloadData.isNailing();
        isDirty = false;
    }

    public void markDirty() {
        isDirty = true;
    }
}
