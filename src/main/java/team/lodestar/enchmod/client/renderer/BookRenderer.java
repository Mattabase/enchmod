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
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.joml.*;
import team.lodestar.enchmod.registry.client.ModModels;
import team.lodestar.enchmod.registry.client.ModRenderTypes;
import team.lodestar.lodestone.helpers.StateShardHelper;
import team.lodestar.lodestone.systems.rendering.renderpass.BeforeLevelRenderPass;

import java.lang.Math;
import java.util.function.Consumer;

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
        target.setClearColor(0, 0, 0, 0);
        target.clear(Minecraft.ON_OSX);
        Minecraft mc = Minecraft.getInstance();
        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();

        Matrix4fStack matrix4fstack = RenderSystem.getModelViewStack();
        matrix4fstack.pushMatrix();
        matrix4fstack.mul(getModelViewMatrix());
        RenderSystem.applyModelViewMatrix();
        RenderSystem.setProjectionMatrix(getProjectionMatrix(90), VertexSorting.DISTANCE_TO_ORIGIN);
        PoseStack poseStack = new PoseStack();
        var leftCover = ModModels.bookModel.root().getChild("LeftCover");
        var rightCover = ModModels.bookModel.root().getChild("RightCover");
        var spine = ModModels.bookModel.root().getChild("Spine");
//        leftCover.xRot+=0.1;
//        leftCover.yRot+=0.1;
//        leftCover.zRot+=0.05;
//        rightCover.xRot-=0.1;
//        rightCover.yRot-=0.1;
//        rightCover.zRot-=0.05;
//
//        spine.xRot+=0.05;
//        spine.yRot+=0.05;
//        spine.zRot+=0.025;




        Consumer<Float> animator = time -> {
            float angle = (float) (Math.sin(time * 0.1f) * 1f);
            poseStack.mulPose(Axis.YP.rotationDegrees(angle));
        };
        poseStack.translate(0, 0.7, 0);
        animator.accept(Minecraft.getInstance().level.getGameTime() + deltaTracker.getGameTimeDeltaTicks());
        poseStack.mulPose(Axis.XP.rotationDegrees(-120));

        VertexConsumer vc = bufferSource.getBuffer(ModRenderTypes.ORTHO_BOOK);

        ModModels.bookModel.renderToBuffer(poseStack, vc, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        bufferSource.endBatch(ModRenderTypes.ORTHO_BOOK);

        matrix4fstack.popMatrix();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.setProjectionMatrix(projMat, VertexSorting.DISTANCE_TO_ORIGIN);
        Minecraft.getInstance().getMainRenderTarget().bindWrite(true);
    }

    @Override
    public boolean shouldRender(DeltaTracker deltaTracker, Camera camera, GameRenderer gameRenderer, Matrix4f viewMat, Matrix4f projMat) {
        return true;
    }

    @Override
    public void resize(int width, int height) {
    }

    public static RenderTarget getTarget() {
        return target;
    }

    public static RenderStateShard.OutputStateShard getOutputState() {
        return outputState;
    }

    public Matrix4f getProjectionMatrix(double fov) {
        Matrix4f matrix4f = new Matrix4f();
        float aspectRatio = (float) ORTHO_BOOK_SIZE.x() / (float) ORTHO_BOOK_SIZE.y();
        float f = 0.49f;
        aspectRatio = aspectRatio * f;
        return matrix4f.ortho(-aspectRatio, aspectRatio, -f, f, 0.005f, 1000.0f);
        //return matrix4f.perspective((float)(fov * (double)((float)Math.PI / 180F)), (float)size.x() / (float)size.y(), 0.005F, 1000);
    }

    public Matrix4f getModelViewMatrix() {
        Matrix4f matrix4f = new Matrix4f();
        matrix4f.identity();
        return matrix4f;
    }

    public void resetProjectionMatrix(Matrix4f matrix) {
        RenderSystem.setProjectionMatrix(matrix, VertexSorting.DISTANCE_TO_ORIGIN);
    }
}
