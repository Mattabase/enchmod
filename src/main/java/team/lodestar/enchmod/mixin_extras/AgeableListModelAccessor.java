package team.lodestar.enchmod.mixin_extras;

import net.minecraft.client.model.geom.ModelPart;

public interface AgeableListModelAccessor {

    Iterable<ModelPart> enchmod$getHeadParts();
    Iterable<ModelPart> enchmod$getBodyParts();
}
