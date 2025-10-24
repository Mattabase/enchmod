package team.lodestar.enchmod.mixin_extras;

import net.minecraft.advancements.critereon.EntityFlagsPredicate;

public interface ExtendedEntityFlagsPredicate {
    EntityFlagsPredicate enchmod$with(BedrockImpalingPredicate var1);

    BedrockImpalingPredicate enchmod$bedrockImpailingPredicate();
}