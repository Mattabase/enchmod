package team.lodestar.enchmod.mixin;

import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import team.lodestar.enchmod.core.handlers.*;

@Mixin(ProjectileWeaponItem.class)
public class ProjectileWeaponItemMixin {

    @Inject(method = "createProjectile", at = @At("HEAD"), cancellable = true)
    private void enchmod$createProjectile(Level level, LivingEntity shooter, ItemStack weapon, ItemStack ammo, boolean isCrit, CallbackInfoReturnable<Projectile> cir) {
        InfinityHandler.createInfinityArrow(level, shooter, weapon, ammo, isCrit).ifPresent(cir::setReturnValue);
    }
}
