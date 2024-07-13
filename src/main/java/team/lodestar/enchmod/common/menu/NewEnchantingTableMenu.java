package team.lodestar.enchmod.common.menu;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import team.lodestar.enchmod.Config;
import team.lodestar.enchmod.ModContent;
import team.lodestar.enchmod.common.item.component.EnchantSlots;
import team.lodestar.enchmod.common.item.component.ItemExperience;

public class NewEnchantingTableMenu extends AbstractContainerMenu {

    private final ContainerLevelAccess access;
    public static final int ITEM_SLOT = 0;
    public static final int LAPIS_SLOT = 1;
    public static final int UPGRADE_BUTTON = 0;

    public NewEnchantingTableMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new ItemStackHandler(10), ContainerLevelAccess.NULL);
    }

    public NewEnchantingTableMenu(int containerId, Inventory playerInventory, IItemHandler inventory, ContainerLevelAccess access) {
        super(ModContent.NEW_ENCHANTING_TABLE_MENU_TYPE.get(), containerId);
        this.access = access;

        addSlot(new ModularSlotItemHandler(inventory, ITEM_SLOT, 80, 95, true, stack -> stack.isEnchantable() || stack.isEnchanted(), () -> getLapisSlot().setActive(true), () -> getLapisSlot().setActive(false)));
        addSlot(new ModularSlotItemHandler(inventory, LAPIS_SLOT, 115, 78, false, stack -> stack.is(Items.LAPIS_LAZULI)));

        for (int l = 0; l < 3; l++)
            for (int j1 = 0; j1 < 9; j1++)
                addSlot(new Slot(playerInventory, j1 + l * 9 + 9, 8 + j1 * 18, 153 + l * 18));

        for (int l = 0; l < 9; l++)
            addSlot(new Slot(playerInventory, l, 8 + l * 18, 211));

        addDataSlot(new DataSlot() {
            @Override
            public int get() {
                return getEnchantItemSlot().getItem().getOrDefault(ModContent.ITEM_EXPERIENCE.get(), new ItemExperience(0)).xp();
            }

            @Override
            public void set(int pValue) {
                ItemExperience progress = getEnchantItemSlot().getItem().getOrDefault(ModContent.ITEM_EXPERIENCE.get(), new ItemExperience(pValue));
                getEnchantItemSlot().getItem().set(ModContent.ITEM_EXPERIENCE, progress);
            }
        });
    }

    @Override
    public ItemStack quickMoveStack(Player player, int quickMovedSlotIndex) {
        Slot quickMovedSlot = slots.get(quickMovedSlotIndex);

        if (!quickMovedSlot.hasItem())
            return ItemStack.EMPTY;

        ItemStack movedStack = quickMovedSlot.getItem();

        if (quickMovedSlotIndex == LAPIS_SLOT || quickMovedSlotIndex == ITEM_SLOT) {
            if (!moveItemStackTo(movedStack, 1, 37, true))
                return ItemStack.EMPTY;
        }
        else {
            if (movedStack.getItem() == Items.LAPIS_LAZULI && getLapisSlot().isActive()) {
                if (!moveItemStackTo(movedStack, LAPIS_SLOT, LAPIS_SLOT + 1, false))
                    return ItemStack.EMPTY;
            }
            else if (movedStack.isEnchantable() || movedStack.isEnchanted()) {
                if (!moveItemStackTo(movedStack, ITEM_SLOT, ITEM_SLOT + 1, false))
                    return ItemStack.EMPTY;
            }
            else
                return ItemStack.EMPTY;
        }

        if (movedStack.isEmpty())
            quickMovedSlot.set(ItemStack.EMPTY);
        else
            quickMovedSlot.setChanged();

        return movedStack;
    }

    private void upgradeButtonClicked(Player player) {
        int itemXp = getEnchantItemSlot().getItem().getOrDefault(ModContent.ITEM_EXPERIENCE.get(), new ItemExperience(0)).xp();
        int unlockedSlots = getEnchantItemSlot().getItem().getOrDefault(ModContent.ENCHANT_SLOTS, new EnchantSlots(0)).count();
        int neededXp = Config.slotUpgradeCosts[unlockedSlots] - itemXp;
        int playerXp = player.totalExperience;

        if (playerXp < neededXp) {
            itemXp += playerXp;
            player.giveExperiencePoints(-playerXp);
        } else {
            player.giveExperiencePoints(-neededXp);
            itemXp = 0;
            unlockedSlots++;
            player.playSound(SoundEvents.PLAYER_LEVELUP, 1.0f, 0.9f);
        }

        getEnchantItemSlot().getItem().set(ModContent.ITEM_EXPERIENCE.get(), new ItemExperience(itemXp));
        getEnchantItemSlot().getItem().set(ModContent.ENCHANT_SLOTS.get(), new EnchantSlots(unlockedSlots));
    }

    @Override
    public boolean clickMenuButton(Player pPlayer, int pId) {
        switch (pId) {
            case UPGRADE_BUTTON -> upgradeButtonClicked(pPlayer);
        }

        return super.clickMenuButton(pPlayer, pId);
    }

    @Override
    public boolean stillValid(Player pPlayer) {
        return AbstractContainerMenu.stillValid(access, pPlayer, Blocks.ENCHANTING_TABLE);
    }

    public Slot getEnchantItemSlot() {
        return slots.get(ITEM_SLOT);
    }

    public ModularSlotItemHandler getLapisSlot() {
        return (ModularSlotItemHandler) slots.get(LAPIS_SLOT);
    }
}
