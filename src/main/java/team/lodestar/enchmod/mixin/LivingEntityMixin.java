package team.lodestar.enchmod.mixin;

import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import team.lodestar.enchmod.common.effect.stun.StunnedEffect;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Shadow public abstract boolean equipmentHasChanged(ItemStack oldItem, ItemStack newItem);

    @Inject(method = "isImmobile", at = @At("HEAD"), cancellable = true)
    private void enchmod$isImmobile(CallbackInfoReturnable<Boolean> cir) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (StunnedEffect.isStunned(entity)) {
            cir.setReturnValue(true);
        }
    }
}
