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
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import team.lodestar.enchmod.core.handlers.AnvilHandler;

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

    @Inject(method = "mayPickup", at = @At(value = "HEAD"), cancellable = true)
    protected void mayPickup(Player player, boolean hasStack, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue((player.hasInfiniteMaterials() || player.experienceLevel >= this.cost.get()) || (this.cost.get() <= 0));
    }

    @Inject(method = "onTake", at = @At(value = "HEAD"))
    private void onTake(Player player, ItemStack stack, CallbackInfo ci) {
        AnvilMenu menu = (AnvilMenu) (Object) this;

        ItemStack itemA = this.inputSlots.getItem(0);
        ItemStack itemB = this.inputSlots.getItem(1);
        AnvilHandler.ItemPair pair = new AnvilHandler.ItemPair(itemA, itemB);
        AnvilHandler.combineItems(pair, itemName);
        enchmod$cachedLeftoverItem = pair.b;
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
        AnvilHandler.ItemPair pair = new AnvilHandler.ItemPair(itemA, itemB);
        boolean changed = AnvilHandler.combineItems(pair, itemName);
        ItemStack itemC = pair.a;
        this.cost.set(0);
        if (itemC == null || !changed) {
            this.resultSlots.setItem(0, ItemStack.EMPTY);
        }
        else {
            this.resultSlots.setItem(0, itemC);
            broadcastChanges();
        }
    }
}
