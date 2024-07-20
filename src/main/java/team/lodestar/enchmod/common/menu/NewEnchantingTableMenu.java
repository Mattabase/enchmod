package team.lodestar.enchmod.common.menu;

import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import team.lodestar.enchmod.Config;
import team.lodestar.enchmod.ModContent;
import team.lodestar.enchmod.common.enchant.EnchantmentBrick;
import team.lodestar.enchmod.common.ModUtils;
import team.lodestar.enchmod.common.item.component.ItemEnchantmentBricks;
import team.lodestar.enchmod.common.item.component.ItemExperience;
import team.lodestar.enchmod.listeners.NewEnchantmentDataReloadListener;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class NewEnchantingTableMenu extends AbstractContainerMenu {

    private final ContainerLevelAccess access;
    private final Random rand = new Random();
    private final int[] bookRows = new int[6];
    private int syncCounter = 0; // used so that the client-side screen knows when a reroll happened
    public static final int ITEM_SLOT = 0;
    public static final int LAPIS_SLOT = 1;
    public static final int UPGRADE_BUTTON = 0;
    public static final int REROLL_BUTTON = 1;

    public NewEnchantingTableMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new ItemStackHandler(2), ContainerLevelAccess.NULL);
    }

    public NewEnchantingTableMenu(int containerId, Inventory playerInventory, IItemHandler inventory, ContainerLevelAccess access) {
        super(ModContent.NEW_ENCHANTING_TABLE_MENU_TYPE.get(), containerId);
        this.access = access;

        addSlot(new ModularSlotItemHandler(inventory, ITEM_SLOT, 80, 95, true, stack -> stack.isEnchantable() || stack.isEnchanted(), () -> getLapisSlot().setActive(true), () -> getLapisSlot().setActive(false)));
        addSlot(new ModularSlotItemHandler(inventory, LAPIS_SLOT, 115, 76, getEnchantItemSlot().hasItem(), stack -> stack.is(Items.LAPIS_LAZULI)));

        for (int l = 0; l < 3; l++)
            for (int j1 = 0; j1 < 9; j1++)
                addSlot(new Slot(playerInventory, j1 + l * 9 + 9, 8 + j1 * 18, 153 + l * 18));

        for (int l = 0; l < 9; l++)
            addSlot(new Slot(playerInventory, l, 8 + l * 18, 211));

        for (int i = 0; i < bookRows.length; i++)
            addDataSlot(DataSlot.shared(bookRows, i));

        addDataSlot(new DataSlot() {
            @Override
            public int get() {
                return syncCounter;
            }

            @Override
            public void set(int pValue) {
                syncCounter = pValue;
            }
        });
    }

    @Override
    public ItemStack quickMoveStack(Player player, int quickMovedSlotIndex) {
        Slot quickMovedSlot = slots.get(quickMovedSlotIndex);

        if (!quickMovedSlot.hasItem())
            return ItemStack.EMPTY;

        ItemStack rawStack = quickMovedSlot.getItem();
        ItemStack movedStack = rawStack.copy();

        if (quickMovedSlotIndex == LAPIS_SLOT || quickMovedSlotIndex == ITEM_SLOT) {
            if (!moveItemStackTo(rawStack, 2, 38, true))
                return ItemStack.EMPTY;
        }
        else {
            if (rawStack.getItem() == Items.LAPIS_LAZULI && getLapisSlot().isActive()) {
                if (!moveItemStackTo(rawStack, LAPIS_SLOT, LAPIS_SLOT + 1, false))
                    return ItemStack.EMPTY;
            }
            else if (rawStack.isEnchantable() || rawStack.isEnchanted()) {
                if (!moveItemStackTo(rawStack, ITEM_SLOT, ITEM_SLOT + 1, false))
                    return ItemStack.EMPTY;
            }
            else
                return ItemStack.EMPTY;
        }

        if (rawStack.isEmpty())
            quickMovedSlot.set(ItemStack.EMPTY);
        else
            quickMovedSlot.setChanged();

        return movedStack;
    }

    private void upgradeButtonClicked(Player player) {
        ItemEnchantmentBricks itemBricks = getEnchantItemSlot().getItem().getOrDefault(ModContent.ENCHANTMENT_BRICKS, ItemEnchantmentBricks.EMPTY);
        int unlockedSlots = itemBricks.capacity();
        int itemXp = getEnchantItemSlot().getItem().getOrDefault(ModContent.ITEM_EXPERIENCE.get(), new ItemExperience(0)).xp();
        int neededXp = Config.slotUpgradeCosts[unlockedSlots] - itemXp;
        int playerXp = ModUtils.getTotalExperience(player);

        if (playerXp < neededXp) {
            itemXp += playerXp;
            player.giveExperiencePoints(-playerXp);
        } else {
            player.giveExperiencePoints(-neededXp);
            itemXp = 0;
            access.execute((level, pos) -> level.playSound(null, pos, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 1.0F, 2));
            getEnchantItemSlot().getItem().set(ModContent.ENCHANTMENT_BRICKS.get(), itemBricks.increaseCapacity(1));
        }

        getEnchantItemSlot().getItem().set(ModContent.ITEM_EXPERIENCE.get(), new ItemExperience(itemXp));
    }

    private void rerollButtonClicked(Player player) {
        getLapisSlot().remove(1);
        rollRandomEnchantments(player.registryAccess());
        notifyClientOfReroll();
    }

    private void rollRandomEnchantments(RegistryAccess registryAccess) {
        int[] rows = new int[bookRows.length];
        Arrays.fill(rows, -1);

        int runesLeft = rand.nextInt(1, 5);
        while (runesLeft > 0) {
            int i = rand.nextInt(rows.length);

            if (rows[i] != -1)
                continue;

            List<ResourceKey<Enchantment>> possibleEnchants = NewEnchantmentDataReloadListener.ENCHANTMENT_DATA.keySet().stream().toList();
            Registry<Enchantment> enchantmentRegistry = registryAccess.registryOrThrow(Registries.ENCHANTMENT);
            ResourceKey<Enchantment> key = possibleEnchants.get(rand.nextInt(possibleEnchants.size()));
            rows[i] = enchantmentRegistry.getId(key);
            runesLeft--;
        }

        System.arraycopy(rows, 0, bookRows, 0, rows.length);
    }

    // this method's name is a little misleading. the client receives the reroll info via bookGrid's dataslots,
    // but we need the client to execute some code the moment they receive the update. syncCounter is for that
    private void notifyClientOfReroll() {
        syncCounter++;
    }

    private void notifyClientOfEnchantSuccess() {
        syncCounter += 2;
    }

    private void enchantmentBrickOnBookClicked(RegistryAccess access, int row, int enchantmentId) {
        Registry<Enchantment> enchantmentRegistry = access.registryOrThrow(Registries.ENCHANTMENT);
        EnchantmentBrick enchantmentBrick = NewEnchantmentDataReloadListener.getEnchantmentShape(enchantmentRegistry, enchantmentId);
        ItemEnchantmentBricks itemBricks = getEnchantItemSlot().getItem().getOrDefault(ModContent.ENCHANTMENT_BRICKS, new ItemEnchantmentBricks(new ArrayList<>(), 0));

        if (enchantmentBrick.shapeType().getWidthInSlots() > itemBricks.capacity() - itemBricks.occupiedCount())
            return;

        getEnchantItemSlot().getItem().set(ModContent.ENCHANTMENT_BRICKS, itemBricks.addBrick(enchantmentBrick));
        bookRows[row] = -1;
        notifyClientOfEnchantSuccess();
    }

    @Override
    public boolean clickMenuButton(Player pPlayer, int pId) {
        switch (pId) {
            case UPGRADE_BUTTON -> upgradeButtonClicked(pPlayer);
            case REROLL_BUTTON -> rerollButtonClicked(pPlayer);
            // otherwise, a rune brick was clicked
            default -> {
                int row = pId - 2;
                int enchantmentId = bookRows[row];
                enchantmentBrickOnBookClicked(pPlayer.registryAccess(), row, enchantmentId);
            }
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

    public int getSyncCounter() {
        return syncCounter;
    }

    public int[] getBookRows() {
        return bookRows;
    }
}
