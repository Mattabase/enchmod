package team.lodestar.enchmod.client.renderer;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import org.joml.*;
import team.lodestar.enchmod.client.screen.enchanting.NewEnchantingTableScreen;
import team.lodestar.enchmod.registry.client.ModModels;
import team.lodestar.enchmod.registry.client.ModRenderTypes;
import team.lodestar.lodestone.helpers.StateShardHelper;
import team.lodestar.lodestone.systems.rendering.renderpass.BeforeLevelRenderPass;

import java.lang.Math;

/**
 * Orthographic enchantment book renderer
 */
public class BookRenderer extends BeforeLevelRenderPass {
    public static BookRenderer INSTANCE;
    public static final Vector2ic ORTHO_BOOK_SIZE = new Vector2i(170, 80);
    private static RenderTarget target = new TextureTarget(ORTHO_BOOK_SIZE.x(), ORTHO_BOOK_SIZE.y(), true, Minecraft.ON_OSX);
    private static final RenderStateShard.OutputStateShard outputState = StateShardHelper.createOutputState("parallelWorld", () -> INSTANCE.target.bindWrite(false));

    public BookRenderer() {
        INSTANCE = this;
    }

    @Override
    public void render(DeltaTracker deltaTracker, Camera camera, GameRenderer gameRenderer, Matrix4f viewMat, Matrix4f projMat) {
        target.setClearColor(0, 0, 1, 1);
        target.clear(Minecraft.ON_OSX);
        Minecraft mc = Minecraft.getInstance();
        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();

        Matrix4fStack matrix4fstack = RenderSystem.getModelViewStack();
        matrix4fstack.pushMatrix();
        matrix4fstack.mul(getModelViewMatrix());
        RenderSystem.applyModelViewMatrix();
        RenderSystem.setProjectionMatrix(getProjectionMatrix(), VertexSorting.DISTANCE_TO_ORIGIN);
        PoseStack poseStack = new PoseStack();

        poseStack.scale(0.6f, 0.6f, 0.6f);
        poseStack.translate(0, 0, 0);
        poseStack.mulPose(Axis.XP.rotationDegrees(-90));

        VertexConsumer vc = bufferSource.getBuffer(ModRenderTypes.ORTHO_BOOK);

        float time = Minecraft.getInstance().level.getGameTime() + deltaTracker.getGameTimeDeltaTicks();
        float degrees = time/100f;
        degrees = 0;
        float rads = (float) Math.toRadians(sinBetween(-80, 80, degrees));

        //model.root().xRot = rads;
        float zScaleFactor = (float) (1.0f/Math.cos(rads));
        //poseStack.scale(1, 1, zScaleFactor);
        //model.renderToBuffer(poseStack, vc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        float scale = 0.33f;
        float deg = -40f;
        float zScale = (float) (1.0f/Math.cos(Math.toRadians(deg)));
        poseStack.scale(scale, scale, scale * zScale);
        poseStack.translate(0, 10, 0);
        var book = ModModels.BOOK;
        var root = book.getRootBone();
        root.setRotation(180 + deg, 180, 0);
        //root.setRotation(180 + sinBetween(-80, 80, degrees),0,0);

        float angle = (float) (90*(0.5+0.5*Math.sin(time/20f)));
        //angle = 0;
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
        target = new TextureTarget(ORTHO_BOOK_SIZE.x()*10, ORTHO_BOOK_SIZE.y()*10, true, Minecraft.ON_OSX);
    }

    public static RenderTarget getTarget() {
        return target;
    }

    public static RenderStateShard.OutputStateShard getOutputState() {
        return outputState;
    }

    public Matrix4f getProjectionMatrix() {
        Matrix4f matrix4f = new Matrix4f();
        float aspectRatio = (float) ORTHO_BOOK_SIZE.x() / (float) ORTHO_BOOK_SIZE.y();
        float f = 0.49f;
        aspectRatio = aspectRatio * f;
        return matrix4f.ortho(-aspectRatio, aspectRatio, -f, f, 0.005f, 1000.0f);
    }

    public Matrix4f getModelViewMatrix() {
        Matrix4f matrix4f = new Matrix4f();
        matrix4f.identity();
        return matrix4f;
    }
}
