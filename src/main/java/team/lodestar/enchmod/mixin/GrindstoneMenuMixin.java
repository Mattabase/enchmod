package team.lodestar.enchmod.mixin;

import net.minecraft.util.Mth;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import team.lodestar.enchmod.Config;
import team.lodestar.enchmod.common.data.component.WaywardItemEnchantmentsDataComponent;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;
import team.lodestar.enchmod.registry.ModDataComponents;

@Mixin(GrindstoneMenu.class)
public class GrindstoneMenuMixin {

    @Inject(method = "removeNonCursesFrom", at = @At("HEAD"), cancellable = true)
    private void removeNonCursesFrom(ItemStack item, CallbackInfoReturnable<ItemStack> cir) {
        if (item.is(Items.ENCHANTED_BOOK)) {
            cir.setReturnValue(Items.BOOK.getDefaultInstance());
            return;
        }
        if (item.has(ModDataComponents.ENCHANTMENT_BRICKS.get())) {
            var oldBricks = item.get(ModDataComponents.ENCHANTMENT_BRICKS.get());
            var cursedCapacity = oldBricks.getCursedBeltCapacity();
            var curses = oldBricks.curses();
            var bricks = WaywardItemEnchantmentsDataComponent.EMPTY
                    .setCursedBeltCapacity(cursedCapacity)
                    .setCurses(curses);
            item.set(ModDataComponents.ENCHANTMENT_BRICKS.get(), bricks);
        }
        cir.setReturnValue(item);
    }

    @Mixin(targets = "net/minecraft/world/inventory/GrindstoneMenu$4")
    public static class GrindstoneMenuSlotMixin {

        @Inject(method = "getExperienceFromItem", at = @At("HEAD"), cancellable = true)
        private void getExperienceFromItem(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
            if (stack.has(ModDataComponents.ENCHANTMENT_BRICKS.get())) {
                int xp = 0;
                WaywardItemEnchantmentsDataComponent data = stack.get(ModDataComponents.ENCHANTMENT_BRICKS.get());

                int upgradeXp = 0;
                for (int i = 0; i < data.enchantments().getCapacity(); i++) {
                    int slot = Mth.clamp(i, 0, 8);
                    upgradeXp += Config.slotUpgradeCosts[slot];
                }
                xp += (int) (upgradeXp * 0.9f);

                for (EnchantmentBrick brick : data.getEnchantmentBricks()){
                    if (!brick.isCurse()) {
                        xp += brick.enchantment().value().getMinCost(0);
                    }
                }
                cir.setReturnValue(xp);
            }
        }
    }

}