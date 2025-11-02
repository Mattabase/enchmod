package team.lodestar.enchmod.mixin;

import net.minecraft.network.protocol.game.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import team.lodestar.enchmod.common.network.payloads.*;
import team.lodestar.enchmod.core.handlers.*;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {

    @Inject(method = "crit", at = @At("HEAD"), cancellable = true)
    private void enchmod$crit(Entity entityHit, CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        if (FrenzyHandler.replaceCritParticle(player, entityHit)) {
            ci.cancel();
        }
    }
}
