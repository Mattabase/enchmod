package team.lodestar.enchmod.mixin;

import net.minecraft.world.entity.item.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import team.lodestar.enchmod.core.handlers.*;

@Mixin(ItemEntity.class)
public class ItemEntityMixin {

    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/item/ItemEntity;getDeltaMovement()Lnet/minecraft/world/phys/Vec3;", ordinal = 0), cancellable = true)
    private void tick(CallbackInfo ci) {
        BubblePreservationHandler.tick((ItemEntity) (Object) this);
    }
}
