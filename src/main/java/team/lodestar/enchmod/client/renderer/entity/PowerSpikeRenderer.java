package team.lodestar.enchmod.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.entity.PowerSpike;
import team.lodestar.lodestone.helpers.RenderHelper;
import team.lodestar.lodestone.registry.client.LodestoneRenderTypes;
import team.lodestar.lodestone.systems.rendering.VFXBuilders;
import team.lodestar.lodestone.systems.rendering.rendeertype.RenderTypeToken;

public class PowerSpikeRenderer extends EntityRenderer<PowerSpike> {
    private static final RenderTypeToken POWER_SPIKE = RenderTypeToken.createToken(EnchMod.path("textures/entity/power_spike.png"));
    private static final VFXBuilders.WorldVFXBuilder BUILDER = VFXBuilders.createWorld();

    public PowerSpikeRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.15F;
        this.shadowStrength = 0.75F;
    }

    @Override
    public ResourceLocation getTextureLocation(PowerSpike entity) {
        return POWER_SPIKE.getTexture();
    }

    @Override
    public void render(PowerSpike entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {

        poseStack.pushPose();

        int frame = Mth.floor(entity.rotation * 16f);
        boolean flash = entity.tickCount % 15 <= 1;
        float uMin = (float)(frame * 16) / 256.0F;
        float uMax = (float)(frame * 16 + 16) / 256.0F;
        float vMin = flash ? 0.5F : 0F;
        float vMax = flash ? 1F : 0.5F;

        //float angle = entity.getTravel(partialTicks) * 2F;

        poseStack.translate(0, 0.1, 0);
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        //poseStack.mulPose(new Quaternionf().rotateZ(angle));

        var deliciousSoul = LodestoneRenderTypes.TRANSPARENT_TEXTURE.apply(POWER_SPIKE);
        BUILDER.setRenderType(deliciousSoul).setLight(RenderHelper.FULL_BRIGHT).setUV(uMin, vMin, uMax, vMax).setAlpha(0.65f).renderQuad(poseStack, 0.25f);

        poseStack.popPose();

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }
}