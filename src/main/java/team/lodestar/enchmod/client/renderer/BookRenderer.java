package team.lodestar.enchmod.client.renderer;

import com.google.gson.JsonParseException;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.math.Axis;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.*;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.client.model.BookModel;
import team.lodestar.enchmod.registry.client.ModModels;
import team.lodestar.enchmod.registry.client.ModRenderTypes;
import team.lodestar.lodestone.systems.model.geo.data.GeoBone;

import java.io.IOException;
import java.lang.Math;

import static com.mojang.blaze3d.platform.GlConst.GL_DRAW_FRAMEBUFFER;

/**
 * Orthographic enchantment book renderer
 */
public class BookRenderer {
    public static BookRenderer INSTANCE;
    public static final Vector2ic ORTHO_BOOK_SIZE = new Vector2i(129, 65); // Book size when open is 129x65px
    public static final int TARGET_PADDING_ABOVE = 70;
    public static final int TARGET_PADDING_SIDES = 2;

    private static final float CLOSED_PAGE_ANGLE = 0.0f;
    private static final float OPEN_LEFT_PAGE_ANGLE = -90.0f;
    private static final float OPEN_RIGHT_PAGE_ANGLE = 90.0f;
    private static final int SIMULTANEOUS_FLIPS = 6;
    private static final float SETTLE_ANGLE_EPSILON = 2.0f;

    private static RenderTarget target = new TextureTarget(getTargetSize().x(), getTargetSize().y(), true, Minecraft.ON_OSX);

    private static final ResourceLocation POST_CHAIN_LOCATION = EnchMod.path("shaders/post/book_outline.json");
    private static PostChain postChain;
    private static EffectInstance[] effects;

    public static void render(float openProgress, int currentSpread, int targetSpread, float pageTurnProgress) {
        DeltaTracker deltaTracker = Minecraft.getInstance().timer;
        Matrix4f oldProjMat = RenderSystem.getProjectionMatrix();

        target.setClearColor(0, 0, 0, 0);
        target.clear(Minecraft.ON_OSX);
        Minecraft mc = Minecraft.getInstance();
        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();

        Matrix4fStack matrix4fstack = RenderSystem.getModelViewStack();
        matrix4fstack.pushMatrix();
        matrix4fstack.set(getModelViewMatrix());

        RenderSystem.applyModelViewMatrix();
        RenderSystem.setProjectionMatrix(getProjectionMatrix(), VertexSorting.ORTHOGRAPHIC_Z);

        PoseStack poseStack = new PoseStack();
        poseStack.mulPose(Axis.XP.rotationDegrees(-90));

        float deg = -45f;
        float zScale = (float) (1.0f/Math.cos(Math.toRadians(deg)));

        poseStack.scale(16, 16, 16 * zScale);
        poseStack.translate(0, 10, 0);

        BookModel book = ModModels.BOOK;

        GeoBone root = book.getRootBone();
        root.setRotation(180 + deg, 0, 0);

        GeoBone bindyBit = root.getChild("bindy_bit");
        GeoBone cover = bindyBit.getChild("cover");
        GeoBone pagesBone = bindyBit.getChild("pages");

        float open = smoothstep(smoothstep(openProgress));

        bindyBit.setRotation(0, 0, Mth.lerp(open, 0.0f, -90.0f));
        cover.setRotation(0, 0, Mth.lerp(open, 0.0f, -90.0f));

        float spineOffsetX = Mth.lerp(open, 2.7f, 0.0f);
        float spineOffsetY = Mth.lerp(open, 2.5f, 0.0f);
        pagesBone.setOffset(-spineOffsetX, -spineOffsetY, 0f);

        applyPageFlip(book.getPages(), currentSpread, targetSpread, pageTurnProgress, open);

        RenderType bookRenderType = ModRenderTypes.ORTHO_BOOK;
        book.render(poseStack, bookRenderType, bufferSource);
        bufferSource.endBatch(bookRenderType);

        root.renderBatchedCustomParts(poseStack, bufferSource);
        bufferSource.endBatch();

        matrix4fstack.popMatrix();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.setProjectionMatrix(oldProjMat, VertexSorting.ORTHOGRAPHIC_Z);
        Minecraft.getInstance().getMainRenderTarget().bindWrite(true);
        renderOutlinePass(deltaTracker);
        Minecraft.getInstance().getMainRenderTarget().bindWrite(true);
    }

