package team.lodestar.enchmod.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.entity.DeliciousSoul;
import team.lodestar.enchmod.common.entity.FleshChunk;
import team.lodestar.lodestone.helpers.AngleHelper;
import team.lodestar.lodestone.helpers.RenderHelper;
import team.lodestar.lodestone.registry.client.LodestoneRenderTypes;
import team.lodestar.lodestone.systems.rendering.VFXBuilders;
import team.lodestar.lodestone.systems.rendering.cube.CubeVertexData;
import team.lodestar.lodestone.systems.rendering.rendeertype.RenderTypeToken;

public class FleshChunkRenderer extends EntityRenderer<FleshChunk> {
    private static final RenderTypeToken FLESH_CHUNK = RenderTypeToken.createToken(EnchMod.path("textures/entity/flesh_chunk.png"));
    private static final VFXBuilders.WorldVFXBuilder BUILDER = VFXBuilders.createWorld();

    public FleshChunkRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.15F;
        this.shadowStrength = 0.75F;
    }

    @Override
    public ResourceLocation getTextureLocation(FleshChunk entity) {
        return FLESH_CHUNK.getTexture();
    }

    @Override
    public void render(FleshChunk entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {

        poseStack.pushPose();

        int frame = Mth.floor(entity.rotation);
        float uMin = (float)(frame * 8) / 40.0F;
        float uMax = (float)(frame * 8 + 8) / 40.0F;
        float vMin = 0F;
        float vMax = 1F;

        //float angle = entity.getTravel(partialTicks) * 2F;

        poseStack.translate(0, 0.1, 0);
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        //poseStack.mulPose(new Quaternionf().rotateZ(angle));

        var deliciousSoul = LodestoneRenderTypes.TRANSPARENT_TEXTURE.apply(FLESH_CHUNK);
        BUILDER.setRenderType(deliciousSoul).setLight(RenderHelper.FULL_BRIGHT).setUV(uMin, vMin, uMax, vMax).setAlpha(0.75f).renderQuad(poseStack, 0.25f);

        poseStack.popPose();

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }
}