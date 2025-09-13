package team.lodestar.enchmod.common.data.attachment;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;
import io.netty.buffer.*;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.game.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.*;
import net.neoforged.neoforge.network.bundle.*;
import team.lodestar.enchmod.common.network.payloads.*;
import team.lodestar.enchmod.registry.*;

import java.util.*;

public class ProjectileData {
    public static final Codec<ProjectileData> CODEC = RecordCodecBuilder.create(obj -> obj.group(
            ProjectileDataType.CODEC.fieldOf("gravity").forGetter(c -> c.gravity),
            ProjectileDataType.CODEC.fieldOf("growth").forGetter(c -> c.growth),
            ProjectileDataType.CODEC.fieldOf("max_ricochet").forGetter(c -> c.maxRicochet),
            Codec.INT.fieldOf("ricochet_counter").forGetter(c -> c.ricochetCounter),
            Codec.BOOL.fieldOf("isHeavy").forGetter(c -> c.isHeavy),
            Codec.BOOL.fieldOf("isNailing").forGetter(c -> c.isNailing),

            Codec.DOUBLE.fieldOf("lastX").forGetter(c -> c.lastX),
            Codec.DOUBLE.fieldOf("lastY").forGetter(c -> c.lastY),
            Codec.DOUBLE.fieldOf("lastZ").forGetter(c -> c.lastZ),
            Codec.DOUBLE.fieldOf("distance").forGetter(c -> c.distance),
            Codec.DOUBLE.fieldOf("baseDamage").forGetter(c -> c.baseDamage)
    ).apply(obj, ProjectileData::new));

    public static final StreamCodec<ByteBuf, ProjectileData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    public ProjectileDataType gravity = new ProjectileDataType("gravity", 1.0f);
    public ProjectileDataType growth = new ProjectileDataType("growth", 0.0f);
    public ProjectileDataType maxRicochet = new ProjectileDataType("maxRicochet", 0.0f);

    private List<ProjectileDataType> dataTypes = List.of(gravity, growth, maxRicochet);
    public int ricochetCounter = 0;
    public boolean isHeavy;
    public boolean isNailing;
    public boolean isDirty;

    public double lastX = 0;
    public double lastY = 0;
    public double lastZ = 0;
    public double distance = 0;
    public double baseDamage = 0;

    public ProjectileData() {}

    public ProjectileData(ProjectileDataType gravity, ProjectileDataType growth, ProjectileDataType maxRicochet,
                          int ricochetCounter, boolean isHeavy, boolean isNailing,
                          double lastX, double lastY, double lastZ, double distance, double baseDamage) {
        this.gravity = gravity;
        this.growth = growth;
        this.maxRicochet = maxRicochet;
        this.ricochetCounter = ricochetCounter;
        this.isHeavy = isHeavy;
        this.isNailing = isNailing;
        this.lastX = lastX;
        this.lastY = lastY;
        this.lastZ = lastZ;
        this.distance = distance;
        this.baseDamage = baseDamage;
    }

    public boolean canRicochet() {
        return ricochetCounter < (int) maxRicochet.getValue();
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

        var payload = new SyncProjectileData.SyncProjectilePayloadData(dirty, data.ricochetCounter, data.isHeavy, data.isNailing);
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
        ricochetCounter = payloadData.ricochetCounter();
        isHeavy = payloadData.isHeavy();
        isNailing = payloadData.isNailing();
        isDirty = false;
    }

    public void markDirty() {
        isDirty = true;
    }
}
