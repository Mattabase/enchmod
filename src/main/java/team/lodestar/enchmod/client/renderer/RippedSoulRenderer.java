package team.lodestar.enchmod.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.entity.RippedSoul;
import team.lodestar.lodestone.registry.client.LodestoneRenderTypes;
import team.lodestar.lodestone.systems.rendering.VFXBuilders;
import team.lodestar.lodestone.systems.rendering.rendeertype.RenderTypeToken;

public class RippedSoulRenderer extends EntityRenderer<RippedSoul> {
    private static final ResourceLocation RIPPED_SOUL_LOCATION = ResourceLocation.fromNamespaceAndPath(EnchMod.MOD_ID, "textures/entity/ripped_soul.png");
    private static final RenderTypeToken RIPPED_SOUL = RenderTypeToken.createToken(EnchMod.path("textures/entity/ripped_soul.png"));
    private static final VFXBuilders.WorldVFXBuilder BUILDER = VFXBuilders.createWorld();

    public RippedSoulRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(RippedSoul entity) {
        return RIPPED_SOUL_LOCATION;
    }

    @Override
    public void render(RippedSoul soul, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {

        renderBlob(this, 0, Vec3.ZERO, poseStack);

        if (soul.trailPoints.size() < 2) return;
        Vec3[] points = soul.trailPoints.toArray(new Vec3[0]);
        int max = Math.min(6, points.length - 1);
        for (int i = 1; i <= max; i++) {
            Vec3 pos1 = points[i - 1];
            Vec3 pos2 = points[i];
            Vec3 pos = pos1.scale(partialTicks).add(pos2.scale(1f - partialTicks));
            Vec3 offset = pos.subtract(soul.getPosition(partialTicks));
            renderBlob(this, (i + 1) / 2, offset, poseStack);
        }

        super.render(soul, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private static void renderBlob(RippedSoulRenderer renderer, int frame, Vec3 offset, PoseStack poseStack) {
        poseStack.pushPose();

        float uMin = (float)(frame * 8) / 32.0F;
        float uMax = (float)(frame * 8 + 8) / 32.0F;
        float vMin = 0F;
        float vMax = 1F;

        poseStack.translate(offset.x(), offset.y(), offset.z());
        poseStack.mulPose(renderer.entityRenderDispatcher.cameraOrientation());

        var rippedSoul = LodestoneRenderTypes.TRANSPARENT_TEXTURE.apply(RIPPED_SOUL);
        BUILDER.setRenderType(rippedSoul).setLight(255).setUV(uMin, vMin, uMax, vMax).renderQuad(poseStack, 0.25f);

        poseStack.popPose();
    }
}