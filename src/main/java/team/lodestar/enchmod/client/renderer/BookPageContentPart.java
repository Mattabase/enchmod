package team.lodestar.enchmod.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.joml.Matrix4f;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;
import team.lodestar.enchmod.registry.client.ModRenderTypes;
import team.lodestar.lodestone.systems.model.geo.data.IBatchedRenderableModelPart;
import team.lodestar.lodestone.systems.rendering.rendeertype.RenderTypeToken;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

public class BookPageContentPart implements IBatchedRenderableModelPart<BookPageContentPart> {
    private static final float PX = 1.0f / 16.0f;

    private static final float PAGE_X0 = 9.5f * PX;
    private static final float PAGE_Z0 = -30.0f * PX;
    private static final float PAGE_Y = 5.5f * PX;

    private static final float SLOT_PITCH = 18.0f * PX;
    private static final float SLOT_SIZE = 16.0f * PX;
    private static final float SURFACE_EPSILON = 0.025f;

    private static final int SLOTS_PER_PAGE = 9;
    private static final int COLUMNS = 3;

    private final Supplier<List<Optional<EnchantmentBrick>>> bricks;
    private final Supplier<List<BookPageDecal>> decals;
    private final int firstSlot;
    private final boolean backFace;
    private final boolean flipX;
    private final int xOffsetPixels;
    private final int zOffsetPixels;

    public BookPageContentPart(Supplier<List<Optional<EnchantmentBrick>>> bricks, Supplier<List<BookPageDecal>> decals, int firstSlot, boolean backFace, boolean flipX, int xOffsetPixels, int zOffsetPixels) {
        this.bricks = bricks;
        this.decals = decals;
        this.firstSlot = firstSlot;
        this.backFace = backFace;
        this.flipX = flipX;
        this.xOffsetPixels = xOffsetPixels;
        this.zOffsetPixels = zOffsetPixels;
    }

    @Override
    public void render(PoseStack poseStack, VertexConsumer vertexConsumer, VertexFormat vertexFormat, VertexFormat.Mode mode) {
    }

    @Override
    public void renderBatched(PoseStack poseStack, MultiBufferSource.BufferSource bufferSource) {
        renderDecals(poseStack, bufferSource);
        renderBricks(poseStack, bufferSource);
    }

    private void renderBricks(PoseStack poseStack, MultiBufferSource.BufferSource bufferSource) {
        List<Optional<EnchantmentBrick>> list = bricks.get();

        for (int localIndex = 0; localIndex < SLOTS_PER_PAGE; localIndex++) {
            int brickIndex = firstSlot + localIndex;
            Optional<EnchantmentBrick> optional = Optional.empty();

            if (list != null && brickIndex >= 0 && brickIndex < list.size()) {
                optional = list.get(brickIndex);
            }

            if (optional.isEmpty()) {
                continue;
            }

            EnchantmentBrick brick = optional.get();
            TextureAtlasSprite sprite = Minecraft.getInstance().getGuiSprites().getSprite(brick.icon());
            RenderType renderType = ModRenderTypes.DECAL.apply(RenderTypeToken.createToken(sprite.atlasLocation())).getRenderType();
            VertexConsumer vertexConsumer = bufferSource.getBuffer(renderType);

            float width = brick.shape().getWidthInPixels() * PX;
            float height = SLOT_SIZE;
            float[] bounds = getSlotBounds(localIndex, brick.shape().getWidthInSlots(), width, height, 0, 0);
            float y = PAGE_Y + (backFace ? -SURFACE_EPSILON : SURFACE_EPSILON);

            drawQuadOnPage(poseStack, vertexConsumer, bounds[0], bounds[1], bounds[2], bounds[3], y, sprite.getU0(), sprite.getV0(), sprite.getU1(), sprite.getV1(), backFace);
        }
    }

