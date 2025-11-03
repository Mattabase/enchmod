package team.lodestar.enchmod.mixin;

import com.llamalad7.mixinextras.sugar.*;
import net.minecraft.server.level.*;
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

    @ModifyArg(method = "shoot", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ProjectileWeaponItem;shootProjectile(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/projectile/Projectile;IFFFLnet/minecraft/world/entity/LivingEntity;)V"), index = 4)
    private float enchmod$modifyInaccuracy(float inaccuracy, @Local(argsOnly = true) ServerLevel level, @Local(name = "shooter") LivingEntity shooter, @Local(name = "weapon") ItemStack weapon) {
        return OverdrawHandler.modifyInaccuracy(inaccuracy, level, shooter, weapon);
    }
}