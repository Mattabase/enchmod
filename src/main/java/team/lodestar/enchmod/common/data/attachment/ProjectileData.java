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
            Codec.BOOL.fieldOf("isBallista").forGetter(c -> c.isBallista)
    ).apply(obj, ProjectileData::new));


    public static final StreamCodec<ByteBuf, ProjectileData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    public ProjectileDataType gravity = new ProjectileDataType("gravity", 1.0f);
    public ProjectileDataType growth = new ProjectileDataType("growth", 1.0f);

    public ProjectileDataType maxRicochet = new ProjectileDataType("maxRicochet", 0.0f);

    private List<ProjectileDataType> dataTypes = List.of(gravity, growth, maxRicochet);
    public int ricochetCounter = 0;

    public boolean isHeavy;
    public boolean isBallista;

    public ProjectileData(ProjectileDataType gravity, ProjectileDataType growth, ProjectileDataType maxRicochet,
                          int ricochetCounter, boolean isHeavy, boolean isBallista) {
        this.gravity = gravity;
        this.growth = growth;
        this.maxRicochet = maxRicochet;
        this.ricochetCounter = ricochetCounter;
        this.isHeavy = isHeavy;
        this.isBallista = isBallista;
        dataTypes = List.of(gravity, growth, maxRicochet);
    }

    public ProjectileData() {
    }

    @SuppressWarnings("UnstableApiUsage")
    public static void sync(Entity entity, PacketAndPayloadAcceptor<ClientGamePacketListener> acceptor) {
        if (entity instanceof AbstractArrow arrow) {
            if (arrow.hasData(ModAttachmentTypes.PROJECTILE_DATA)) {
                var data = arrow.getData(ModAttachmentTypes.PROJECTILE_DATA);
                var dirty = data.dataTypes.stream().filter(ProjectileDataType::isDirty).toList();
                if (dirty.isEmpty()) {
                    return;
                }
                acceptor.accept(new SyncProjectileData(arrow.getId(), dirty));
            }
        }
    }

    public void sync(List<ProjectileDataType> inbound) {
        for (ProjectileDataType data : dataTypes) {
            for (ProjectileDataType inboundData : inbound) {
                if (data.getType().equals(inboundData.getType())) {
                    data.setValue(inboundData.getValue());
                }
            }
        }
    }
}
