package team.lodestar.enchmod.common.menu;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

import java.util.function.Predicate;

public class ModularSlotItemHandler extends SlotItemHandler {

    private boolean isActive = true;
    private Predicate<ItemStack> mayPlacePredicate;
    private Runnable onPlace;
    private Runnable onTake;

    public ModularSlotItemHandler(IItemHandler itemHandler, int index, int xPosition, int yPosition) {
        super(itemHandler, index, xPosition, yPosition);
    }

    public ModularSlotItemHandler(IItemHandler itemHandler, int index, int xPosition, int yPosition, boolean active, Predicate<ItemStack> mayPlacePredicate) {
        super(itemHandler, index, xPosition, yPosition);
        this.isActive = active;
        this.mayPlacePredicate = mayPlacePredicate;
    }

    public ModularSlotItemHandler(IItemHandler itemHandler, int index, int xPosition, int yPosition, boolean active, Predicate<ItemStack> mayPlacePredicate, Runnable onPlace, Runnable onTake) {
        super(itemHandler, index, xPosition, yPosition);
        this.isActive = active;
        this.mayPlacePredicate = mayPlacePredicate;
        this.onPlace = onPlace;
        this.onTake = onTake;
    }

    public void setActive(boolean active) {
        this.isActive = active;
    }

    @Override
    public boolean isActive() {
        return isActive;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        if (mayPlacePredicate != null)
            return mayPlacePredicate.test(stack);

        return super.mayPlace(stack);
    }

    @Override
    public void setByPlayer(ItemStack pStack) {
        super.setByPlayer(pStack);

        if (onPlace != null)
            onPlace.run();
    }

    @Override
    public void setByPlayer(ItemStack pNewStack, ItemStack pOldStack) {
        super.setByPlayer(pNewStack, pOldStack);

        if (onPlace != null)
            onPlace.run();
    }

    @Override
    public void onTake(Player pPlayer, ItemStack pStack) {
        super.onTake(pPlayer, pStack);

        if (onTake != null)
            onTake.run();
    }
}
