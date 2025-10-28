package team.lodestar.enchmod.mixin;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import oshi.util.tuples.Pair;
import team.lodestar.enchmod.common.data.component.EnchantmentBrickDataComponent;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;
import team.lodestar.enchmod.registry.ModDataComponents;

import java.util.*;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin extends ItemCombinerMenu {

    public AnvilMenuMixin(@Nullable MenuType<?> type, int containerId, Inventory playerInventory, ContainerLevelAccess access) {
        super(type, containerId, playerInventory, access);
    }

    @Shadow
    private DataSlot cost;
    @Shadow
    private String itemName;

    @Unique
    private ItemStack enchmod$cachedLeftoverItem;

    @Inject(method = "onTake", at = @At(value = "HEAD"))
    private void onTake(Player player, ItemStack stack, CallbackInfo ci) {
        ItemStack itemA = this.inputSlots.getItem(0);
        ItemStack itemB = this.inputSlots.getItem(1);
        enchmod$cachedLeftoverItem = enchmod$combineItems(itemA, itemB).getB();
    }

    @ModifyArg(method = "onTake", index = 1, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/Container;setItem(ILnet/minecraft/world/item/ItemStack;)V", ordinal = 3))
    private ItemStack onTakeLeftover(ItemStack itemStack) {
        ItemStack itemC = enchmod$cachedLeftoverItem;
        if (itemC == null) {
            return ItemStack.EMPTY;
        }
        return itemC;
    }


    @Inject(method = "createResult", at = @At("HEAD"), cancellable = true)
    private void createResult(CallbackInfo ci) {
        AnvilMenu menu = (AnvilMenu) (Object) this;
        enchmod$createResultInner(menu);
        ci.cancel();
    }

    @Unique
    private void enchmod$createResultInner(AnvilMenu menu) {
        ItemStack itemA = this.inputSlots.getItem(0);
        ItemStack itemB = this.inputSlots.getItem(1);
        ItemStack itemC = enchmod$combineItems(itemA, itemB).getA();
        this.cost.set(1);
        if (itemC == null) {
            this.resultSlots.setItem(0, ItemStack.EMPTY);
        }
        else {
            this.resultSlots.setItem(0, itemC);
            broadcastChanges();
        }
    }

    @Unique
    private Pair<ItemStack, ItemStack> enchmod$combineItems(ItemStack itemA, ItemStack itemB) {
        itemA = itemA.copy();
        itemB = itemB.copy();

        Pair<ItemStack, ItemStack> enchTransferRes = enchmod$transferEnchantments(itemA, itemB);
        itemA = enchTransferRes.getA();
        itemB = enchTransferRes.getB();

        return new Pair<>(itemA, itemB);
    }

    @Unique
    private Pair<ItemStack, ItemStack> enchmod$transferEnchantments(ItemStack itemA, ItemStack itemB) {
        itemA = itemA.copy();
        itemB = itemB.copy();

        var bricksA = itemA.getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS, EnchantmentBrickDataComponent.EMPTY);
        var bricksB = itemB.getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS, EnchantmentBrickDataComponent.EMPTY);

        Queue<EnchantmentBrick> bricksToFill = new LinkedList<>(bricksA.getEnchantmentBricks());
        bricksToFill.addAll(bricksB.getEnchantmentBricks());
        bricksA = bricksA.removeAllBricks();
        bricksB = bricksB.removeAllBricks();
        List<EnchantmentBrick> leftoverBricks = new LinkedList<>();
        int freeSlots = bricksA.enchantmentBelt().getCapacity();
        while (!bricksToFill.isEmpty()) {
            itemA.set(ModDataComponents.ENCHANTMENT_BRICKS, bricksA);
            EnchantmentBrick brick = bricksToFill.remove();
            var enchantment = brick.enchantment();
            if (!itemA.supportsEnchantment(enchantment) || (itemA.getEnchantmentLevel(enchantment) >= enchantment.value().getMaxLevel())) {
                leftoverBricks.add(brick);
                continue;
            }
            freeSlots -= brick.shape().getWidthInSlots();
            if (freeSlots >= 0) {
                bricksA = bricksA.addBrick(brick);
            }
            else {
                leftoverBricks.add(brick);
                break;
            }
        }
        leftoverBricks.addAll(bricksToFill);
        bricksB = bricksB.addBricks(leftoverBricks, false);
        itemA.set(ModDataComponents.ENCHANTMENT_BRICKS, bricksA);
        itemB.set(ModDataComponents.ENCHANTMENT_BRICKS, bricksB);

        return new Pair<>(itemA, itemB);
    }
}
