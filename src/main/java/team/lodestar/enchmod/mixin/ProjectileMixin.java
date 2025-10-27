package team.lodestar.enchmod.mixin;

import net.minecraft.world.entity.projectile.Projectile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import team.lodestar.enchmod.core.handlers.RicochetHandler;
import team.lodestar.enchmod.core.handlers.enchantment.EnchantmentComponentHandler;

import java.awt.*;

@Mixin(Projectile.class)
public class ProjectileMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void tick(CallbackInfo ci) {
        Projectile projectile = (Projectile) (Object) this;
        RicochetHandler.handleRicochet(projectile);
    }
}
