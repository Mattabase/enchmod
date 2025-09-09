package team.lodestar.enchmod.core.handlers;

import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.neoforged.neoforge.network.bundle.PacketAndPayloadAcceptor;
import team.lodestar.enchmod.common.data.attachment.projectile.ArrowGravityData;
import team.lodestar.enchmod.common.network.payloads.SyncArrowGravityDataPayload;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public class ArrowGravityHandler {

    @SuppressWarnings("UnstableApiUsage")
    public static void syncArrowGravity(Entity entity, PacketAndPayloadAcceptor<ClientGamePacketListener> acceptor) {
        if (entity instanceof AbstractArrow arrow) {
            if (arrow.hasData(ModAttachmentTypes.ARROW_GRAVITY_DATA)) {
                ArrowGravityData data = arrow.getData(ModAttachmentTypes.ARROW_GRAVITY_DATA);
                if (data.isDirty()) {
                    acceptor.accept(new SyncArrowGravityDataPayload(arrow.getId(), data));
                    data.setDirty(false);
                }
            }
        }
    }
}
