package team.lodestar.enchmod.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import team.lodestar.enchmod.common.data.attachment.HeadStomperData;
import team.lodestar.enchmod.common.data.attachment.SomersaultData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin<T extends LivingEntity> {

    @Inject(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("HEAD"))
    private void modifyPoseStack(T entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight, CallbackInfo ci) {
        if (entity.hasData(ModAttachmentTypes.SOMERSAULT_DATA)) {
            SomersaultData data = entity.getData(ModAttachmentTypes.SOMERSAULT_DATA);
            float yaw = (float) Math.toRadians(entityYaw);
            Vec3 axis = new Vec3(Mth.cos(-yaw), 0, -Mth.sin(-yaw));
            Vec2 angles = data.getSpinAngles(partialTicks);
            poseStack.translate(0, entity.getBbHeight() * 0.5f, 0);
            poseStack.mulPose(new Quaternionf().rotateAxis(angles.x, axis.toVector3f()));
            poseStack.mulPose(new Quaternionf().rotateY(angles.y));
            poseStack.translate(0, -entity.getBbHeight() * 0.5f, 0);
        }
        if (entity.hasData(ModAttachmentTypes.HEADSTOMPER_DATA)) {
            HeadStomperData data = entity.getData(ModAttachmentTypes.HEADSTOMPER_DATA);
            float squish = data.getSquish(partialTicks);
            poseStack.scale(1f, squish , 1f);
        }
    }
}
