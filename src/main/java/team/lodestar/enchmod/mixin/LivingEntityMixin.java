package team.lodestar.enchmod.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import team.lodestar.enchmod.common.effect.CloakedEffect;
import team.lodestar.enchmod.common.effect.aspect.EnfrostedEffect;
import team.lodestar.enchmod.common.effect.stun.StunnedEffect;
import team.lodestar.enchmod.core.handlers.PetrifyingGazeHandler;
import team.lodestar.enchmod.core.handlers.enchantment.EnchantmentComponentHandler;

import java.util.Stack;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Shadow
    protected Stack<DamageContainer> damageContainers;

    @Inject(method = "isImmobile", at = @At("HEAD"), cancellable = true)
    private void enchmod$isImmobile(CallbackInfoReturnable<Boolean> cir) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (StunnedEffect.isStunned(entity)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "removeFrost", at = @At("HEAD"))
    private void enchmod$removeEnfrostedFrost(CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        EnfrostedEffect.removeFrostedModifiers(entity);
    }

    @Inject(method = "tryAddFrost", at = @At("HEAD"))
    private void enchmod$addEnfrostedFrost(CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        EnfrostedEffect.addFrostedModifiers(entity);
    }

    @ModifyConstant(method = "hurt", constant = @Constant(floatValue = 10.0F, ordinal = 0))
    private float enchmod$applyDynamicInvulnerabilityTicks(float constant) {
        return damageContainers.peek().getPostAttackInvulnerabilityTicks() / 2f;
    }

    @WrapOperation(method = "updateInvisibilityStatus", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;hasEffect(Lnet/minecraft/core/Holder;)Z"))
    private boolean enchmod$updateInvisibilityStatus(LivingEntity instance, Holder<MobEffect> effect, Operation<Boolean> original) {
        return original.call(instance, effect) || CloakedEffect.isInvisible(instance);
    }

    @Inject(method = "updateInvisibilityStatus", at = @At("TAIL"))
    private void enchmod$updateSynchronizedMobEffectParticles(CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        PetrifyingGazeHandler.syncEffectForEntity(entity);
    }

    @Inject(method = "onEquipItem", at = @At(value = "INVOKE_ASSIGN", target = "Lnet/minecraft/world/item/Equipable;get(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/Equipable;"))
    private void enchmod$onEquipItem(EquipmentSlot slot, ItemStack oldItem, ItemStack newItem, CallbackInfo ci) {
        if (!slot.isArmor()) return;
        LivingEntity entity = (LivingEntity) (Object) this;
        if (entity.level() instanceof ServerLevel serverLevel) {
            if (!newItem.isEmpty()) {
                EnchantmentComponentHandler.onEquipArmor(newItem, serverLevel, entity);
            }
        }
    }

}