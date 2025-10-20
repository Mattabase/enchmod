package team.lodestar.enchmod.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import team.lodestar.enchmod.common.effect.stun.StunnedEffect;
import team.lodestar.enchmod.core.handlers.DrawSpeedHandler;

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
    @Inject(method = "updateUsingItem",
            slice = @Slice(
                    from = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;shouldTriggerItemUseEffects()Z"),
                    to = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;completeUsingItem()V")),
            at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/LivingEntity;useItemRemaining:I", opcode = Opcodes.GETFIELD, shift = At.Shift.BEFORE),
            cancellable = true)
    private void enchmod$applyDrawSpeed(CallbackInfo ci, @Local(argsOnly = true) ItemStack stack) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (DrawSpeedHandler.modifyDrawSpeed(entity, stack)) {
            ci.cancel();
        }
    }
}
