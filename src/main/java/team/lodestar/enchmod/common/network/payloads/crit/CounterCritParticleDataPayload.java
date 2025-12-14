package team.lodestar.enchmod.common.network.payloads.crit;

import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import team.lodestar.enchmod.registry.ModParticleTypes;
import team.lodestar.lodestone.systems.network.OneSidedPayloadData;

public class CounterCritParticleDataPayload extends OneSidedPayloadData {
    private final int entityId;

    public CounterCritParticleDataPayload(Entity entity) {
        this.entityId = entity.getId();
    }

    public CounterCritParticleDataPayload(FriendlyByteBuf buf) {
        this.entityId = buf.readInt();
    }

    @OnlyIn(Dist.CLIENT)
    public void handle(IPayloadContext context) {
        Entity entity = context.player().level().getEntity(entityId);
        if (entity != null) {
            Minecraft.getInstance().particleEngine.createTrackingEmitter(entity, ModParticleTypes.COUNTER_CRIT.get());
        }
    }

    @Override
    public void serialize(RegistryFriendlyByteBuf buf) {
        buf.writeInt(entityId);
    }
}