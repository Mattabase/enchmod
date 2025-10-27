package team.lodestar.enchmod.mixin_extras;

import net.minecraft.advancements.critereon.EntityFlagsPredicate;

import java.util.Optional;

public interface ExtendedEntityFlagsPredicate {
    @SuppressWarnings("OptionalUsedAsFieldOrParameterType")
    EntityFlagsPredicate enchmod$with(Optional<BedrockImpalingPredicate> impaling);

    Optional<BedrockImpalingPredicate> enchmod$bedrockImpailingPredicate();
}