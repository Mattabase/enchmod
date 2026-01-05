package team.lodestar.enchmod.client.renderer;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import org.joml.*;
import team.lodestar.enchmod.client.screen.enchanting.NewEnchantingTableScreen;
import team.lodestar.enchmod.registry.client.ModModels;
import team.lodestar.enchmod.registry.client.ModRenderTypes;
import team.lodestar.lodestone.systems.rendering.renderpass.BeforeLevelRenderPass;

import java.lang.Math;

/**
 * Orthographic enchantment book renderer
 */
public class BookRenderer extends BeforeLevelRenderPass {
    public static BookRenderer INSTANCE;
    public static final Vector2ic ORTHO_BOOK_SIZE = new Vector2i(129, 65); // Book size when open is 129x65px
    public static final int TARGET_PADDING = 50;
    private static RenderTarget target = new TextureTarget(ORTHO_BOOK_SIZE.x(), ORTHO_BOOK_SIZE.y() + TARGET_PADDING, true, Minecraft.ON_OSX);

    public BookRenderer() {
        INSTANCE = this;
    }

    @Override
    public void render(DeltaTracker deltaTracker, Camera camera, GameRenderer gameRenderer, Matrix4f viewMat, Matrix4f projMat) {
        target.setClearColor(0, 0, 0, 0);
        target.clear(Minecraft.ON_OSX);
        Minecraft mc = Minecraft.getInstance();
        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();

        Matrix4fStack matrix4fstack = RenderSystem.getModelViewStack();
        matrix4fstack.pushMatrix();
        matrix4fstack.mul(getModelViewMatrix());
        RenderSystem.applyModelViewMatrix();
        RenderSystem.setProjectionMatrix(getProjectionMatrix(), VertexSorting.ORTHOGRAPHIC_Z);
        PoseStack poseStack = new PoseStack();

        poseStack.mulPose(Axis.XP.rotationDegrees(-90));

        float deg = -30f;
        float zScale = (float) (1.0f/Math.cos(Math.toRadians(deg)));

        poseStack.scale(16, 16, 16 * zScale);
        poseStack.translate(0, 10, 0);

        var book = ModModels.BOOK;
        var root = book.getRootBone();
        root.setRotation(180 + deg, 0, 0);

        float time = Minecraft.getInstance().level.getGameTime() + deltaTracker.getGameTimeDeltaTicks();
        time /= 10;
        //time = (Mth.PI + Mth.HALF_PI); // closed
        time = Mth.HALF_PI; // open
        float angle = (float) (-90*(0.5+0.5*Math.sin(time)));

        root.getChild("bindy_bit").setRotation(0, 0, angle);
        root.getChild("bindy_bit").getChild("cover").setRotation(0, 0, angle);

        book.render(poseStack, ModRenderTypes.ORTHO_BOOK, bufferSource);
        bufferSource.endBatch(ModRenderTypes.ORTHO_BOOK);

        matrix4fstack.popMatrix();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.setProjectionMatrix(projMat, VertexSorting.DISTANCE_TO_ORIGIN);
        Minecraft.getInstance().getMainRenderTarget().bindWrite(true);
    }

    float sinBetween(float a, float b, float f) {
        return (float) (a + (b - a) * (0.5f + Math.sin(f * Math.PI * 2 - Math.PI / 2) * 0.5f));
    }

    @Override
    public boolean shouldRender(DeltaTracker deltaTracker, Camera camera, GameRenderer gameRenderer, Matrix4f viewMat, Matrix4f projMat) {
        return Minecraft.getInstance().screen instanceof NewEnchantingTableScreen;
    }

    @Override
    public void resize(int width, int height) {
    }

    public static RenderTarget getTarget() {
        return target;
    }

    public Matrix4f getProjectionMatrix() {
        Matrix4f matrix4f = new Matrix4f();
        return matrix4f.ortho(-64, getTargetSize().x()-64, -34, getTargetSize().y()-34, 0.005f, 1000.0f);
    }

    public Matrix4f getModelViewMatrix() {
        Matrix4f matrix4f = new Matrix4f();
        matrix4f.identity();
        return matrix4f;
    }

    public static Vector2ic getTargetSize() {
        return new Vector2i(ORTHO_BOOK_SIZE.x(), ORTHO_BOOK_SIZE.y() + TARGET_PADDING);
    }
}
