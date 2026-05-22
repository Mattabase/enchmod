package team.lodestar.enchmod.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import net.minecraft.advancements.critereon.EntityFlagsPredicate;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.data.loading.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import team.lodestar.enchmod.common.ModUtils;
import team.lodestar.enchmod.mixin_extras.ExtendedEntityFlagsPredicate;
import team.lodestar.enchmod.mixin_extras.BedrockImpalingPredicate;
import team.lodestar.lodestone.modules.toolkit.codec.LodestoneStreamCodecs;

import java.util.Optional;

@SuppressWarnings("OptionalUsedAsFieldOrParameterType")
@Mixin(EntityFlagsPredicate.class)
public class EntityFlagsPredicateMixin implements ExtendedEntityFlagsPredicate {

    @Unique
    private Optional<BedrockImpalingPredicate> enchmod$bedrockImpaling;

    @Mutable
    @Shadow
    @Final
    public static Codec<EntityFlagsPredicate> CODEC;

    @Inject(method = "<clinit>", at = @At("RETURN"))
    private static void enchmod$changeCodec(CallbackInfo ci) {
        if (DatagenModLoader.isRunningDataGen()) {
            return; //Changing the codec causes issues with data generation
        }
        var codec = CODEC;
        CODEC = Codec.pair(codec, LodestoneStreamCodecs.optionalCodec(BedrockImpalingPredicate.CODEC)).xmap(
                p -> ((ExtendedEntityFlagsPredicate)(Object)p.getFirst()).enchmod$with(p.getSecond()),
                p -> Pair.of(p, ((ExtendedEntityFlagsPredicate)(Object)p).enchmod$bedrockImpailingPredicate()));
    }

    @ModifyReturnValue(method = "equals", at = @At("RETURN"))
    boolean enchmod$equals(boolean original, Object object) {
        if (!original) {
            return false;
        }
        return enchmod$bedrockImpailingPredicate().equals(((ExtendedEntityFlagsPredicate)object).enchmod$bedrockImpailingPredicate());
    }

    @Inject(method = "matches", at = @At("HEAD"), cancellable = true)
    void enchmod$test(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        enchmod$bedrockImpaling.ifPresent(c -> {
            if (!c.matches(entity)) {
                cir.setReturnValue(false);
            }
        });
    }

    @Override
    public EntityFlagsPredicate enchmod$with(Optional<BedrockImpalingPredicate> bedrockImpaling) {
        enchmod$bedrockImpaling = bedrockImpaling;
        return (EntityFlagsPredicate) ((Object)this);
    }

    @Override
    public Optional<BedrockImpalingPredicate> enchmod$bedrockImpailingPredicate() {
        return enchmod$bedrockImpaling;
    }
}