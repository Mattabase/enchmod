package team.lodestar.enchmod.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import team.lodestar.enchmod.client.renderer.CustomArrowRenderer;

@Mixin(ArrowRenderer.class)
public class ArrowRendererMixin {

    @SuppressWarnings("rawtypes")
    @Inject(method = "render(Lnet/minecraft/world/entity/projectile/AbstractArrow;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("HEAD"), cancellable = true)
    private void enchmod$abductArrowRendering(AbstractArrow entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight, CallbackInfo ci) {
        var renderer = (ArrowRenderer) ((Object) this);
        if (CustomArrowRenderer.render(renderer, entity, entityYaw, partialTicks, poseStack, buffer, packedLight)) {
            ci.cancel();
        }
    }
}
