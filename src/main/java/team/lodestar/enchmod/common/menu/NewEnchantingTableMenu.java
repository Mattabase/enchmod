package team.lodestar.enchmod.common.menu;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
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
import net.neoforged.neoforge.registries.DeferredHolder;
import team.lodestar.enchmod.Config;
import team.lodestar.enchmod.common.enchanting.EnchantRollProvider;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;
import team.lodestar.enchmod.common.ModUtils;
import team.lodestar.enchmod.common.data.component.EnchantmentBrickDataComponent;
import team.lodestar.enchmod.common.data.component.ItemExperienceDataComponent;
import team.lodestar.enchmod.registry.ModDataComponents;
import team.lodestar.enchmod.registry.ModMenuTypes;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.lodestone.helpers.RandomHelper;

import java.util.*;

public class NewEnchantingTableMenu extends AbstractContainerMenu {

    private final ContainerLevelAccess access;
    private final Player player;
    private final RandomSource random;
    private final int[] bookRows = new int[6];
    private int syncCounter = 0; // used so that the client-side screen knows when a reroll happened
    private boolean itemWasEnchanted = false;
    public static final int ITEM_SLOT = 0;
    public static final int LAPIS_SLOT = 1;
    public static final int UPGRADE_BUTTON = 0;
    public static final int REROLL_BUTTON = 1;

    public long mostRecentSound = 0;

    public NewEnchantingTableMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new ItemStackHandler(2), ContainerLevelAccess.NULL);
    }

    public NewEnchantingTableMenu(int containerId, Inventory playerInventory, IItemHandler inventory, ContainerLevelAccess access) {
        super(ModMenuTypes.NEW_ENCHANTING_TABLE_MENU_TYPE.get(), containerId);
        this.access = access;
        this.player = playerInventory.player;
        this.random = player.getRandom();
        addSlot(new ModularSlotItemHandler(inventory, ITEM_SLOT, 80, 102, true, stack -> stack.isEnchantable() || stack.isEnchanted(),
                () -> toggleLapisSlot(true), () -> toggleLapisSlot(false)));
        addSlot(new ModularSlotItemHandler(inventory, LAPIS_SLOT, 115, 83, getEnchantItemSlot().hasItem(), stack -> stack.is(Items.LAPIS_LAZULI)));

        for (int l = 0; l < 3; l++)
            for (int j1 = 0; j1 < 9; j1++)
                addSlot(new Slot(playerInventory, j1 + l * 9 + 9, 8 + j1 * 18, 160 + l * 18));

        for (int l = 0; l < 9; l++)
            addSlot(new Slot(playerInventory, l, 8 + l * 18, 218));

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


    public void toggleLapisSlot(boolean value) {
        getLapisSlot().setActive(value);
        playSound(value ? ModSoundEvents.ENCHANTMENT_TABLE_OPEN : ModSoundEvents.ENCHANTMENT_TABLE_CLOSE);
        if (itemWasEnchanted) {
            itemWasEnchanted = false;
            access.execute((level, pos) -> level.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS));
        }
    }

    private void upgradeButtonClicked(Player player) {
        ItemStack heldItem = getEnchantItemSlot().getItem();
        EnchantmentBrickDataComponent itemBricks = heldItem.getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS, EnchantmentBrickDataComponent.EMPTY);
        int unlockedSlots = itemBricks.capacity();
        int itemXp = heldItem.getOrDefault(ModDataComponents.ITEM_EXPERIENCE.get(), new ItemExperienceDataComponent(0)).xp();
        int neededXp = Config.slotUpgradeCosts[unlockedSlots] - itemXp;
        int playerXp = ModUtils.getTotalExperience(player);

        if (player.isCreative() || playerXp >= neededXp) {
            player.giveExperiencePoints(-neededXp);
            itemXp = 0;
            playSound(ModSoundEvents.ENCHANTMENT_TABLE_UPGRADE, 1.2f);
            heldItem.set(ModDataComponents.ENCHANTMENT_BRICKS.get(), itemBricks.increaseCapacity(1));
        }
        else {
            itemXp += playerXp;
            player.giveExperiencePoints(-playerXp);
        }
        heldItem.set(ModDataComponents.ITEM_EXPERIENCE.get(), new ItemExperienceDataComponent(itemXp));
    }

    private void rerollButtonClicked(Player player) {
        if (!player.isCreative()) {
            getLapisSlot().remove(1);
        }
        playSound(ModSoundEvents.ENCHANTMENT_TABLE_REROLL);
        rollRandomEnchantments(player.registryAccess());
        notifyClientOfReroll();
    }

    public void playSound(Holder<SoundEvent> soundEvent) {
        playSound(soundEvent, 1);
    }
    public void playSound(Holder<SoundEvent> soundEvent, float pitch) {
        if (!player.level().isClientSide) {
            long gameTime = player.level().getGameTime();
            if (mostRecentSound != gameTime) {
                float randomPitch = RandomHelper.randomBetween(random, 0.9f, 1.1f) * pitch;
                access.execute((level, pos) -> level.playSound(null, pos, soundEvent.value(), SoundSource.BLOCKS, 1.0F, randomPitch));
                mostRecentSound = gameTime;
            }
        }
    }

    private void rollRandomEnchantments(RegistryAccess registryAccess) {
        int[] rows = new int[bookRows.length];
        Arrays.fill(rows, -1);

        List<EnchantmentBrick> rollResult = access.evaluate(
            (level, pos) -> EnchantRollProvider.rollRandomBricks(level, pos, getEnchantItemSlot().getItem(), registryAccess))
            .orElseThrow();

        while (!rollResult.isEmpty()) {
            int i = random.nextInt(rows.length);
            if (rows[i] != -1)
                continue;

            rows[i] = registryAccess.registryOrThrow(Registries.ENCHANTMENT).getId(rollResult.removeLast().enchantment().unwrapKey().get());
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

    private void enchantmentBrickOnBookClicked(RegistryAccess registryAccess, int row, int enchantmentId) {
        ItemStack heldItem = getEnchantItemSlot().getItem();
        Registry<Enchantment> enchantmentRegistry = registryAccess.registryOrThrow(Registries.ENCHANTMENT);
        EnchantmentBrick enchantmentBrick = EnchantmentBrick.getEnchantmentNetworkedBrick(enchantmentRegistry, enchantmentId);
        Holder<Enchantment> enchantment = enchantmentBrick.enchantment();
        if (heldItem.getEnchantmentLevel(enchantment) >= enchantment.value().getMaxLevel()) {
            playNoSound();
            return;
        }

        EnchantmentBrickDataComponent itemBricks = getEnchantItemSlot().getItem().getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS, new EnchantmentBrickDataComponent(new ArrayList<>(), 0));

        if (enchantmentBrick.shapeType().getWidthInSlots() > itemBricks.capacity() - itemBricks.occupiedCount()) {
            playNoSound();
            return;
        }

        if (!EnchantRollProvider.canBeApplied(registryAccess, heldItem, enchantment)) {
            playNoSound();
            return;
        }


        getEnchantItemSlot().getItem().set(ModDataComponents.ENCHANTMENT_BRICKS, itemBricks.addBrick(enchantmentBrick));
        bookRows[row] = -1;
        notifyClientOfEnchantSuccess();
        itemWasEnchanted = true;
    }

    public void playNoSound() {
        playSound(ModSoundEvents.NO);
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
