package team.lodestar.enchmod.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.entity.DeliciousSoul;
import team.lodestar.lodestone.helpers.RenderHelper;
import team.lodestar.lodestone.registry.client.LodestoneRenderTypes;
import team.lodestar.lodestone.systems.rendering.VFXBuilders;
import team.lodestar.lodestone.systems.rendering.rendeertype.RenderTypeToken;

public class DeliciousSoulRenderer extends EntityRenderer<DeliciousSoul> {
    private static final RenderTypeToken DELICIOUS_SOUL = RenderTypeToken.createToken(EnchMod.path("textures/entity/delicious_soul.png"));
    private static final VFXBuilders.WorldVFXBuilder BUILDER = VFXBuilders.createWorld();

    public DeliciousSoulRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(DeliciousSoul entity) {
        return DELICIOUS_SOUL.getTexture();
    }

    @Override
    public void render(DeliciousSoul entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {

        float consumeTimer = entity.consumeTimer - partialTicks + 1f;

        if (!entity.consuming || (consumeTimer > 0f)) {
            renderBlob(this, 0, Vec3.ZERO, poseStack);
        }

        if (entity.trailPoints.size() < 2) return;
        Vec3[] points = entity.trailPoints.toArray(new Vec3[0]);
        int max = Math.min(6, points.length - 1);
        for (int i = 1; i <= max; i++) {
            Vec3 pos1 = points[i - 1];
            Vec3 pos2 = points[i];
            Vec3 pos = pos1.scale(partialTicks).add(pos2.scale(1f - partialTicks));
            Vec3 offset = pos.subtract(entity.getPosition(partialTicks));
            if (entity.consuming) {
                if (offset.length() < 0.1) {
                    continue;
                }
                offset = offset.scale(1f - Math.max(-consumeTimer/ 5f, 0));
            }
            renderBlob(this, (i + 1) / 2, offset, poseStack);
        }

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private static void renderBlob(DeliciousSoulRenderer renderer, int frame, Vec3 offset, PoseStack poseStack) {
        poseStack.pushPose();

        float uMin = (float)(frame * 8) / 32.0F;
        float uMax = (float)(frame * 8 + 8) / 32.0F;
        float vMin = 0F;
        float vMax = 1F;

        poseStack.translate(offset.x(), offset.y() + 0.1, offset.z());
        poseStack.mulPose(renderer.entityRenderDispatcher.cameraOrientation());

        var deliciousSoul = LodestoneRenderTypes.TRANSPARENT_TEXTURE.apply(DELICIOUS_SOUL);
        BUILDER.setRenderType(deliciousSoul).setLight(RenderHelper.FULL_BRIGHT).setUV(uMin, vMin, uMax, vMax).renderQuad(poseStack, 0.25f);

        poseStack.popPose();
    }
}