package team.lodestar.enchmod.mixin_extras;

import net.minecraft.advancements.critereon.EntityFlagsPredicate;

public interface ExtendedEntityFlagsPredicate {
    EntityFlagsPredicate enchMod$with(BedrockImpalingPredicate var1);

    BedrockImpalingPredicate enchMod$bedrockImpailingPredicate();
}