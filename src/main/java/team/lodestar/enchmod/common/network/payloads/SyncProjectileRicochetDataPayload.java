package team.lodestar.enchmod.common.network.payloads;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import team.lodestar.enchmod.common.data.attachment.ProjectileRicochetData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.lodestone.systems.network.OneSidedPayloadData;

public class SyncProjectileRicochetDataPayload extends OneSidedPayloadData {
    private final int entityId;
    private final ProjectileRicochetData data;

    public SyncProjectileRicochetDataPayload(int entityId, ProjectileRicochetData data) {
        this.entityId = entityId;
        this.data = data;
    }

    public SyncProjectileRicochetDataPayload(FriendlyByteBuf buf) {
        this.entityId = buf.readInt();
        this.data = ProjectileRicochetData.STREAM_CODEC.decode(buf);
    }

    public void handle(IPayloadContext context) {
        Entity entity = context.player().level().getEntity(entityId);
        if (entity != null) {
            entity.setData(ModAttachmentTypes.PROJECTILE_RICOCHET_DATA, data);
        }
    }

    @Override
    public void serialize(FriendlyByteBuf buf) {
        buf.writeInt(entityId);
        ProjectileRicochetData.STREAM_CODEC.encode(buf, data);
    }
}