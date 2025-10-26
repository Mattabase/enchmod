package team.lodestar.enchmod.mixin;

import net.minecraft.network.protocol.game.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.neoforged.neoforge.network.bundle.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import team.lodestar.enchmod.common.data.attachment.projectile.ArrowProjectileData;
import team.lodestar.enchmod.common.data.attachment.projectile.AspectProjectileData;
import team.lodestar.enchmod.core.handlers.*;

@Mixin(ServerEntity.class)
public class ServerEntityMixin {

    @Shadow @Final private Entity entity;

    @Inject(method = "sendPairingData", at = @At("TAIL"))
    private void enchmod$sendPairingData(ServerPlayer player, PacketAndPayloadAcceptor<ClientGamePacketListener> acceptor, CallbackInfo ci) {
        BubblePreservationHandler.syncBubble(entity, acceptor);
    }
}
