package team.lodestar.enchmod.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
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
    }

    @Override
    public ResourceLocation getTextureLocation(FleshChunk entity) {
        return FLESH_CHUNK.getTexture();
    }

    @Override
    public void render(FleshChunk entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {

        poseStack.pushPose();

        poseStack.translate(0, 0.2, 0);
        Vector3f angles = entity.getPosition(partialTicks).scale(-4.0F).toVector3f();
        poseStack.mulPose(new Quaternionf().rotateLocalX(angles.z()).rotateLocalZ(angles.x()));

        var fleshChunk = LodestoneRenderTypes.TRANSPARENT_TEXTURE.apply(FLESH_CHUNK);

        BUILDER.setRenderType(fleshChunk).setLight(packedLight)
                .renderCube(poseStack, CubeVertexData.makeCubePositions(0.2f))
                .setAlpha(0.5f).renderCube(poseStack, CubeVertexData.makeCubePositions(0.4f));

        poseStack.popPose();

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }
}