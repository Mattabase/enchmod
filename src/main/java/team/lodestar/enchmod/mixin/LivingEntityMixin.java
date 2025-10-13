package team.lodestar.enchmod.mixin;

import net.minecraft.world.entity.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import team.lodestar.enchmod.common.effect.stun.StunnedEffect;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {

    @Inject(method = "isImmobile", at = @At("HEAD"), cancellable = true)
    private void enchmod$isImmobile(CallbackInfoReturnable<Boolean> cir) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (StunnedEffect.isStunned(entity)) {
            cir.setReturnValue(true);
        }
    }
}
