package team.lodestar.enchmod.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.data.attachment.projectile.data.GrowthProjectileData;
import team.lodestar.enchmod.common.entity.SoftAndWetBubble;
import team.lodestar.enchmod.core.handlers.InfinityHandler;
import team.lodestar.enchmod.registry.ModAttachmentTypes;
import team.lodestar.lodestone.registry.client.LodestoneRenderTypes;
import team.lodestar.lodestone.systems.rendering.VFXBuilders;
import team.lodestar.lodestone.systems.rendering.rendeertype.RenderTypeToken;

public class SoftAndWetBubbleRenderer extends EntityRenderer<SoftAndWetBubble> {

    private static final RenderTypeToken DEFAULT = RenderTypeToken.createToken(EnchMod.path("textures/entity/bubble/default.png"));
    private static final RenderTypeToken FIRE = RenderTypeToken.createToken(EnchMod.path("textures/entity/bubble/fire.png"));
    private static final RenderTypeToken FROST = RenderTypeToken.createToken(EnchMod.path("textures/entity/bubble/frost.png"));
    private static final RenderTypeToken FLUX = RenderTypeToken.createToken(EnchMod.path("textures/entity/bubble/flux.png"));
    private static final RenderTypeToken INFINITY = RenderTypeToken.createToken(EnchMod.path("textures/entity/bubble/infinity.png"));

    public SoftAndWetBubbleRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(SoftAndWetBubble entity) {
        return getBubbleToken(entity).getTexture();
    }

    @Override
    public void render(SoftAndWetBubble entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        int delay = entity.getSpawnDelay();
        if (delay > 0) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0, entity.getBbHeight()/2f, 0);
        renderBubble(entityRenderDispatcher, poseStack, entity, getBubbleScale(entity));
        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    public static float getBubbleScale(SoftAndWetBubble entity) {
        var scale = 0.25f;
        if (entity.hasData(ModAttachmentTypes.COMMON_PROJECTILE_DATA)) {
            var data = entity.getData(ModAttachmentTypes.COMMON_PROJECTILE_DATA);
            var growthData = data.growthData;
            if (growthData != null) {
                scale += 0.05f * growthData.growthStacks;
            }
        }
        return scale;
    }

    public static void renderBubble(EntityRenderDispatcher renderer, PoseStack poseStack, Entity entity, float scale) {
        poseStack.pushPose();
        poseStack.mulPose(renderer.cameraOrientation());
        var token = getBubbleToken(entity);
        var bubble = LodestoneRenderTypes.TRANSPARENT_TEXTURE.apply(token);
        VFXBuilders.createWorld()
//                .setLightLevel(entity.blockPosition())
                .setRenderType(bubble)
                .renderQuad(poseStack, scale);
        poseStack.popPose();
    }

    public static RenderTypeToken getBubbleToken(Entity entity) {
        boolean isInfinity = entity instanceof InfinityHandler.IInfinityState state && state.isInfinitySourced();
        var aspectData = entity.getData(ModAttachmentTypes.ASPECT_PROJECTILE_DATA);
        var token = isInfinity ? INFINITY : DEFAULT;
        token = aspectData.pickAspectedThing(FIRE, FROST, FLUX, token);
        return token;
    }
}