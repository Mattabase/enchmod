package team.lodestar.enchmod.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.entity.RippedSoul;

public class RippedSoulRenderer extends EntityRenderer<RippedSoul> {
    private static final ResourceLocation RIPPED_SOUL_LOCATION = ResourceLocation.fromNamespaceAndPath(EnchMod.MOD_ID, "textures/entity/ripped_soul.png");
    private static final RenderType RENDER_TYPE = RenderType.itemEntityTranslucentCull(RIPPED_SOUL_LOCATION);

    public RippedSoulRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(RippedSoul entity) {
        return RIPPED_SOUL_LOCATION;
    }

    @Override
    public void render(RippedSoul soul, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {

        renderBlob(this, 0, Vec3.ZERO, poseStack, buffer, 255);
        for (int i = 1; i <= 6; i++) {
            if (soul.trailPoints.size() < i + 1) break;
            Vec3 pos1 = soul.trailPoints.toArray(new Vec3[0])[i-1];
            Vec3 pos2 = soul.trailPoints.toArray(new Vec3[0])[i];
            Vec3 pos = pos1.scale(partialTicks).add(pos2.scale(1f - partialTicks));
            Vec3 offset = pos.subtract(soul.getPosition(partialTicks));
            renderBlob(this, ((i+1)/2), offset, poseStack, buffer, 255);
        }

        super.render(soul, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private static void renderBlob(RippedSoulRenderer renderer, int frame, Vec3 offset, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();

        float uMin = (float)(frame * 8) / 32.0F;
        float uMax = (float)(frame * 8 + 8) / 32.0F;
        float vMin = 0F;
        float vMax = 1F;

        poseStack.translate(offset.x(), offset.y(), offset.z());
        poseStack.mulPose(renderer.entityRenderDispatcher.cameraOrientation());

        poseStack.scale(0.5F, 0.5F, 0.5F);

        VertexConsumer vertexConsumer = buffer.getBuffer(RENDER_TYPE);
        PoseStack.Pose pose = poseStack.last();

        vertex(vertexConsumer, pose, -0.5F, -0.25F, uMin, vMax, packedLight);
        vertex(vertexConsumer, pose,  0.5F, -0.25F, uMax, vMax, packedLight);
        vertex(vertexConsumer, pose,  0.5F,  0.75F, uMax, vMin, packedLight);
        vertex(vertexConsumer, pose, -0.5F,  0.75F, uMin, vMin, packedLight);

        poseStack.popPose();
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float u, float v, int packedLight) {
        consumer.addVertex(pose, x, y, 0.0F).setColor(255, 255, 255, 255).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }
}