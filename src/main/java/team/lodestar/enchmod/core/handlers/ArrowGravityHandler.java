package team.lodestar.enchmod.core.handlers;

import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.neoforged.neoforge.network.bundle.PacketAndPayloadAcceptor;
import team.lodestar.enchmod.common.data.attachment.*;
import team.lodestar.enchmod.common.network.payloads.SyncProjectileData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

import java.util.*;

public class ArrowGravityHandler {

    public static Optional<Float> modifyArrowGravity(AbstractArrow arrow) {
        if (arrow.hasData(ModAttachmentTypes.PROJECTILE_DATA)) {
            var data = arrow.getData(ModAttachmentTypes.PROJECTILE_DATA);
            return Optional.of(data.gravity.getValue());
        }
        return Optional.empty();
    }
}