    private static void applyPageSpread(GeoBone[] pages, int spread, float open, boolean hideInterior) {
        int n = pages.length;
        if (n == 0) return;

        spread = Mth.clamp(spread, 1, n - 1);

        for (int i = 0; i < n; i++) {
            float angle = i < spread ? OPEN_LEFT_PAGE_ANGLE : OPEN_RIGHT_PAGE_ANGLE;
            pages[i].setHidden(hideInterior && i != spread - 1 && i != spread);
            pages[i].setRotation(0, 0, Mth.lerp(open, CLOSED_PAGE_ANGLE, angle));
        }
    }

    private static void applyPageFlip(GeoBone[] pages, int currentSpread, int targetSpread, float t, float open) {
        int n = pages.length;
        if (n == 0) {
            return;
        }

        currentSpread = Mth.clamp(currentSpread, 1, n - 1);
        targetSpread = Mth.clamp(targetSpread, 1, n - 1);
        t = Mth.clamp(t, 0.0f, 1.0f);

        if (currentSpread == targetSpread || t >= 1.0f) {
            applyPageSpread(pages, targetSpread, open, true);
            return;
        }

        int dir = Integer.compare(targetSpread, currentSpread);
        int flips = Math.abs(targetSpread - currentSpread);
        float stagger = 1.0f/Mth.clamp(SIMULTANEOUS_FLIPS, 1, flips);
        float progress = t * (1.0f+(flips-1)*stagger);

        int[] state = new int[n];
        int leftTop = -1, rightTop = -1;

        for (int i = 0; i < n; i++) {
            int seq = dir > 0 ? (i - currentSpread) : (currentSpread - 1 - i);
            boolean moving = seq >= 0 && seq < flips;

            float local;
            if (moving) {
                float swept = Mth.clamp(progress-seq*stagger, 0.0f, 1.0f);
                local = dir > 0 ? swept : 1.0f-swept;
            } else {
                local = i < currentSpread ? 1.0f : 0.0f;
            }

            float turn = smoothstep(smoothstep(local));
            float pageAngle = Mth.lerp(turn, OPEN_RIGHT_PAGE_ANGLE, OPEN_LEFT_PAGE_ANGLE);

            boolean restingLeft  = pageAngle <= OPEN_LEFT_PAGE_ANGLE + SETTLE_ANGLE_EPSILON;
            boolean restingRight = pageAngle >= OPEN_RIGHT_PAGE_ANGLE - SETTLE_ANGLE_EPSILON;

            if (!restingLeft && !restingRight) {
                pages[i].setRotation(0, 0, Mth.lerp(open, CLOSED_PAGE_ANGLE, pageAngle));
                state[i] = 0;
            } else {
                boolean onLeft = restingLeft;
                pages[i].setRotation(0, 0, Mth.lerp(open, CLOSED_PAGE_ANGLE, onLeft ? OPEN_LEFT_PAGE_ANGLE : OPEN_RIGHT_PAGE_ANGLE));
                if (onLeft) {
                    state[i] = 1;
                    leftTop = Math.max(leftTop, i);
                } else {
                    state[i] = -1;
                    rightTop = rightTop == -1 ? i : Math.min(rightTop, i);
                }
            }
        }

        for (int i = 0; i < n; i++) {
            pages[i].setHidden(state[i] != 0);
        }
        if (leftTop  >= 0) pages[leftTop].setHidden(false);
        if (rightTop >= 0) pages[rightTop].setHidden(false);
    }

