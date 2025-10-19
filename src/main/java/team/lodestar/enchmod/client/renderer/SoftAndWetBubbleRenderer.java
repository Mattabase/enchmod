package team.lodestar.enchmod.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.data.attachment.AspectProjectileData;
import team.lodestar.enchmod.common.entity.SoftAndWetBubble;
import team.lodestar.enchmod.core.handlers.AcidRainHandler;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.lodestone.helpers.RenderHelper;
import team.lodestar.lodestone.registry.client.LodestoneRenderTypes;
import team.lodestar.lodestone.systems.rendering.VFXBuilders;
import team.lodestar.lodestone.systems.rendering.rendeertype.RenderTypeToken;

public class SoftAndWetBubbleRenderer extends EntityRenderer<SoftAndWetBubble> {

    private static final RenderTypeToken BUBBLE = RenderTypeToken.createToken(EnchMod.path("textures/entity/soft_and_wet_bubble.png"));
    private static final RenderTypeToken ASPECTED_BUBBLE = RenderTypeToken.createToken(EnchMod.path("textures/entity/soft_and_wet_bubble_aspect.png"));
    private static final RenderTypeToken INFINITY_BUBBLE = RenderTypeToken.createToken(EnchMod.path("textures/entity/soft_and_wet_bubble_infinity.png"));

    public SoftAndWetBubbleRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(SoftAndWetBubble entity) {
        return BUBBLE.getTexture();
    }

    @Override
    public void render(SoftAndWetBubble entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        int delay = entity.getSpawnDelay();
        if (delay > 0) {
            return;
        }
        var aspectData = entity.getData(ModAttachmentTypes.ASPECT_PROJECTILE_DATA);
        boolean hasAspect = aspectData.hasAnyAspect();
        var builder = VFXBuilders.createWorld().setLightLevel(entity.blockPosition());
        poseStack.pushPose();
        poseStack.translate(0, entity.getBbHeight()/2f, 0);
        poseStack.mulPose(entityRenderDispatcher.cameraOrientation());
        var texture = BUBBLE;
        if (hasAspect) {
            texture = ASPECTED_BUBBLE;
            builder.setColor(aspectData.getAspectColor());
        }
        else if (entity.isInfinity()) {
            texture = INFINITY_BUBBLE;
        }
        var bubble = LodestoneRenderTypes.TRANSPARENT_TEXTURE.apply(texture);
        builder.setRenderType(bubble).renderQuad(poseStack, 0.25f);
        if (hasAspect) {
            var additive = LodestoneRenderTypes.ADDITIVE_TEXTURE.apply(texture);
            builder
                    .setRenderType(additive)
                    .setAlpha(0.75f)
                    .setLight(RenderHelper.FULL_BRIGHT)
                    .renderQuad(poseStack, 0.245f)
                    .renderQuad(poseStack, 0.255f);
        }
        poseStack.popPose();

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }
}