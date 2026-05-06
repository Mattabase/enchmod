package team.lodestar.enchmod.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import team.lodestar.enchmod.core.handlers.FishingEnchantmentHandler;

@Mixin(FishingHook.class)
public class FishingHookMixin {

    @WrapOperation(method = "retrieve", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/storage/loot/LootTable;getRandomItems(Lnet/minecraft/world/level/storage/loot/LootParams;)Lit/unimi/dsi/fastutil/objects/ObjectArrayList;"))
    private ObjectArrayList<ItemStack> enchmod$triggerTwinCatch(LootTable instance, LootParams params, Operation<ObjectArrayList<ItemStack>> original, @Local(argsOnly = true) ItemStack fishingRod) {
        var loot = original.call(instance, params);
        var hook = (FishingHook)((Object)this);
        return FishingEnchantmentHandler.adjustFishingLoot(loot, hook, fishingRod, params, instance);
    }

    @WrapOperation(method = "<init>(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/Level;II)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/FishingHook;setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"))
    private void enchmod$triggerPullHook(FishingHook hook, Vec3 velocity, Operation<Void> original, @Local Player player) {
        var adjusted = FishingEnchantmentHandler.modifyHookVelocity(hook, player, velocity);
        original.call(hook, adjusted);
    }

    @WrapOperation(method = "retrieve", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/FishingHook;pullEntity(Lnet/minecraft/world/entity/Entity;)V"))
    private void enchmod$triggerPullHook(FishingHook hook, Entity entity, Operation<Void> original, @Local Player player, @Local(argsOnly = true) ItemStack rod) {
        if (FishingEnchantmentHandler.triggerPullHook(hook, player, entity, rod)) {
            return;
        }
        original.call(hook, entity);
    }
}
