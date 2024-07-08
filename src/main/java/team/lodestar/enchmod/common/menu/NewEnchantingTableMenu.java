package team.lodestar.enchmod.common.menu;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import team.lodestar.enchmod.ModContent;

public class NewEnchantingTableMenu extends AbstractContainerMenu {

    private ContainerLevelAccess access;

    public NewEnchantingTableMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new ItemStackHandler(1), ContainerLevelAccess.NULL);
    }

    public NewEnchantingTableMenu(int containerId, Inventory playerInventory, IItemHandler inventory, ContainerLevelAccess access) {
        super(ModContent.NEW_ENCHANTING_TABLE_MENU_TYPE.get(), containerId);
        this.access = access;

        addSlot(new SlotItemHandler(inventory, 0, 56, 17));

        for (int l = 0; l < 3; l++)
            for (int j1 = 0; j1 < 9; j1++)
                addSlot(new Slot(playerInventory, j1 + l * 9 + 9, 8 + j1 * 18, 103 + l * 18));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int quickMovedSlotIndex) {
        Slot quickMovedSlot = slots.get(quickMovedSlotIndex);

        if (!quickMovedSlot.hasItem())
            return ItemStack.EMPTY;

        ItemStack movedStack = quickMovedSlot.getItem();

        if (quickMovedSlotIndex == 0) {
            if (!moveItemStackTo(movedStack, 1, 36, true))
                return ItemStack.EMPTY;
        }
        else {
            if (movedStack.getItem() == Items.LAPIS_LAZULI)
                if (!moveItemStackTo(movedStack, 0, 0, true))
                    return ItemStack.EMPTY;
        }

        if (movedStack.isEmpty())
            quickMovedSlot.set(ItemStack.EMPTY);
        else
            quickMovedSlot.setChanged();

        return movedStack;
    }

    @Override
    public boolean stillValid(Player pPlayer) {
        return AbstractContainerMenu.stillValid(access, pPlayer, Blocks.ENCHANTING_TABLE);
    }
}
