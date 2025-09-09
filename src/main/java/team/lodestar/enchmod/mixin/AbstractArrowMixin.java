package team.lodestar.enchmod.mixin;

import net.minecraft.core.particles.*;
import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import team.lodestar.enchmod.common.entity.*;
import team.lodestar.enchmod.core.handlers.*;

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
     * @reason Replace the crit particle for Infinity Arrows, for the sake of compatibility with other mixins we're not going to override the entire tick method just for that
     */
    @ModifyArg(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V", ordinal = 0))
    private ParticleOptions enchMod$replaceCritParticle(ParticleOptions particleData) {
        AbstractArrow arrow = (AbstractArrow) (Object) this;
        if (arrow instanceof InfinityArrow infinityArrow) {
            return infinityArrow.getCritParticle();
        }
        return particleData;
    }
}