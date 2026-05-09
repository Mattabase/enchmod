package team.lodestar.enchmod.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import team.lodestar.enchmod.registry.ModDataComponents;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentComponents;

@Mixin(Mob.class)
public abstract class MobMixin {
    @Inject(method = "dropCustomDeathLoot", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;spawnAtLocation(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/entity/item/ItemEntity;"))
    private void enchmod$destroyVanishingCursedItems(CallbackInfo ci, @Local LocalRef<ItemStack> itemStackRef) {
        ItemStack item = itemStackRef.get();
        if (!item.isEmpty() && EnchantmentHelper.has(item, ModEnchantmentComponents.DISENCHANT_ON_DROP.get())) {
            if (item.has(ModDataComponents.ENCHANTMENT_BRICKS.get())) {
                item.remove(ModDataComponents.ENCHANTMENT_BRICKS.get());
                itemStackRef.set(item);
            }
        }
    }
}
