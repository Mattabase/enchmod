package team.lodestar.enchmod.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import team.lodestar.enchmod.common.entity.InfinityArrow;

@Mixin(ThrownTrident.class)
public class ThrownTridentMixin {

    /**
     * @author SammySemicolon
     * @reason Tridents do not pass a weapon item to the underlying {@link net.minecraft.world.entity.projectile.AbstractArrow(EntityType, double, double, double, Level, ItemStack, ItemStack)} constructor.
     * This means enchantment effects do not get activated by the method.
     */

    @ModifyArg(method = "<init>(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;)V",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/AbstractArrow;<init>(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)V"),
    index = 4)
    private static ItemStack enchmod$addMissingWeaponDefinition(ItemStack fraudulentPickupItemStack, @Local(name = "pickupItemStack") ItemStack pickupItemStack) {
        return pickupItemStack;
    }
}
