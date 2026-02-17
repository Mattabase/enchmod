package team.lodestar.enchmod.common.menu;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.EnchantingTableBlockEntity;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.network.PacketDistributor;
import team.lodestar.enchmod.Config;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.enchanting.*;
import team.lodestar.enchmod.common.ModUtils;
import team.lodestar.enchmod.common.data.component.WaywardItemEnchantmentsDataComponent;
import team.lodestar.enchmod.common.data.component.ItemExperienceDataComponent;
import team.lodestar.enchmod.common.network.payloads.EnchantmentTableUpdateBricksPayload;
import team.lodestar.enchmod.mixin_extras.EnchantingTableAccessor;
import team.lodestar.enchmod.registry.ModDataComponents;
import team.lodestar.enchmod.registry.ModMenuTypes;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.helpers.block.BlockStateHelper;
import team.lodestar.lodestone.registry.common.tag.*;

import java.util.*;

public class NewEnchantingTableMenu extends AbstractContainerMenu {

    public static final int BRICK_SLOTS = 6;
    public static final int PAGE_COUNT = 20;

    private final ContainerLevelAccess access;

    private final Player player;
    private final BlockPos enchantingTablePos;
    private final RandomSource random;
    private final RandomSource brickRandom = RandomSource.create();

    private List<Optional<EnchantmentBrick>> bricks = new ArrayList<>();

    public static final int ITEM_SLOT = 0;
    public static final int LAPIS_SLOT = 1;
    public static final int UPGRADE_BUTTON_PRESS = 0;
    public static final int UPGRADE_BUTTON_RELEASE = 1;
    public static final int REROLL_BUTTON = 2;

    public long mostRecentSound = 0;

    public static NewEnchantingTableMenu create(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf data) {
        var blockPos = BlockPos.STREAM_CODEC.decode(data);
        var bricks = EnchantmentBrick.LIST_STREAM_LOOKUP_CODEC.decode(data);
        var scribbleSeed = data.readInt();
        return new NewEnchantingTableMenu(containerId, playerInventory, new ItemStackHandler(2), ContainerLevelAccess.NULL, blockPos, bricks, scribbleSeed);
    }

    public static void writeData(RegistryFriendlyByteBuf data, BlockPos pos, List<Optional<EnchantmentBrick>> bricks, int scribbleSeed) {
        BlockPos.STREAM_CODEC.encode(data, pos);
        EnchantmentBrick.LIST_STREAM_LOOKUP_CODEC.encode(data, bricks);
        data.writeInt(scribbleSeed);
    }

    public NewEnchantingTableMenu(int containerId, Inventory playerInventory, EnchantingTableAccessor enchantingTable, ContainerLevelAccess access) {
        this(containerId, playerInventory, enchantingTable.enchmod$getItems(), access, ((EnchantingTableBlockEntity) enchantingTable).getBlockPos(), enchantingTable.enchmod$getBricks(), enchantingTable.enchmod$getScribbleSeed());
    }

    public NewEnchantingTableMenu(int containerId, Inventory playerInventory, IItemHandler inventory, ContainerLevelAccess access, BlockPos enchantingTablePos, List<Optional<EnchantmentBrick>> bricks, int scribbleSeed) {
        super(ModMenuTypes.NEW_ENCHANTING_TABLE_MENU_TYPE.get(), containerId);
        this.access = access;
        this.player = playerInventory.player;
        this.enchantingTablePos = enchantingTablePos;
        this.random = player.getRandom();
        addSlot(new ModularSlotItemHandler(inventory, ITEM_SLOT, 80, 93, true, this::isValidItem,
                () -> moveItem(true), () -> moveItem(false)));
        addSlot(new ModularSlotItemHandler(inventory, LAPIS_SLOT, 115, 83, getEnchantItemSlot().hasItem(), stack -> stack.is(Items.LAPIS_LAZULI)));

        for (int l = 0; l < 3; l++)
            for (int j1 = 0; j1 < 9; j1++)
                addSlot(new Slot(playerInventory, j1 + l * 9 + 9, 8 + j1 * 18, 160 + l * 18));

        for (int l = 0; l < 9; l++)
            addSlot(new Slot(playerInventory, l, 8 + l * 18, 218));

        getEnchantingTable().ifPresent(e -> e.enchmod$setScribbleSeed(scribbleSeed));
        setBricks(new ArrayList<>(bricks), false);
    }

