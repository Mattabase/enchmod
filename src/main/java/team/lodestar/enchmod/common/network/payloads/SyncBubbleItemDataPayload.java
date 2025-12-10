package team.lodestar.enchmod.common.network.payloads;

import net.minecraft.network.*;
import net.minecraft.world.entity.*;
import net.neoforged.neoforge.network.handling.*;
import team.lodestar.enchmod.common.data.attachment.*;
import team.lodestar.enchmod.registry.*;
import team.lodestar.lodestone.systems.network.*;

//TODO: Switch over to the Neoforge synced data attachment thing
public class SyncBubbleItemDataPayload extends OneSidedPayloadData {
    private final int entityId;
    private final BubbleItemData data;

    public SyncBubbleItemDataPayload(int entityId, BubbleItemData data) {
        this.entityId = entityId;
        this.data = data;
    }

    public SyncBubbleItemDataPayload(FriendlyByteBuf buf) {
        this.entityId = buf.readInt();
        this.data = BubbleItemData.STREAM_CODEC.decode(buf);
    }

    public void handle(IPayloadContext context) {
        Entity entity = context.player().level().getEntity(entityId);
        if (entity != null) {
            entity.setData(ModAttachmentTypes.BUBBLE_ITEM_DATA, data);
        }
    }

    @Override
    public void serialize(RegistryFriendlyByteBuf buf) {
        buf.writeInt(entityId);
        BubbleItemData.STREAM_CODEC.encode(buf, data);
    }
}