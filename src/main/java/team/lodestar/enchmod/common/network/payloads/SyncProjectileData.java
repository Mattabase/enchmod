package team.lodestar.enchmod.common.network.payloads;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;
import io.netty.buffer.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import team.lodestar.enchmod.common.data.attachment.*;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.lodestone.systems.network.OneSidedPayloadData;

import java.util.*;

public class SyncProjectileData extends OneSidedPayloadData {
    private final int entityId;

    private final SyncProjectilePayloadData data;

    public SyncProjectileData(int entityId, SyncProjectilePayloadData data) {
        this.entityId = entityId;
        this.data = data;
    }

    public SyncProjectileData(FriendlyByteBuf buf) {
        this.entityId = buf.readInt();
        this.data = SyncProjectilePayloadData.STREAM_CODEC.decode(buf);
    }

    public void handle(IPayloadContext context) {
        Entity entity = context.player().level().getEntity(entityId);
        if (entity != null) {
            entity.getData(ModAttachmentTypes.PROJECTILE_DATA).sync(data);
        }
    }

    @Override
    public void serialize(FriendlyByteBuf buf) {
        buf.writeInt(entityId);
        SyncProjectilePayloadData.STREAM_CODEC.encode(buf, data);
    }

    public record SyncProjectilePayloadData(List<ProjectileDataType> data, int ricochetCounter, int growthCounter, boolean isHeavy, boolean isNailing) {
        public static final Codec<SyncProjectilePayloadData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ProjectileDataType.LIST_CODEC.fieldOf("data").forGetter(SyncProjectilePayloadData::data),
                Codec.INT.fieldOf("ricochetCounter").forGetter(SyncProjectilePayloadData::ricochetCounter),
                Codec.INT.fieldOf("growthCounter").forGetter(SyncProjectilePayloadData::growthCounter),
                Codec.BOOL.fieldOf("isHeavy").forGetter(SyncProjectilePayloadData::isHeavy),
                Codec.BOOL.fieldOf("isNailing").forGetter(SyncProjectilePayloadData::isNailing)
        ).apply(instance, SyncProjectilePayloadData::new));

        public static final StreamCodec<ByteBuf, SyncProjectilePayloadData> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);
    }
}