    @Override
    public boolean clickMenuButton(Player pPlayer, int pId) {
        switch (pId) {
            case UPGRADE_BUTTON_PRESS -> upgradeButtonClicked(pPlayer);
            case UPGRADE_BUTTON_RELEASE -> upgradeButtonUnclicked(pPlayer);
            case REROLL_BUTTON -> rerollButtonClicked(pPlayer);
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
        } else {
            if (rawStack.getItem() == Items.LAPIS_LAZULI && getLapisSlot().isActive()) {
                if (!moveItemStackTo(rawStack, LAPIS_SLOT, LAPIS_SLOT + 1, false))
                    return ItemStack.EMPTY;
            } else if (rawStack.isEnchantable() || rawStack.isEnchanted()) {
                if (!moveItemStackTo(rawStack, ITEM_SLOT, ITEM_SLOT + 1, false))
                    return ItemStack.EMPTY;
            } else
                return ItemStack.EMPTY;
        }

        if (rawStack.isEmpty())
            quickMovedSlot.set(ItemStack.EMPTY);
        else
            quickMovedSlot.setChanged();

        return movedStack;
    }

    public boolean isValidItem(ItemStack stack) {
        if (stack.is(LodestoneItemTags.ENCHANTMENT_HOLDER)) {
            return true;
        }
        return stack.isEnchantable() || stack.isEnchanted();
    }

    public void moveItem(boolean value) {
        getLapisSlot().setActive(value);
        playSound(value ? ModSoundEvents.ENCHANTMENT_TABLE_OPEN : ModSoundEvents.ENCHANTMENT_TABLE_CLOSE);
    }

    private void upgradeButtonClicked(Player player) {
        getEnchantingTable().ifPresent(e -> {
            e.enchmod$addXpTransferPlayer(player);
        });

//        ItemStack heldItem = getEnchantItemSlot().getItem();
//        WaywardItemEnchantmentsDataComponent component = heldItem.getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS, WaywardItemEnchantmentsDataComponent.EMPTY);
//        int unlockedSlots = component.getEnchantmentBeltCapacity();
//        int itemXp = heldItem.getOrDefault(ModDataComponents.ITEM_EXPERIENCE.get(), new ItemExperienceDataComponent(0)).xp();
//        int neededXp = Config.slotUpgradeCosts[unlockedSlots] - itemXp;
//        int playerXp = ModUtils.getTotalExperience(player);
//
//        if (player.isCreative() || playerXp >= neededXp) {
//            component = component.increaseEnchantmentCapacity(heldItem, 1);
//            heldItem.set(ModDataComponents.ENCHANTMENT_BRICKS.get(), component);
//            playSound(ModSoundEvents.ENCHANTMENT_TABLE_UPGRADE, 1.2f);
//            player.giveExperiencePoints(-neededXp);
//            itemXp = 0;
//        } else {
//            itemXp += playerXp;
//            player.giveExperiencePoints(-playerXp);
//        }
//        heldItem.set(ModDataComponents.ITEM_EXPERIENCE.get(), new ItemExperienceDataComponent(itemXp));
    }

    private void upgradeButtonUnclicked(Player player) {
        getEnchantingTable().ifPresent(e -> {
            e.enchmod$removeXpTransferPlayer(player);
        });
    }

