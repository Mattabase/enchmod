package team.lodestar.enchmod.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import team.lodestar.enchmod.core.handlers.FishingLootHandler;

@Mixin(FishingHook.class)
public class FishingHookMixin {

    @WrapOperation(method = "retrieve", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/storage/loot/LootTable;getRandomItems(Lnet/minecraft/world/level/storage/loot/LootParams;)Lit/unimi/dsi/fastutil/objects/ObjectArrayList;"))
    private ObjectArrayList<ItemStack> enchmod$triggerTwinCatch(LootTable instance, LootParams params, Operation<ObjectArrayList<ItemStack>> original, @Local(argsOnly = true) ItemStack fishingRod) {
        var loot = original.call(instance, params);
        var hook = (FishingHook)((Object)this);
        return FishingLootHandler.adjustFishingLoot(loot, hook, fishingRod, params, instance);
    }
}
