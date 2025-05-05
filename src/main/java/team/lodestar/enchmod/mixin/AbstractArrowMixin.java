package team.lodestar.enchmod.mixin;

import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import team.lodestar.enchmod.common.data.attachment.ArrowGravityData;
import team.lodestar.enchmod.registry.ModAttachmentTypes;

@Mixin(AbstractArrow.class)
public class AbstractArrowMixin {
    @Inject(method = "getDefaultGravity", at = @At("RETURN"), cancellable = true)
    private void getDefaultGravity(CallbackInfoReturnable<Double> cir) {
        AbstractArrow arrow = (AbstractArrow) (Object) this;
        if (arrow.hasData(ModAttachmentTypes.ARROW_GRAVITY_DATA)) {
            ArrowGravityData gravityData = arrow.getData(ModAttachmentTypes.ARROW_GRAVITY_DATA);
            cir.setReturnValue(cir.getReturnValue() * gravityData.getMultiplier());
        }
    }
}
