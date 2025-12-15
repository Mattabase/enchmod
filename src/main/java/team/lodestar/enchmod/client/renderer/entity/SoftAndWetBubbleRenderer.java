package team.lodestar.enchmod.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.entity.SoftAndWetBubble;
import team.lodestar.enchmod.core.handlers.InfinityHandler;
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
        poseStack.pushPose();
        poseStack.translate(0, entity.getBbHeight()/2f, 0);
        renderBubble(entityRenderDispatcher, poseStack, entity, 0.25f);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    public static void renderBubble(EntityRenderDispatcher renderer, PoseStack poseStack, Entity entity, float scale) {
        boolean isInfinity = entity instanceof InfinityHandler.IInfinityState state && state.isInfinitySourced();
        var aspectData = entity.getData(ModAttachmentTypes.ASPECT_PROJECTILE_DATA);
        boolean hasAspect = aspectData.hasAnyAspect();
        var builder = VFXBuilders.createWorld().setLightLevel(entity.blockPosition());
        poseStack.pushPose();
        poseStack.mulPose(renderer.cameraOrientation());
        var texture = BUBBLE;
        if (hasAspect) {
            texture = ASPECTED_BUBBLE;
            builder.setColor(aspectData.getAspectColor());
        }
        else if (isInfinity) {
            texture = INFINITY_BUBBLE;
        }
        var bubble = LodestoneRenderTypes.TRANSPARENT_TEXTURE.apply(texture);
        builder.setRenderType(bubble).renderQuad(poseStack, scale);
        if (hasAspect) {
            var additive = LodestoneRenderTypes.ADDITIVE_TEXTURE.apply(texture);
            builder
                    .setRenderType(additive)
                    .setAlpha(0.75f)
                    .setLight(RenderHelper.FULL_BRIGHT)
                    .renderQuad(poseStack, scale - 0.005f)
                    .renderQuad(poseStack, scale + 0.005f);
        }
        poseStack.popPose();
    }
}