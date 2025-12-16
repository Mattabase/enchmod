package team.lodestar.enchmod.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.particles.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import team.lodestar.enchmod.common.entity.*;
import team.lodestar.enchmod.core.handlers.*;
import team.lodestar.enchmod.core.handlers.aspect.FireAspectHandler;
import team.lodestar.enchmod.core.handlers.enchantment.EnchantmentComponentHandler;

@Mixin(AbstractArrow.class)
public class AbstractArrowMixin {

    @Inject(method = "getDefaultGravity", at = @At("RETURN"), cancellable = true)
    private void getDefaultGravity(CallbackInfoReturnable<Double> cir) {
        AbstractArrow arrow = (AbstractArrow) (Object) this;
        var modifier = ArrowGravityHandler.modifyArrowGravity(arrow);
        modifier.ifPresent(value -> cir.setReturnValue(cir.getReturnValue() * value));
    }

    /**
     * @author SammySemicolon
     * @reason Replaces the crit particle for Infinity Arrows.
     * For the sake of compatibility with other mixins we're not going to override the entire tick method in our {@link InfinityArrow} class just for that
     */
    @ModifyArg(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V", ordinal = 0))
    private ParticleOptions enchmod$replaceCritParticle(ParticleOptions particleData) {
        AbstractArrow arrow = (AbstractArrow) (Object) this;
        if (arrow instanceof InfinityArrow infinityArrow) {
            return infinityArrow.getCritParticle();
        }
        return particleData;
    }

    @WrapOperation(method = "onHitEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;igniteForSeconds(F)V"))
    private void enchmod$redirectAppliedBurnDuration(Entity target, float seconds, Operation<Void> original) {
        AbstractArrow arrow = (AbstractArrow) (Object) this;
        if (FireAspectHandler.triggerFireAspect(arrow, target)) {
            return;
        }
        original.call(target, seconds);
    }

    @ModifyArg(method = "onHitEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;setArrowCount(I)V"))
    private int enchmod$captureArrowCount(int count) {
        AbstractArrow arrow = (AbstractArrow) (Object) this;
        if (BombArrowsHandler.preventArrowSticking(arrow)) {
            return count - 1;
        }
        return count;
    }

    @Inject(method = "onHitBlock", at = @At("HEAD"))
    private void enchmod$onHitBlock(CallbackInfo ci) {
        AbstractArrow arrow = (AbstractArrow) (Object) this;
        EnchantmentComponentHandler.handleBlockImpact(arrow, arrow.firedFromWeapon);
    }
}