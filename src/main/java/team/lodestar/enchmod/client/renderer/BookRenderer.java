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
    private static RenderTarget target = new TextureTarget(getTargetSize().x(), getTargetSize().y(), true, Minecraft.ON_OSX);

    private static final ResourceLocation POST_CHAIN_LOCATION = EnchMod.path("shaders/post/book_outline.json");
    private static PostChain postChain;
    private static EffectInstance[] effects;

    private static final ReloadListener reloadListener = new ReloadListener(BookRenderer::loadPostChain);

    public static void render(List<Optional<EnchantmentBrick>> bricks, List<BookPageDecal> decals) {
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
        book.setPageContent(bricks, decals);

        GeoBone root = book.getRootBone();
        root.setRotation(180 + deg, 0, 0);

        float time = Minecraft.getInstance().level.getGameTime() + deltaTracker.getGameTimeDeltaTicks();
        time /= 20.0f;
        //time = (Mth.PI + Mth.HALF_PI); // closed
        //time = Mth.HALF_PI; // open
        GeoBone bindyBit = root.getChild("bindy_bit");
        GeoBone cover = bindyBit.getChild("cover");

        bindyBit.setRotation(0, 0, -90);
        cover.setRotation(0, 0, -90);

        int currentPage = 0;
        int nextPage = 8;
        float f = time*0.07f % 1f;
        //f = EnchmodImGui.imguiLayer.bookInterpolation[0];

        GeoBone[] pageArray = book.getPages();
        applyPageFlip(pageArray, currentPage, nextPage, f);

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

    public static void applyPageFlip(GeoBone[] pages, int currentPage, int nextPage, float t) {
        int n = pages.length;
        if (n == 0) return;

        t = Mth.clamp(t, 0f, 1f);

        int dir = Integer.compare(nextPage, currentPage);
        if (dir == 0) dir = 1;

        int flips = Math.min(Math.abs(nextPage - currentPage), n);
        if (flips == 0) return;

        float left = -90f;
        float right = 90f;

        float startSide = dir > 0 ? right : left;
        float endSide = dir > 0 ? left : right;

        float progress = t * flips;
        int completed = Mth.clamp(Mth.floor(progress), 0, flips);
        float local = Mth.clamp(progress - completed, 0f, 1f);
        float turn = local;
        int smoothStepRecursions = 2;
        for (int i = 0; i < smoothStepRecursions; i++) {
            turn = smoothstep(turn);
        }

        int baseIndex = dir > 0 ? n - 1 : 0;

        final float hideAt = 0.75f;
        final int keepVisibleCount = 1;

        int visibleFlipped = keepVisibleCount;
        boolean midFlip = completed < flips;

        if (midFlip && local >= hideAt) {
            visibleFlipped = 0;
        }

        for (GeoBone page : pages) {
            page.setHidden(false);
        }

        for (int k = 0; k < completed; k++) {
            int idx = baseIndex - dir * k;
            if (idx < 0 || idx >= n) {
                continue;
            }

            pages[idx].setRotation(0, 0, endSide);

            int ageFromTop = (completed - 1) - k;
            boolean keepVisible = ageFromTop < visibleFlipped;
            pages[idx].setHidden(!keepVisible);
        }

        for (int k = completed + 1; k < flips; k++) {
            int idx = baseIndex - dir * k;
            if (idx < 0 || idx >= n) {
                continue;
            }

            pages[idx].setRotation(0, 0, startSide);
            pages[idx].setHidden(false);
        }

        if (midFlip) {
            int activeIdx = baseIndex - dir * completed;
            if (activeIdx >= 0 && activeIdx < n) {
                float angle = Mth.lerp(turn, startSide, endSide);
                pages[activeIdx].setRotation(0, 0, angle);
                pages[activeIdx].setHidden(false);
            }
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