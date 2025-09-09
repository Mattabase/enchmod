package team.lodestar.enchmod.common.network.payloads;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import team.lodestar.enchmod.common.data.attachment.projectile.ArrowGravityData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.lodestone.systems.network.OneSidedPayloadData;

public class SyncArrowGravityDataPayload extends OneSidedPayloadData {
    private final int entityId;
    private final ArrowGravityData data;

    public SyncArrowGravityDataPayload(int entityId, ArrowGravityData data) {
        this.entityId = entityId;
        this.data = data;
    }

    public SyncArrowGravityDataPayload(FriendlyByteBuf buf) {
        this.entityId = buf.readInt();
        this.data = ArrowGravityData.STREAM_CODEC.decode(buf);
    }

    public void handle(IPayloadContext context) {
        Entity entity = context.player().level().getEntity(entityId);
        if (entity != null) {
            entity.setData(ModAttachmentTypes.ARROW_GRAVITY_DATA, data);
        }
    }

    @Override
    public void serialize(FriendlyByteBuf buf) {
        buf.writeInt(entityId);
        ArrowGravityData.STREAM_CODEC.encode(buf, data);
    }
}