    public static boolean[] computeVisibleLeaves(int leafCount, int currentSpread, int targetSpread, float t) {
        boolean[] visible = new boolean[leafCount];
        if (leafCount == 0) {
            return visible;
        }

        currentSpread = Mth.clamp(currentSpread, 1, leafCount - 1);
        targetSpread = Mth.clamp(targetSpread, 1, leafCount - 1);
        t = Mth.clamp(t, 0f, 1f);

        if (currentSpread == targetSpread || t >= 1f) {
            if (targetSpread - 1 >= 0) visible[targetSpread - 1] = true;
            if (targetSpread < leafCount) visible[targetSpread] = true;
            return visible;
        }

        int dir   = Integer.compare(targetSpread, currentSpread);
        int flips = Math.abs(targetSpread - currentSpread);
        float stagger  = 1f / Mth.clamp(SIMULTANEOUS_FLIPS, 1, flips);
        float progress = t * (1f + (flips - 1) * stagger);

        int leftTop = -1, rightTop = -1;
        for (int i = 0; i < leafCount; i++) {
            int seq = dir > 0 ? (i - currentSpread) : (currentSpread - 1 - i);
            boolean moving = seq >= 0 && seq < flips;

            float local;
            if (moving) {
                float swept = Mth.clamp(progress - seq * stagger, 0f, 1f);
                local = dir > 0 ? swept : 1f - swept;
            } else {
                local = i < currentSpread ? 1f : 0f;
            }

            float turn = smoothstep(smoothstep(local));
            float pageAngle = Mth.lerp(turn, OPEN_RIGHT_PAGE_ANGLE, OPEN_LEFT_PAGE_ANGLE);
            boolean restingLeft  = pageAngle <= OPEN_LEFT_PAGE_ANGLE + SETTLE_ANGLE_EPSILON;
            boolean restingRight = pageAngle >= OPEN_RIGHT_PAGE_ANGLE - SETTLE_ANGLE_EPSILON;

            if (!restingLeft && !restingRight) {
                visible[i] = true;
            } else if (restingLeft) {
                leftTop = Math.max(leftTop, i);
            } else {
                rightTop = rightTop == -1 ? i : Math.min(rightTop, i);
            }
        }
        if (leftTop  >= 0) visible[leftTop]  = true;
        if (rightTop >= 0) visible[rightTop] = true;
        return visible;
    }

    public static boolean isSpreadVisible(int leafCount, int currentSpread, int targetSpread, float t, int spread) {
        boolean[] visible = computeVisibleLeaves(leafCount, currentSpread, targetSpread, t);
        boolean leftFaceVisible  = spread - 1 >= 0 && spread - 1 < leafCount && visible[spread - 1];
        boolean rightFaceVisible = spread >= 0 && spread < leafCount && visible[spread];
        return leftFaceVisible || rightFaceVisible;
    }

    private static float smoothstep(float x) {
        x = Mth.clamp(x, 0f, 1f);
        return x * x * (3f - 2f * x);
    }

    private static void loadPostChain() {
        if (postChain != null) {
            postChain.close();
            postChain = null;
        }

        try {
            postChain = new PostChain(
                    Minecraft.getInstance().getTextureManager(),
                    Minecraft.getInstance().getResourceManager(),
                    getTarget(),
                    POST_CHAIN_LOCATION
            );
            postChain.resize(getTargetSize().x(), getTargetSize().y());
            effects = postChain.passes.stream().map(PostPass::getEffect).toArray(EffectInstance[]::new);
        } catch (IOException | JsonParseException e) {
            EnchMod.LOGGER.error("Failed to load post-processing shader: ", e);
        }
    }

    private static void renderOutlinePass(DeltaTracker deltaTracker) {
        if (postChain == null) {
            loadPostChain();
        }
        if (postChain == null) return;

        postChain.process(deltaTracker.getGameTimeDeltaPartialTick(false));
        GlStateManager._glBindFramebuffer(GL_DRAW_FRAMEBUFFER, Minecraft.getInstance().getMainRenderTarget().frameBufferId);
    }

    public static RenderTarget getTarget() {
        return target;
    }

    public static Matrix4f getProjectionMatrix() {
        Matrix4f matrix4f = new Matrix4f();
        return matrix4f.ortho(-65, getTargetSize().x()-65, -37, getTargetSize().y()-37, 0.005f, 1000.0f);
    }

    public static Matrix4f getModelViewMatrix() {
        Matrix4f matrix4f = new Matrix4f();
        matrix4f.identity();
        return matrix4f;
    }

    public static Vector2ic getTargetSize() {
        return new Vector2i(ORTHO_BOOK_SIZE.x() + TARGET_PADDING_SIDES, ORTHO_BOOK_SIZE.y() + TARGET_PADDING_ABOVE);
    }
}