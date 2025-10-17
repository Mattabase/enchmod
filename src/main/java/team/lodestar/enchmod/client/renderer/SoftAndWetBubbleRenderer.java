package team.lodestar.enchmod.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.entity.SoftAndWetBubble;
import team.lodestar.lodestone.registry.client.LodestoneRenderTypes;
import team.lodestar.lodestone.systems.rendering.VFXBuilders;
import team.lodestar.lodestone.systems.rendering.rendeertype.RenderTypeToken;

public class SoftAndWetBubbleRenderer extends EntityRenderer<SoftAndWetBubble> {
    private static final RenderTypeToken BUBBLE = RenderTypeToken.createToken(EnchMod.path("textures/entity/soft_and_wet_bubble.png"));
    private static final RenderTypeToken INFINITY_BUBBLE = RenderTypeToken.createToken(EnchMod.path("textures/entity/soft_and_wet_infinity_bubble.png"));
    private static final VFXBuilders.WorldVFXBuilder BUILDER = VFXBuilders.createWorld();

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
        poseStack.mulPose(entityRenderDispatcher.cameraOrientation());
        var rippedSoul = LodestoneRenderTypes.TRANSPARENT_TEXTURE.apply(entity.isInfinity() ? INFINITY_BUBBLE : BUBBLE);
        BUILDER.setRenderType(rippedSoul).setLightLevel(entity.blockPosition()).renderQuad(poseStack, 0.25f);
        poseStack.popPose();

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }
}