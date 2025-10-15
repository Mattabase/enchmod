package team.lodestar.enchmod.mixin;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import team.lodestar.enchmod.common.effect.windup.RangedWindUpEffect;

@Mixin(EnchantmentHelper.class)
public class EnchantmentHelperMixin {

    @Unique
    private static ItemStack enchmod$stack;
    @Unique
    private static LivingEntity enchmod$shooter;

    @Inject(method = "modifyCrossbowChargingTime", at = @At(value = "HEAD"))
    private static void enchmod$cacheValues(ItemStack stack, LivingEntity shooter, float crossbowChargingTime, CallbackInfoReturnable<Float> cir) {
        EnchantmentHelperMixin.enchmod$stack = stack;
        EnchantmentHelperMixin.enchmod$shooter = shooter;
    }

    @ModifyArg(method = "modifyCrossbowChargingTime", at = @At(value = "INVOKE", target = "Lorg/apache/commons/lang3/mutable/MutableFloat;<init>(F)V"))
    private static float enchmod$getChargeDuration(float value) {
        return value * RangedWindUpEffect.modifyCrossbowChargeDuration(enchmod$stack, enchmod$shooter);
    }
}