    private void renderDecals(PoseStack poseStack, MultiBufferSource.BufferSource bufferSource) {
        List<BookPageDecal> list = decals.get();
        if (list == null || list.isEmpty()) {
            return;
        }

        for (BookPageDecal decal : list) {
            if (decal.slot() < firstSlot || decal.slot() >= firstSlot + SLOTS_PER_PAGE) {
                continue;
            }

            int localIndex = decal.slot() - firstSlot;
            TextureAtlasSprite sprite = Minecraft.getInstance().getGuiSprites().getSprite(decal.texture());
            RenderType renderType = ModRenderTypes.DECAL.apply(RenderTypeToken.createToken(sprite.atlasLocation())).getRenderType();
            VertexConsumer vertexConsumer = bufferSource.getBuffer(renderType);

            float width = decal.width() * PX;
            float height = decal.height() * PX;
            float[] bounds = getSlotBounds(localIndex, Math.max(1, MthCeilPixelsToSlots(decal.width())), width, height, decal.localXOffset(), decal.localYOffset());
            float y = PAGE_Y + (backFace ? -SURFACE_EPSILON * 0.75f : SURFACE_EPSILON * 0.75f);

            float u0 = lerp(sprite.getU0(), sprite.getU1(), decal.uOffset() / (float) decal.spriteWidth());
            float v0 = lerp(sprite.getV0(), sprite.getV1(), decal.vOffset() / (float) decal.spriteHeight());
            float u1 = lerp(sprite.getU0(), sprite.getU1(), (decal.uOffset() + decal.width()) / (float) decal.spriteWidth());
            float v1 = lerp(sprite.getV0(), sprite.getV1(), (decal.vOffset() + decal.height()) / (float) decal.spriteHeight());

            drawQuadOnPage(poseStack, vertexConsumer, bounds[0], bounds[1], bounds[2], bounds[3], y, u0, v0, u1, v1, backFace);
        }
    }

    private float[] getSlotBounds(int localIndex, int widthInSlots, float width, float height, int localXOffsetPixels, int localZOffsetPixels) {
        int row = localIndex / COLUMNS;
        int col = localIndex % COLUMNS;

        float x;
        if (flipX) {
            x = PAGE_X0 + (COLUMNS - col - widthInSlots) * SLOT_PITCH + (xOffsetPixels + localXOffsetPixels) * PX;
        } else {
            x = PAGE_X0 + col * SLOT_PITCH + (xOffsetPixels + localXOffsetPixels) * PX;
        }

        float z = PAGE_Z0 + row * SLOT_PITCH + (zOffsetPixels + localZOffsetPixels) * PX;
        return new float[]{x, z, x + width, z + height};
    }

    private static int MthCeilPixelsToSlots(int pixels) {
        return Math.max(1, (pixels + 17) / 18);
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static void drawQuadOnPage(PoseStack poseStack, VertexConsumer vc, float x0, float z0, float x1, float z1, float y, float u0, float v0, float u1, float v1, boolean backFace) {
        Matrix4f matrix = poseStack.last().pose();

        if (!backFace) {
            vc.addVertex(matrix, x0, y, z1).setUv(u0, v1).setColor(255, 255, 255, 255);
            vc.addVertex(matrix, x1, y, z1).setUv(u1, v1).setColor(255, 255, 255, 255);
            vc.addVertex(matrix, x1, y, z0).setUv(u1, v0).setColor(255, 255, 255, 255);
            vc.addVertex(matrix, x0, y, z0).setUv(u0, v0).setColor(255, 255, 255, 255);
        } else {
            vc.addVertex(matrix, x1, y, z1).setUv(u0, v1).setColor(255, 255, 255, 255);
            vc.addVertex(matrix, x0, y, z1).setUv(u1, v1).setColor(255, 255, 255, 255);
            vc.addVertex(matrix, x0, y, z0).setUv(u1, v0).setColor(255, 255, 255, 255);
            vc.addVertex(matrix, x1, y, z0).setUv(u0, v0).setColor(255, 255, 255, 255);
        }
    }

    @Override
    public BookPageContentPart copy() {
        return new BookPageContentPart(this.bricks, this.decals, this.firstSlot, this.backFace, this.flipX, this.xOffsetPixels, this.zOffsetPixels);
    }
}