package team.lodestar.enchmod.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import team.lodestar.enchmod.client.screen.enchanting.NewEnchantingTableScreen;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;
import team.lodestar.enchmod.registry.client.ModRenderTypes;
import team.lodestar.lodestone.helpers.ColorHelper;
import team.lodestar.lodestone.modules.core.easing.Easing;
import team.lodestar.lodestone.systems.model.geo.data.IBatchedRenderableModelPart;
import team.lodestar.lodestone.systems.rendering.rendeertype.RenderTypeToken;

import java.awt.Color;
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

    private static final int CURSE_TEXTURE_WIDTH = 128;
    private static final int CURSE_TEXTURE_HEIGHT = 128;
    private static final Color CURSE_RED = new Color(183, 34, 27);
    private static final Color CURSE_ORANGE = new Color(255, 163, 132);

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

            if (brick.isCurse()) {
                renderCurseBrick(poseStack, bufferSource, brick, localIndex);
            } else {
                renderNormalBrick(poseStack, bufferSource, brick, localIndex);
            }
        }
    }

    private void renderNormalBrick(PoseStack poseStack, MultiBufferSource.BufferSource bufferSource, EnchantmentBrick brick, int localIndex) {
        TextureAtlasSprite sprite = Minecraft.getInstance().getGuiSprites().getSprite(brick.icon());
        RenderType renderType = ModRenderTypes.DECAL.apply(RenderTypeToken.createToken(sprite.atlasLocation())).getRenderType();
        VertexConsumer vertexConsumer = bufferSource.getBuffer(renderType);

        float width = brick.shape().getWidthInPixels() * PX;
        float height = SLOT_SIZE;
        float[] bounds = getSlotBounds(localIndex, brick.shape().getWidthInSlots(), width, height, 0, 0);
        float y = PAGE_Y + (backFace ? -SURFACE_EPSILON : SURFACE_EPSILON);

        drawQuadOnPage(poseStack, vertexConsumer, bounds[0], bounds[1], bounds[2], bounds[3], y, sprite.getU0(), sprite.getV0(), sprite.getU1(), sprite.getV1(), backFace, Color.WHITE, 1.0f);
    }

    private void renderCurseBrick(PoseStack poseStack, MultiBufferSource.BufferSource bufferSource, EnchantmentBrick brick, int localIndex) {
        TextureAtlasSprite sprite = Minecraft.getInstance().getGuiSprites().getSprite(brick.icon());
        RenderType renderType = ModRenderTypes.DECAL.apply(RenderTypeToken.createToken(sprite.atlasLocation())).getRenderType();
        VertexConsumer vertexConsumer = bufferSource.getBuffer(renderType);

        int widthPixels = brick.shape().getWidthInPixels();
        int expandedWidthPixels = widthPixels + 16;
        int expandedHeightPixels = 32;

        float[] normalBounds = getSlotBounds(localIndex, brick.shape().getWidthInSlots(), widthPixels * PX, SLOT_SIZE, 0, 0);
        float x0 = normalBounds[0] - 8.0f * PX;
        float z0 = normalBounds[1] - 8.0f * PX;
        float x1 = x0 + expandedWidthPixels * PX;
        float z1 = z0 + expandedHeightPixels * PX;
        float y = PAGE_Y + (backFace ? -SURFACE_EPSILON : SURFACE_EPSILON);

        float time = 0.0f;
        if (Minecraft.getInstance().level != null) {
            time = Minecraft.getInstance().level.getGameTime() + Minecraft.getInstance().getTimer().getGameTimeDeltaTicks();
        }

        float localTime = time - ((xOffsetPixels + zOffsetPixels + localIndex * 18) / 16.0f);

        float alpha1 = NewEnchantingTableScreen.getCurseAlphaValue(localTime, 0.0f);
        float alpha2 = NewEnchantingTableScreen.getCurseAlphaValue(localTime, 0.75f);
        Color color1 = ColorHelper.colorLerp(Easing.LINEAR, NewEnchantingTableScreen.getCurseColorValue(localTime, 0.0f), CURSE_RED, CURSE_ORANGE);
        Color color2 = ColorHelper.colorLerp(Easing.LINEAR, NewEnchantingTableScreen.getCurseColorValue(localTime, 0.75f), CURSE_RED, CURSE_ORANGE);

        boolean swap = localTime % 30.0f > 15.0f;
        int vBack = swap ? 64 : 32;
        int vFront = swap ? 32 : 64;
        float alphaBack = swap ? alpha1 : alpha2;
        float alphaFront = swap ? alpha2 : alpha1;
        Color colorBack = swap ? color1 : color2;
        Color colorFront = swap ? color2 : color1;

        drawCurseLayer(poseStack, vertexConsumer, sprite, x0, z0, x1, z1, y, 0, 0, expandedWidthPixels, expandedHeightPixels, CURSE_RED, 1.0f);
        drawCurseLayer(poseStack, vertexConsumer, sprite, x0, z0, x1, z1, y, 0, vBack, expandedWidthPixels, expandedHeightPixels, colorBack, alphaBack);
        drawCurseLayer(poseStack, vertexConsumer, sprite, x0, z0, x1, z1, y, 0, vFront, expandedWidthPixels, expandedHeightPixels, colorFront, alphaFront);
    }

    private void drawCurseLayer(PoseStack poseStack, VertexConsumer vertexConsumer, TextureAtlasSprite sprite, float x0, float z0, float x1, float z1, float y, int uPixels, int vPixels, int widthPixels, int heightPixels, Color color, float alpha) {
        float u0 = Mth.lerp(uPixels / (float) CURSE_TEXTURE_WIDTH, sprite.getU0(), sprite.getU1());
        float v0 = Mth.lerp(vPixels / (float) CURSE_TEXTURE_HEIGHT, sprite.getV0(), sprite.getV1());
        float u1 = Mth.lerp((uPixels + widthPixels) / (float) CURSE_TEXTURE_WIDTH, sprite.getU0(), sprite.getU1());
        float v1 = Mth.lerp((vPixels + heightPixels) / (float) CURSE_TEXTURE_HEIGHT, sprite.getV0(), sprite.getV1());

        drawQuadOnPage(poseStack, vertexConsumer, x0, z0, x1, z1, y, u0, v0, u1, v1, backFace, color, alpha);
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
            float[] bounds = getSlotBounds(localIndex, Math.max(1, (decal.width() + 17) / 18), width, height, decal.localXOffset(), decal.localYOffset());
            float y = PAGE_Y + (backFace ? -SURFACE_EPSILON * 0.75f : SURFACE_EPSILON * 0.75f);

            float u0 = Mth.lerp(decal.uOffset() / (float) decal.spriteWidth(), sprite.getU0(), sprite.getU1());
            float v0 = Mth.lerp(decal.vOffset() / (float) decal.spriteHeight(), sprite.getV0(), sprite.getV1());
            float u1 = Mth.lerp((decal.uOffset() + decal.width()) / (float) decal.spriteWidth(), sprite.getU0(), sprite.getU1());
            float v1 = Mth.lerp((decal.vOffset() + decal.height()) / (float) decal.spriteHeight(), sprite.getV0(), sprite.getV1());

            drawQuadOnPage(poseStack, vertexConsumer, bounds[0], bounds[1], bounds[2], bounds[3], y, u0, v0, u1, v1, backFace, Color.WHITE, 1.0f);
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

    private static void drawQuadOnPage(PoseStack poseStack, VertexConsumer vc, float x0, float z0, float x1, float z1, float y, float u0, float v0, float u1, float v1, boolean backFace, Color color, float alpha) {
        Matrix4f matrix = poseStack.last().pose();

        int r = color.getRed();
        int g = color.getGreen();
        int b = color.getBlue();
        int a = Mth.floor(Mth.clamp(alpha, 0.0f, 1.0f) * 255.0f);

        if (!backFace) {
            vc.addVertex(matrix, x0, y, z1).setUv(u0, v1).setColor(r, g, b, a);
            vc.addVertex(matrix, x1, y, z1).setUv(u1, v1).setColor(r, g, b, a);
            vc.addVertex(matrix, x1, y, z0).setUv(u1, v0).setColor(r, g, b, a);
            vc.addVertex(matrix, x0, y, z0).setUv(u0, v0).setColor(r, g, b, a);
        } else {
            vc.addVertex(matrix, x1, y, z1).setUv(u0, v1).setColor(r, g, b, a);
            vc.addVertex(matrix, x0, y, z1).setUv(u1, v1).setColor(r, g, b, a);
            vc.addVertex(matrix, x0, y, z0).setUv(u1, v0).setColor(r, g, b, a);
            vc.addVertex(matrix, x1, y, z0).setUv(u0, v0).setColor(r, g, b, a);
        }
    }

    @Override
    public BookPageContentPart copy() {
        return new BookPageContentPart(this.bricks, this.decals, this.firstSlot, this.backFace, this.flipX, this.xOffsetPixels, this.zOffsetPixels);
    }
}