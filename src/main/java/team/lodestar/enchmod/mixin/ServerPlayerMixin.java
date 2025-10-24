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

    @ModifyArg(method = "checkMovementStatistics",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;causeFoodExhaustion(F)V"),
            slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;isSwimming()Z"), to = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;onClimbable()Z")))
    private float enchmod$modifySwimmingHungerDrain(float exhaustion) {
        Player player = (Player) (Object) this;
        return exhaustion * HungerDrainHandler.modifySwimmingHungerDrain(player);
    }

    @ModifyArg(method = "checkMovementStatistics",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;causeFoodExhaustion(F)V", ordinal = 0),
            slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;isSprinting()Z")))
    private float enchmod$modifySprintingHungerDrain(float exhaustion) {
        Player player = (Player) (Object) this;
        return exhaustion * HungerDrainHandler.modifySprintingHungerDrain(player);
    }
}
