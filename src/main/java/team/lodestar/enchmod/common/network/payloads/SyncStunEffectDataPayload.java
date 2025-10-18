package team.lodestar.enchmod.common.network.payloads;

import net.minecraft.network.*;
import net.minecraft.world.entity.*;
import net.neoforged.neoforge.network.handling.*;
import team.lodestar.enchmod.common.data.attachment.*;
import team.lodestar.enchmod.registry.*;
import team.lodestar.lodestone.systems.network.*;

//TODO: Switch over to the Neoforge synced data attachment thing
public class SyncStunEffectDataPayload extends OneSidedPayloadData {
    private final int entityId;
    private final StunEffectData data;

    public SyncStunEffectDataPayload(int entityId, StunEffectData data) {
        this.entityId = entityId;
        this.data = data;
    }

    public SyncStunEffectDataPayload(FriendlyByteBuf buf) {
        this.entityId = buf.readInt();
        this.data = StunEffectData.STREAM_CODEC.decode(buf);
    }

    public void handle(IPayloadContext context) {
        Entity entity = context.player().level().getEntity(entityId);
        if (entity != null) {
            entity.setData(ModAttachmentTypes.STUN_EFFECT_DATA, data);
        }
    }

    @Override
    public void serialize(FriendlyByteBuf buf) {
        buf.writeInt(entityId);
        StunEffectData.STREAM_CODEC.encode(buf, data);
    }
}