package team.lodestar.enchmod.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zombie;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import team.lodestar.enchmod.core.handlers.FireProtectionHandler;

@Mixin(Zombie.class)
public class ZombieMixin {

    @Inject(method = "doHurtTarget", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/Zombie;isOnFire()Z"), cancellable = true)
    private void enchmod$disableFireSpreadOnZombies(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof LivingEntity living) {
            if (FireProtectionHandler.shieldFromFirePropagation(living)) {
                cir.setReturnValue(false);
            }
        }
    }
}
