package team.lodestar.enchmod.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import team.lodestar.enchmod.common.effect.stun.StunnedEffect;

import java.util.Stack;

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

    @Shadow
    protected Stack<DamageContainer> damageContainers;

    @ModifyConstant(method = "hurt", constant = @Constant(floatValue = 10.0F, ordinal = 0))
    private float injected(float constant) {
        return damageContainers.peek().getPostAttackInvulnerabilityTicks() / 2f;
    }
}
