package team.lodestar.enchmod.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.AnimationState;
import net.neoforged.neoforge.client.entity.animation.json.AnimationHolder;
import net.neoforged.neoforge.client.entity.animation.json.AnimationLoader;
import org.joml.Vector3f;

import java.util.function.Function;

/**
 * A clone of Mojangs {@link HierarchicalModel} class expect not specifically for entities.
 */
public abstract class AbstractHierarchicalModel extends Model {
    private static final Vector3f ANIMATION_VECTOR_CACHE = new Vector3f();

    public AbstractHierarchicalModel(Function<ResourceLocation, RenderType> renderType) {
        super(renderType);
    }

    protected static AnimationHolder getAnimation(ResourceLocation key) {
        return AnimationLoader.INSTANCE.getAnimationHolder(key);
    }

    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        this.root().render(poseStack, buffer, packedLight, packedOverlay, color);
    }

    public abstract ModelPart root();

    protected void animate(AnimationState animationState, AnimationDefinition animationDefinition, float ageInTicks) {
        this.animate(animationState, animationDefinition, ageInTicks, 1.0F);
    }

    protected void animate(AnimationState animationState, AnimationHolder animation, float ageInTicks) {
        this.animate(animationState, animation.get(), ageInTicks);
    }

    protected void animate(AnimationState animationState, AnimationDefinition animationDefinition, float ageInTicks, float speed) {
        animationState.updateTime(ageInTicks, speed);
        //animationState.ifStarted(state -> KeyframeAnimations.animate(this, animationDefinition, state.getAccumulatedTime(), 1.0F, ANIMATION_VECTOR_CACHE));
    }

    protected void animate(AnimationState animationState, AnimationHolder animation, float ageInTicks, float speed) {
        this.animate(animationState, animation.get(), ageInTicks, speed);
    }

    protected void applyStatic(AnimationDefinition animationDefinition) {
        //KeyframeAnimations.animate(this, animationDefinition, 0L, 1.0F, ANIMATION_VECTOR_CACHE);
    }

    protected void applyStatic(AnimationHolder animation) {
        this.applyStatic(animation.get());
    }
}
