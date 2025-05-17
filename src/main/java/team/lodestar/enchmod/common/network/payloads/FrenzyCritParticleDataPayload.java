package team.lodestar.enchmod.common.network.payloads;

import net.minecraft.client.*;
import net.minecraft.network.*;
import net.minecraft.world.entity.*;
import net.neoforged.api.distmarker.*;
import net.neoforged.neoforge.network.handling.*;
import team.lodestar.enchmod.registry.client.*;
import team.lodestar.lodestone.systems.network.*;

public class FrenzyCritParticleDataPayload extends OneSidedPayloadData {
    private final int entityId;

    public FrenzyCritParticleDataPayload(Entity entity) {
        this.entityId = entity.getId();
    }

    public FrenzyCritParticleDataPayload(FriendlyByteBuf buf) {
        this.entityId = buf.readInt();
    }

    @OnlyIn(Dist.CLIENT)
    public void handle(IPayloadContext context) {
        Entity entity = context.player().level().getEntity(entityId);
        if (entity != null) {
            Minecraft.getInstance().particleEngine.createTrackingEmitter(entity, ModParticleTypes.FRENZY_CRIT.get());
        }
    }

    @Override
    public void serialize(FriendlyByteBuf buf) {
        buf.writeInt(entityId);
    }
}