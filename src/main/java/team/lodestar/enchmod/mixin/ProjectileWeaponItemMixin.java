package team.lodestar.enchmod.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import team.lodestar.enchmod.core.handlers.*;
import team.lodestar.enchmod.core.handlers.attribute.ArrowStuffHandler;

import java.util.List;

@Mixin(ProjectileWeaponItem.class)
public class ProjectileWeaponItemMixin {

    @Inject(method = "createProjectile", at = @At("HEAD"), cancellable = true)
    private void enchmod$createProjectile(Level level, LivingEntity shooter, ItemStack weapon, ItemStack ammo, boolean isCrit, CallbackInfoReturnable<Projectile> cir) {
        InfinityHandler.createInfinityArrow(level, shooter, weapon, ammo, isCrit).ifPresent(cir::setReturnValue);
    }

    @ModifyArg(method = "shoot",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ProjectileWeaponItem;shootProjectile(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/projectile/Projectile;IFFFLnet/minecraft/world/entity/LivingEntity;)V"), index = 3)
    private float enchmod$modifyVelocity(float velocity, @Local(name = "shooter") LivingEntity shooter, @Local(name = "weapon") ItemStack weapon, @Local(name = "projectileItems") List<ItemStack> projectileItems) {
        return ArrowStuffHandler.modifyVelocity(velocity, shooter, weapon, projectileItems);
    }

    @ModifyArg(method = "shoot", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ProjectileWeaponItem;shootProjectile(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/projectile/Projectile;IFFFLnet/minecraft/world/entity/LivingEntity;)V"), index = 1)
    private Projectile enchmod$modifyDamage(Projectile projectile, @Local(name = "shooter") LivingEntity shooter) {
        ArrowStuffHandler.modifyDamage(shooter, projectile);
        return projectile;
    }
}
