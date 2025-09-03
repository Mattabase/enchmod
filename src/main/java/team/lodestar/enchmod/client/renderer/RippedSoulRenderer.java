package team.lodestar.enchmod.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import team.lodestar.enchmod.common.entity.RippedSoul;

public class RippedSoulRenderer extends EntityRenderer<RippedSoul> {
    private static final ResourceLocation EXPERIENCE_ORB_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/experience_orb.png");
    private static final RenderType RENDER_TYPE = RenderType.itemEntityTranslucentCull(EXPERIENCE_ORB_LOCATION);

    public RippedSoulRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(RippedSoul entity) {
        return EXPERIENCE_ORB_LOCATION;
    }

    @Override
    public void render(RippedSoul soul, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();

        int iconIndex = 0;
        float uMin = (float)(iconIndex % 4 * 16) / 64.0F;
        float uMax = (float)(iconIndex % 4 * 16 + 16) / 64.0F;
        float vMin = (float)(iconIndex / 4 * 16) / 64.0F;
        float vMax = (float)(iconIndex / 4 * 16 + 16) / 64.0F;

        float time = ((float) soul.tickCount + partialTicks) / 2.0F;

        int red   = 255;
        int green = 0;
        int blue  = 255;

        poseStack.translate(0.0F, 0.1F, 0.0F);
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());

        poseStack.scale(1.0F, 1.0F, 1.0F);

        VertexConsumer vertexConsumer = buffer.getBuffer(RENDER_TYPE);
        PoseStack.Pose pose = poseStack.last();

        vertex(vertexConsumer, pose, -0.5F, -0.25F, red, green, blue, uMin, vMax, packedLight);
        vertex(vertexConsumer, pose,  0.5F, -0.25F, red, green, blue, uMax, vMax, packedLight);
        vertex(vertexConsumer, pose,  0.5F,  0.75F, red, green, blue, uMax, vMin, packedLight);
        vertex(vertexConsumer, pose, -0.5F,  0.75F, red, green, blue, uMin, vMin, packedLight);

        poseStack.popPose();

        super.render(soul, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, int red, int green, int blue, float u, float v, int packedLight) {
        consumer.addVertex(pose, x, y, 0.0F).setColor(red, green, blue, 128).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packedLight).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }
}