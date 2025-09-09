package team.lodestar.enchmod.common.network.payloads;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import team.lodestar.enchmod.common.data.attachment.*;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.lodestone.systems.network.OneSidedPayloadData;

import java.util.*;

public class SyncProjectileData extends OneSidedPayloadData {
    private final int entityId;

    private final List<ProjectileDataType> data;

    public SyncProjectileData(int entityId, List<ProjectileDataType> data) {
        this.entityId = entityId;
        this.data = data;
    }

    public SyncProjectileData(FriendlyByteBuf buf) {
        this.entityId = buf.readInt();
        this.data = ProjectileDataType.LIST_STREAM_CODEC.decode(buf);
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
        ProjectileDataType.LIST_STREAM_CODEC.encode(buf, data);
    }
}