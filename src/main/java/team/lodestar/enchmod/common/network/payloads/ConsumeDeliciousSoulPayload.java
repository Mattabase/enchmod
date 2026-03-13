package team.lodestar.enchmod.common.network.payloads;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import team.lodestar.enchmod.common.data.attachment.BubbleItemData;
import team.lodestar.enchmod.common.entity.DeliciousSoul;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.lodestone.systems.network.OneSidedPayloadData;

public class ConsumeDeliciousSoulPayload extends OneSidedPayloadData {
    private final int entityId;
    public ConsumeDeliciousSoulPayload(DeliciousSoul soul) {
        this.entityId = soul.getId();
    }

    public ConsumeDeliciousSoulPayload(FriendlyByteBuf buf) {
        this.entityId = buf.readInt();
    }

    public void handle(IPayloadContext context) {
        Entity entity = context.player().level().getEntity(entityId);
        if (entity instanceof DeliciousSoul soul) {
            soul.consume();
        }
    }

    @Override
    public void serialize(RegistryFriendlyByteBuf buf) {
        buf.writeInt(entityId);
    }
}