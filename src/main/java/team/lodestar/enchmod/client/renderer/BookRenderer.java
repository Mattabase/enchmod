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
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;
import team.lodestar.enchmod.registry.client.ModModels;
import team.lodestar.enchmod.registry.client.ModRenderTypes;
import team.lodestar.lodestone.systems.asset.ReloadListener;
import team.lodestar.lodestone.systems.model.geo.data.GeoBone;

import java.io.IOException;
import java.util.*;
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

    private static RenderTarget target = new TextureTarget(getTargetSize().x(), getTargetSize().y(), true, Minecraft.ON_OSX);

    private static final ResourceLocation POST_CHAIN_LOCATION = EnchMod.path("shaders/post/book_outline.json");
    private static PostChain postChain;
    private static EffectInstance[] effects;

    private static final ReloadListener reloadListener = new ReloadListener(BookRenderer::loadPostChain);

    public static void render(List<Optional<EnchantmentBrick>> currentBricks, List<Optional<EnchantmentBrick>> targetBricks, List<List<BookPageDecal>> pageDecals, float openProgress, int currentSpread, int targetSpread, float pageTurnProgress) {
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
        book.setPageContent(currentBricks, targetBricks, pageDecals, currentSpread, targetSpread);

        GeoBone root = book.getRootBone();
        root.setRotation(180 + deg, 0, 0);

        GeoBone bindyBit = root.getChild("bindy_bit");
        GeoBone cover = bindyBit.getChild("cover");
        GeoBone pagesBone = bindyBit.getChild("pages");

        float open = smoothstep(smoothstep(openProgress));

        bindyBit.setRotation(0, 0, Mth.lerp(open, 0.0f, -90.0f));
        cover.setRotation(0, 0, Mth.lerp(open, 0.0f, -90.0f));

        float closedPageSpineOffsetX = Mth.lerp(open, 2.7f, 0.0f);
        float closedPageSpineOffsetY = Mth.lerp(open, 2.5f, 0.0f);
        pagesBone.setOffset(-closedPageSpineOffsetX, -closedPageSpineOffsetY, 0.0f);

        GeoBone[] pageArray = book.getPages();

        if (openProgress < 0) {
            applyPageSpread(pageArray, currentSpread, open, false);
        } else {
            applyPageFlip(pageArray, currentSpread, targetSpread, pageTurnProgress, open);
        }

        RenderType bookRenderType = ModRenderTypes.ORTHO_BOOK;
        book.render(poseStack, bookRenderType, bufferSource);
        bufferSource.endBatch(bookRenderType);

        if (openProgress >= 0.0f) {
            root.renderBatchedCustomParts(poseStack, bufferSource);
            bufferSource.endBatch();
        }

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
            boolean leftStack = i < spread;
            float targetAngle = leftStack ? OPEN_LEFT_PAGE_ANGLE : OPEN_RIGHT_PAGE_ANGLE;
            float angle = Mth.lerp(open, CLOSED_PAGE_ANGLE, targetAngle);

            pages[i].setHidden(false);
            pages[i].setRotation(0, 0, angle);
        }

        if (hideInterior) {
            hideInteriorPages(pages, spread);
        }
    }

    private static void applyPageFlip(GeoBone[] pages, int currentSpread, int targetSpread, float t, float open) {
        int n = pages.length;
        if (n == 0) {
            return;
        }

        currentSpread = Mth.clamp(currentSpread, 1, n - 1);
        targetSpread = Mth.clamp(targetSpread, 1, n - 1);

        if (currentSpread == targetSpread || t >= 1.0f) {
            applyPageSpread(pages, targetSpread, open, true);
            return;
        }

        int dir = Integer.compare(targetSpread, currentSpread);
        int flips = Math.abs(targetSpread - currentSpread);

        float progress = Mth.clamp(t, 0.0f, 1.0f) * flips;
        int completed = Mth.clamp(Mth.floor(progress), 0, flips);
        float local = Mth.clamp(progress - completed, 0.0f, 1.0f);

        int visibleSpread = currentSpread + dir * completed;
        visibleSpread = Mth.clamp(visibleSpread, 1, n - 1);

        applyPageSpread(pages, visibleSpread, open, true);

        if (completed >= flips) {
            applyPageSpread(pages, targetSpread, open, true);
            return;
        }

        float turn = smoothstep(smoothstep(local));

        int activeIndex;
        int revealIndex;
        int landingIndex;
        float activeStartAngle;
        float activeEndAngle;
        float revealAngle;

        if (dir > 0) {
            activeIndex = visibleSpread;
            revealIndex = visibleSpread + 1;
            landingIndex = visibleSpread - 1;
            activeStartAngle = OPEN_RIGHT_PAGE_ANGLE;
            activeEndAngle = OPEN_LEFT_PAGE_ANGLE;
            revealAngle = OPEN_RIGHT_PAGE_ANGLE;
        } else {
            activeIndex = visibleSpread - 1;
            revealIndex = visibleSpread - 2;
            landingIndex = visibleSpread;
            activeStartAngle = OPEN_LEFT_PAGE_ANGLE;
            activeEndAngle = OPEN_RIGHT_PAGE_ANGLE;
            revealAngle = OPEN_LEFT_PAGE_ANGLE;
        }

        if (activeIndex < 0 || activeIndex >= n) {
            return;
        }

        float activeAngle = Mth.lerp(turn, activeStartAngle, activeEndAngle);
        float openedActiveAngle = Mth.lerp(open, CLOSED_PAGE_ANGLE, activeAngle);

        float hideAngle = 5.0f;
        boolean activeCoversRevealPage = Math.abs(activeAngle - activeStartAngle) <= hideAngle;
        boolean activeCoversLandingPage = Math.abs(activeAngle - activeEndAngle) <= hideAngle;

        if (revealIndex >= 0 && revealIndex < n) {
            pages[revealIndex].setHidden(activeCoversRevealPage);
            pages[revealIndex].setRotation(0, 0, Mth.lerp(open, CLOSED_PAGE_ANGLE, revealAngle));
        }

        if (landingIndex >= 0 && landingIndex < n && activeCoversLandingPage) {
            pages[landingIndex].setHidden(true);
        }

        pages[activeIndex].setHidden(false);
        pages[activeIndex].setRotation(0, 0, openedActiveAngle);
    }

    private static void hideInteriorPages(GeoBone[] pages, int spread) {
        if (pages.length <= 2) {
            return;
        }

        spread = Mth.clamp(spread, 1, pages.length - 1);

        for (int i = 0; i < pages.length; i++) {
            boolean visibleLeft = i == spread - 1;
            boolean visibleRight = i == spread;
            pages[i].setHidden(!visibleLeft && !visibleRight);
        }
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