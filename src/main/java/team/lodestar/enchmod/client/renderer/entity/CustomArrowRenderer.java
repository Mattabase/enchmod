package team.lodestar.enchmod.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import it.unimi.dsi.fastutil.objects.AbstractObject2BooleanMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanArrayMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.projectile.AbstractArrow;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.client.renderer.layer.BombArrowLayer;
import team.lodestar.enchmod.common.data.attachment.projectile.ArrowProjectileData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

public class CustomArrowRenderer {

    public record ArrowType(String name, int length, int width, int fletchingSize) {

    }

    public static final AbstractObject2BooleanMap<ResourceLocation> TEXTURE_STATUS = new Object2BooleanArrayMap<>();

    public static final ArrowType DEFAULT = new ArrowType("default", 16, 5, 5);

    public static final ArrowType HEAVY = new ArrowType("heavy", 18, 6, 6);
    public static final ArrowType NAILING = new ArrowType("nailing", 19, 5, 5);
    public static final ArrowType SPLINTERING = new ArrowType("splintering", 5, 2, 3);

    public static final ArrowType HEAVY_NAILING = new ArrowType("heavy_nailing", 23, 6, 7);
    public static final ArrowType HEAVY_SPLINTERING = new ArrowType("heavy_splintering", 3, 3, 3);
    public static final ArrowType SPLINTERING_NAILING = new ArrowType("splintering_nailing", 5, 2, 2);

    public static final ArrowType HEAVY_SPLINTERING_NAILING = new ArrowType("heavy_splintering_nailing", 6, 3, 3);

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static boolean render(ArrowRenderer original, AbstractArrow entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        ArrowProjectileData data = entity.getData(ModAttachmentTypes.ARROW_PROJECTILE_DATA);
        var visualData = data.visualData;
        if (!visualData.isHeavy && !visualData.isNailing && !visualData.isSplintering && !visualData.isBubble && !visualData.isAcid && !visualData.isBomb) {
            return false;
        }

        var texture = original.getTextureLocation(entity);
        var type = getPermutation(visualData.isHeavy, visualData.isNailing, visualData.isSplintering);
        float arrowLength = type.length;
        float arrowWidth = type.width;
        float fletchingSize = type.fletchingSize;
        var arrowPath = texture.getPath();
        var arrowName = arrowPath.substring(arrowPath.lastIndexOf("/") + 1);
        var newName = type.name + "_" + arrowName;
        texture = texture.withPath(s -> s.replace(arrowName, newName));
        if (texture.getNamespace().equals("minecraft")) {
            texture = ResourceLocation.fromNamespaceAndPath("enchmod", texture.getPath());
        }
        if (!TEXTURE_STATUS.containsKey(texture)) {
            var resourceManager = Minecraft.getInstance().getResourceManager();
            boolean isReal = resourceManager.getResource(texture).isPresent();
            TEXTURE_STATUS.put(texture, isReal);
            if (!isReal) {
                EnchMod.LOGGER.warn("Arrow Renderer: {} is missing a proper texture for enchantment created arrow variants. If this is your mod, please submit a Pull Request to add in the missing textures. Thank you", original.getClass());
            }
        }
        if (!TEXTURE_STATUS.getBoolean(texture)) {
            //Use the regular texture as a failsafe
            texture = original.getTextureLocation(entity);
        }
        var vertexConsumer = buffer.getBuffer(RenderType.entityCutout(texture));
        renderArrow(entity, poseStack, vertexConsumer, packedLight, partialTicks, arrowLength, arrowWidth, fletchingSize);
        if (visualData.isBubble) {
            SoftAndWetBubbleRenderer.renderBubble(original.entityRenderDispatcher, poseStack, entity, 0.35f);
        }
        if (visualData.isBomb) {
            BombArrowLayer.renderBomb(original.entityRenderDispatcher, poseStack, entity, 0.3f);
        }
        return true;
    }

