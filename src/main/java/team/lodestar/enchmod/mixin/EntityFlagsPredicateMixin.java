package team.lodestar.enchmod.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import net.minecraft.advancements.critereon.EntityFlagsPredicate;
import net.minecraft.world.entity.Entity;
import net.neoforged.fml.*;
import net.neoforged.neoforge.common.*;
import net.neoforged.neoforge.data.loading.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import team.lodestar.enchmod.mixin_extras.ExtendedEntityFlagsPredicate;
import team.lodestar.enchmod.mixin_extras.BedrockImpalingPredicate;

@Mixin(EntityFlagsPredicate.class)
public class EntityFlagsPredicateMixin implements ExtendedEntityFlagsPredicate {
    @Unique
    private BedrockImpalingPredicate enchMod$bedrockImpaling;

    @Mutable
    @Shadow
    @Final
    public static Codec<EntityFlagsPredicate> CODEC;

    @Inject(method = "<clinit>", at = @At("RETURN"))
    private static void enchMod$changeCodec(CallbackInfo ci) {
        if (DatagenModLoader.isRunningDataGen()) {
            return; //Changing the codec causes issues with data generation
        }
        var codec = CODEC;
        CODEC = Codec.pair(codec, BedrockImpalingPredicate.CODEC).xmap(
                p -> ((ExtendedEntityFlagsPredicate)(Object)p.getFirst()).enchMod$with(p.getSecond()),
                p -> Pair.of(p, ((ExtendedEntityFlagsPredicate)(Object)p).enchMod$bedrockImpailingPredicate()));
    }


    @ModifyReturnValue(method = "equals", at = @At("RETURN"))
    boolean enchMod$equals(boolean original, Object object) {
        if (!original) {
            return false;
        }
        return enchMod$bedrockImpailingPredicate().equals(((ExtendedEntityFlagsPredicate)object).enchMod$bedrockImpailingPredicate());
    }

    @ModifyReturnValue(method = "matches", at = @At("RETURN"))
    boolean enchMod$test(boolean original, Entity entity) {
        if (!original) {
            return false;
        }
        return enchMod$bedrockImpailingPredicate().matches(entity);
    }


    @Override
    public EntityFlagsPredicate enchMod$with(BedrockImpalingPredicate bedrockImpaling) {
        enchMod$bedrockImpaling = bedrockImpaling;
        return (EntityFlagsPredicate) ((Object)this);
    }

    @Override
    public BedrockImpalingPredicate enchMod$bedrockImpailingPredicate() {
        return enchMod$bedrockImpaling;
    }
}