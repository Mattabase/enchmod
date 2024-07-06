package team.lodestar.enchmod.common.menu;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import team.lodestar.enchmod.ModContent;

public class NewEnchantmentMenu extends AbstractContainerMenu {

    private final Container container = new SimpleContainer(10) {
        @Override
        public void setChanged() {
            super.setChanged();
            NewEnchantmentMenu.this.slotsChanged(this);
        }
    };

    public NewEnchantmentMenu(int containerId, Player player, BlockPos pos) {
        super(ModContent.NEW_ENCHANTMENT_MENU.get(), containerId);
        setupSlots();
        layoutPlayerInventorySlots(player.getInventory(), 8, 153);
    }

    private void setupSlots() {
        addSlot(new Slot(container, 0, 80, 95));

        for (int i = 0; i < 9; i++)
            addSlot(new Slot(container, i + 1, 8 + i * 18, 119));
    }

    private int addSlotRange(Container playerInventory, int index, int x, int y, int amount, int dx) {
        for (int i = 0; i < amount; i++) {
            addSlot(new Slot(playerInventory, index, x, y));
            x += dx;
            index++;
        }

        return index;
    }

    private int addSlotBox(Container playerInventory, int index, int x, int y, int horAmount, int dx, int verAmount, int dy) {
        for (int j = 0; j < verAmount; j++) {
            index = addSlotRange(playerInventory, index, x, y, horAmount, dx);
            y += dy;
        }

        return index;
    }

    private void layoutPlayerInventorySlots(Container playerInventory, int leftCol, int topRow) {
        // Player inventory
        addSlotBox(playerInventory, 9, leftCol, topRow, 9, 18, 3, 18);

        // Hotbar
        topRow += 58;
        addSlotRange(playerInventory, 0, leftCol, topRow, 9, 18);
    }
}
