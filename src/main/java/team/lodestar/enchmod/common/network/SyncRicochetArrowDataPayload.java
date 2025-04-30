package team.lodestar.enchmod.common.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import team.lodestar.enchmod.common.data.attachment.RicochetArrowData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.lodestone.systems.network.OneSidedPayloadData;

public class SyncRicochetArrowDataPayload extends OneSidedPayloadData {
    private final int entityId;
    private final RicochetArrowData data;

    public SyncRicochetArrowDataPayload(int entityId, RicochetArrowData data) {
        this.entityId = entityId;
        this.data = data;
    }

    public SyncRicochetArrowDataPayload(FriendlyByteBuf buf) {
        this.entityId = buf.readInt();
        this.data = RicochetArrowData.STREAM_CODEC.decode(buf);
    }

    public void handle(IPayloadContext context) {
        Entity entity = context.player().level().getEntity(entityId);
        if (entity != null) {
            entity.setData(ModAttachmentTypes.RICOCHET_ARROW_DATA, data);
        }
    }

    @Override
    public void serialize(FriendlyByteBuf buf) {
        buf.writeInt(entityId);
        RicochetArrowData.STREAM_CODEC.encode(buf, data);
    }
}