    private void rerollButtonClicked(Player player) {
        if (!player.isCreative()) {
            getLapisSlot().remove(1);
        }
        playSound(ModSoundEvents.ENCHANTMENT_TABLE_REROLL);
        List<Optional<EnchantmentBrick>> rowBricks = new ArrayList<>();
        for (int i = 0; i < BRICK_SLOTS; i++) {
            rowBricks.add(Optional.empty());
        }

        List<EnchantmentBrick> rollResult = access.evaluate(
                        (level, pos) -> EnchantRollProvider.rollRandomBricks(level, getEnchantItemSlot().getItem(), pos))
                .orElseThrow();

        while (!rollResult.isEmpty()) {
            int i = random.nextInt(BRICK_SLOTS);
            if (rowBricks.get(i).isPresent()) {
                continue;
            }
            rowBricks.set(i, Optional.of(rollResult.removeLast()));
        }

        int seed = rowBricks.stream()
                .map(opt -> opt.map(Object::hashCode).orElse(0))
                .reduce(1, (a, b) -> 31 * a + b);

        List<Optional<EnchantmentBrick>> newBricks = new ArrayList<>(18);
        for (int i = 0; i < 18; i++) {
            newBricks.add(Optional.empty());
        }

        for (int row = 0; row < rowBricks.size(); row++) {
            if (rowBricks.get(row).isPresent()) {
                EnchantmentBrick brick = rowBricks.get(row).get();
                brickRandom.setSeed(Objects.hash(seed, row));
                int column = RandomHelper.randomBetween(brickRandom, 0, 3 - brick.shape().getWidthInSlots());
                newBricks.set(row * 3 + column, Optional.of(brick));
            }
        }

        getEnchantingTable().ifPresent(e -> {
            e.enchmod$setScribbleSeed(random.nextInt());
            BlockStateHelper.updateAndNotifyState(player.level(), getEnchantingTablePos());
        });

        setBricks(newBricks, true);
    }

    public int getNextPageIndex(EnchantingTableAccessor table) {
        int currentIdx = table.enchmod$getCurrentPageIndex();
        while (true) {
            int nextIdx = random.nextInt(PAGE_COUNT);
            if (nextIdx != currentIdx) {
                table.enchmod$setNextPageIndex(nextIdx);
                return nextIdx;
            }
        }
    }

    public void playNoSound() {
        playSound(ModSoundEvents.NO);
    }

    public void playSound(Holder<SoundEvent> soundEvent) {
        playSound(soundEvent, 1);
    }

    public void playSound(Holder<SoundEvent> soundEvent, float pitch) {
        //TODO: the gametime check might not be needed, need to confirm.
        Level level = player.level();
        if (!level.isClientSide) {
            long gameTime = level.getGameTime();
            if (mostRecentSound != gameTime) {
                float randomPitch = RandomHelper.randomBetween(random, 0.9f, 1.1f) * pitch;
                access.execute((l, pos) -> l.playSound(null, pos, soundEvent.value(), SoundSource.BLOCKS, 1.0F, randomPitch));
                mostRecentSound = gameTime;
            }
        }
    }

    public void setBricks(List<Optional<EnchantmentBrick>> bricks, boolean update) {
        this.bricks = bricks;

        if (update) {
            Optional<EnchantingTableAccessor> enchantingTable = getEnchantingTable();
            enchantingTable.ifPresent(e -> e.enchmod$setBricks(bricks));
            if (player.level() instanceof ServerLevel serverLevel) {
                int scribbleSeed = 0;
                if (enchantingTable.isPresent()) {
                    scribbleSeed = enchantingTable.get().enchmod$getScribbleSeed();
                }
                PacketDistributor.sendToPlayersTrackingChunk(serverLevel, serverLevel.getChunk(getEnchantingTablePos()).getPos(), new EnchantmentTableUpdateBricksPayload(getEnchantingTablePos(), bricks, scribbleSeed));
            }
        }
    }

    public List<Optional<EnchantmentBrick>> getBricks() {
        return bricks;
    }

    public Optional<EnchantingTableAccessor> getEnchantingTable() {
        return Optional.ofNullable(player.level().getBlockEntity(getEnchantingTablePos()) instanceof EnchantingTableAccessor enchantingTable ? enchantingTable : null);
    }

    public BlockPos getEnchantingTablePos() {
        return enchantingTablePos;
    }

    public Slot getEnchantItemSlot() {
        return slots.get(ITEM_SLOT);
    }

    public ModularSlotItemHandler getLapisSlot() {
        return (ModularSlotItemHandler) slots.get(LAPIS_SLOT);
    }

    public RegistryAccess getRegistryAccess() {
        return player.registryAccess();
    }
}
