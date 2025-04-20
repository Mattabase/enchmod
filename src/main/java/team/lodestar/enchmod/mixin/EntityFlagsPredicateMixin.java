package team.lodestar.enchmod.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import net.minecraft.advancements.critereon.EntityFlagsPredicate;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import team.lodestar.enchmod.mixin_extras.ExtendedEntityFlagsPredicate;
import team.lodestar.enchmod.mixin_extras.BedrockImpalingPredicate;

@Mixin(EntityFlagsPredicate.class)
public class EntityFlagsPredicateMixin implements ExtendedEntityFlagsPredicate {
    @Unique
    private BedrockImpalingPredicate enchmod$bedrockImpaling;

    @Mutable
    @Shadow
    @Final
    public static Codec<EntityFlagsPredicate> CODEC;

    @Inject(method = "<clinit>", at = @At("RETURN"))
    private static void enchmod$changeCodec(CallbackInfo ci) {
        var codec = CODEC;
        CODEC = Codec.pair(codec, BedrockImpalingPredicate.CODEC).xmap(
                p -> ((ExtendedEntityFlagsPredicate)(Object)p.getFirst()).enchmod$with(p.getSecond()),
                p -> Pair.of(p, ((ExtendedEntityFlagsPredicate)(Object)p).enchmod$bedrockImpailingPredicate()));
    }


    @ModifyReturnValue(method = "equals", at = @At("RETURN"))
    boolean enchmod$equals(boolean original, @Local(argsOnly = true) Object object) {
        if (!original) {
            return false;
        }
        return enchmod$bedrockImpailingPredicate().equals(((ExtendedEntityFlagsPredicate)object).enchmod$bedrockImpailingPredicate());
    }

    @ModifyReturnValue(method = "matches", at = @At("RETURN"))
    boolean enchmod$test(boolean original, @Local(argsOnly = true) Entity entity) {
        if (!original) {
            return false;
        }
        return enchmod$bedrockImpailingPredicate().matches(entity);
    }


    @Override
    public EntityFlagsPredicate enchmod$with(BedrockImpalingPredicate bedrockImpaling) {
        enchmod$bedrockImpaling = bedrockImpaling;
        return (EntityFlagsPredicate) ((Object)this);
    }

    @Override
    public BedrockImpalingPredicate enchmod$bedrockImpailingPredicate() {
        return enchmod$bedrockImpaling;
    }
}