    @SuppressWarnings("SuspiciousNameCombination")
    private static void renderArrow(AbstractArrow entity, PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, float partialTicks,
                                    float arrowLength, float arrowWidth, float fletchingSize) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTicks, entity.yRotO, entity.getYRot()) - 90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(partialTicks, entity.xRotO, entity.getXRot())));
        float f9 = (float) entity.shakeTime - partialTicks;
        if (f9 > 0.0F) {
            float f10 = -Mth.sin(f9 * 3.0F) * f9;
            poseStack.mulPose(Axis.ZP.rotationDegrees(f10));
        }

        poseStack.mulPose(Axis.XP.rotationDegrees(45.0F));
        poseStack.scale(0.05625F, 0.05625F, 0.05625F);
        poseStack.translate(-4.0F, 0.0F, 0.0F);
        PoseStack.Pose pose = poseStack.last();

        int textureSize = 32;
        float arrowLeft = 0.0F;
        float arrowRight = arrowLength / textureSize;
        float arrowTop = 0.0F;
        float arrowBottom = arrowWidth / textureSize;

        float fletchingLeft = 0.0F;
        float fletchingRight = fletchingSize / textureSize;
        float fletchingTop = arrowWidth / textureSize;
        float fletchingBottom = fletchingTop + fletchingRight;

        float halfLength = arrowLength / 2;
        float halfWidth = arrowWidth / 2;
        float halfSize = fletchingSize / 2;
        float fletchingOffset = -halfLength + 1;
        vertex(pose, vertexConsumer, fletchingOffset, -halfSize, -halfSize, fletchingLeft, fletchingTop, -1, 0, 0, packedLight);
        vertex(pose, vertexConsumer, fletchingOffset, -halfSize, halfSize, fletchingRight, fletchingTop, -1, 0, 0, packedLight);
        vertex(pose, vertexConsumer, fletchingOffset, halfSize, halfSize, fletchingRight, fletchingBottom, -1, 0, 0, packedLight);
        vertex(pose, vertexConsumer, fletchingOffset, halfSize, -halfSize, fletchingLeft, fletchingBottom, -1, 0, 0, packedLight);
        vertex(pose, vertexConsumer, fletchingOffset, halfSize, -halfSize, fletchingLeft, fletchingTop, 1, 0, 0, packedLight);
        vertex(pose, vertexConsumer, fletchingOffset, halfSize, halfSize, fletchingRight, fletchingTop, 1, 0, 0, packedLight);
        vertex(pose, vertexConsumer, fletchingOffset, -halfSize, halfSize, fletchingRight, fletchingBottom, 1, 0, 0, packedLight);
        vertex(pose, vertexConsumer, fletchingOffset, -halfSize, -halfSize, fletchingLeft, fletchingBottom, 1, 0, 0, packedLight);

        for (int j = 0; j < 4; j++) {
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            vertex(pose, vertexConsumer, -halfLength, -halfWidth, 0, arrowLeft, arrowTop, 0, 1, 0, packedLight);
            vertex(pose, vertexConsumer, halfLength, -halfWidth, 0, arrowRight, arrowTop, 0, 1, 0, packedLight);
            vertex(pose, vertexConsumer, halfLength, halfWidth, 0, arrowRight, arrowBottom, 0, 1, 0, packedLight);
            vertex(pose, vertexConsumer, -halfLength, halfWidth, 0, arrowLeft, arrowBottom, 0, 1, 0, packedLight);
        }
        poseStack.popPose();
    }

    private static void vertex(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            float x,
            float y,
            float z,
            float u,
            float v,
            int normalX,
            int normalY,
            int normalZ,
            int packedLight
    ) {
        consumer.addVertex(pose, x, y, z)
                .setColor(-1)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(packedLight)
                .setNormal(pose, (float) normalX, (float) normalZ, (float) normalY);
    }

    public static ArrowType getPermutation(boolean isHeavy, boolean isNailing, boolean isSplintering) {
        if (isHeavy && isNailing && isSplintering) {
            return HEAVY_SPLINTERING_NAILING;
        }

        if (isHeavy && isNailing) {
            return HEAVY_NAILING;
        }
        if (isHeavy && isSplintering) {
            return HEAVY_SPLINTERING;
        }
        if (isNailing && isSplintering) {
            return SPLINTERING_NAILING;
        }

        if (isHeavy) {
            return HEAVY;
        }
        if (isNailing) {
            return NAILING;
        }
        if (isSplintering) {
            return SPLINTERING;
        }

        return DEFAULT;
    }
}