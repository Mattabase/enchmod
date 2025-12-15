package team.lodestar.enchmod.mixin.client;

import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import team.lodestar.enchmod.mixin_extras.AgeableListModelAccessor;

@Mixin(AgeableListModel.class)
public abstract class AgeableListModelMixin implements AgeableListModelAccessor {
    @Shadow protected abstract Iterable<ModelPart> headParts();

    @Shadow protected abstract Iterable<ModelPart> bodyParts();

    @Override
    public Iterable<ModelPart> enchmod$getHeadParts() {
        return headParts();
    }

    @Override
    public Iterable<ModelPart> enchmod$getBodyParts() {
        return bodyParts();
    }
}
