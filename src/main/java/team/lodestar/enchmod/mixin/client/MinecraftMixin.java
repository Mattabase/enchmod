package team.lodestar.enchmod.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;
import team.lodestar.enchmod.common.network.payloads.serverbound.AttackWhileUsingItemPayload;

@Mixin(Minecraft.class)
public class MinecraftMixin {

    @SuppressWarnings("DataFlowIssue")
    @WrapOperation(method = "handleKeybinds",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;consumeClick()Z", ordinal = 0),
            slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z")))
    private boolean enchmod$triggerShieldAttackPayload(KeyMapping instance, Operation<Boolean> original) {
        boolean result = original.call(instance);
        if (result) {
            Minecraft minecraft = (Minecraft) ((Object) this);
            ClientPacketListener connection = minecraft.getConnection();
            connection.send(new AttackWhileUsingItemPayload(minecraft.player));
        }
        return result;
    }
}
