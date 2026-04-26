package team.lodestar.enchmod.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.EnchantingTableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.network.PacketDistributor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import team.lodestar.enchmod.Config;
import team.lodestar.enchmod.common.ModUtils;
import team.lodestar.enchmod.common.data.component.ItemExperienceDataComponent;
import team.lodestar.enchmod.common.data.component.WaywardItemEnchantmentsDataComponent;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;
import team.lodestar.enchmod.common.enchanting.EnchantmentTableInfo;
import team.lodestar.enchmod.common.network.payloads.EnchantmentTableUpgradeItemPayload;
import team.lodestar.enchmod.core.handlers.enchantment.EnchantmentComponentHandler;
import team.lodestar.enchmod.mixin_extras.EnchantingTableAccessor;
import team.lodestar.enchmod.registry.ModDataComponents;
import team.lodestar.enchmod.registry.ModSoundEvents;
import team.lodestar.lodestone.modules.core.easing.*;

import java.util.*;

import static net.minecraft.nbt.Tag.TAG_COMPOUND;

@Mixin(EnchantingTableBlockEntity.class)
public abstract class EnchantmentTableBlockEntityMixin extends BlockEntity implements EnchantingTableAccessor {

    @Unique
    private List<Optional<EnchantmentBrick>> enchmod$bricks = new ArrayList<>();

    @Unique
    private final ItemStackHandler enchmod$items = new ItemStackHandler(2) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    @Unique
    private EnchantmentTableInfo enchmod$info = EnchantmentTableInfo.DEFAULT;

    @Unique
    private int enchmod$scribbleSeed = 0;

    @Unique
    private int enchmod$currentPageIndex = 0;

    @Unique
    private int enchmod$nextPageIndex = 0;

    @Override
    public ItemStackHandler enchmod$getItems() {
        return enchmod$items;
    }

    @Override
    public List<Optional<EnchantmentBrick>> enchmod$getBricks() {
        return enchmod$bricks;
    }

    @Override
    public void enchmod$setBricks(List<Optional<EnchantmentBrick>> bricks) {
        this.enchmod$bricks = bricks;
    }

    @Override
    public EnchantmentTableInfo enchmod$getInfo() {
        return enchmod$info;
    }

    @Override
    public void enchmod$setInfo(EnchantmentTableInfo info) {
        this.enchmod$info = info;
    }

    @Override
    public int enchmod$getScribbleSeed() {
        return enchmod$scribbleSeed;
    }

    @Override
    public void enchmod$setScribbleSeed(int seed) {
        this.enchmod$scribbleSeed = seed;
    }

    @Override
    public int enchmod$getCurrentPageIndex() {
        return enchmod$currentPageIndex;
    }

    @Override
    public void enchmod$setCurrentPageIndex(int index) {
        this.enchmod$currentPageIndex = index;
    }

    @Override
    public int enchmod$getNextPageIndex() {
        return enchmod$nextPageIndex;
    }

    @Override
    public void enchmod$setNextPageIndex(int index) {
        this.enchmod$nextPageIndex = index;
    }

    public EnchantmentTableBlockEntityMixin(BlockEntityType<?> pType, BlockPos pPos, BlockState pBlockState) {
        super(pType, pPos, pBlockState);
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void enchmod$saveAdditional(CompoundTag pTag, HolderLookup.Provider pRegistries, CallbackInfo ci) {
        pTag.put("items", enchmod$items.serializeNBT(pRegistries));
        pTag.put("bricks", EnchantmentBrick.LIST_LOOKUP_CODEC.encodeStart(NbtOps.INSTANCE, enchmod$getBricks()).getOrThrow());
        pTag.put("info", EnchantmentTableInfo.CODEC.encodeStart(NbtOps.INSTANCE, enchmod$info).getOrThrow());
        pTag.putInt("scribbleSeed", enchmod$scribbleSeed);
        pTag.putInt("currentPageIndex", enchmod$currentPageIndex);
        pTag.putInt("nextPageIndex", enchmod$nextPageIndex);
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void enchmod$loadAdditional(CompoundTag pTag, HolderLookup.Provider pRegistries, CallbackInfo ci) {
        enchmod$items.deserializeNBT(pRegistries, pTag.getCompound("items"));
        enchmod$bricks = EnchantmentBrick.LIST_LOOKUP_CODEC.parse(NbtOps.INSTANCE, pTag.getList("bricks", TAG_COMPOUND)).result().orElse(new ArrayList<>());
        enchmod$info = EnchantmentTableInfo.CODEC.parse(NbtOps.INSTANCE, pTag.getCompound("info")).result().orElse(EnchantmentTableInfo.DEFAULT);
        enchmod$scribbleSeed = pTag.getInt("scribbleSeed");
        enchmod$currentPageIndex = pTag.getInt("currentPageIndex");
        enchmod$nextPageIndex = pTag.getInt("nextPageIndex");
    }

    @Unique
    List<UUID> enchmod$xpTransferPlayers = new LinkedList<>();

    @Override
    @Unique
    public void enchmod$addXpTransferPlayer(Player p) {
        enchmod$xpTransferPlayers.add(p.getUUID());
    }

    @Override
    @Unique
    public void enchmod$removeXpTransferPlayer(Player p) {
        enchmod$xpTransferPlayers.remove(p.getUUID());
    }

    @Override
    @Unique
    public void enchmod$xpTransferTick(Level level, BlockPos pos, BlockState state) {
        ItemStack heldItem = enchmod$items.getStackInSlot(0);
        if (heldItem.isEmpty()) return;
        WaywardItemEnchantmentsDataComponent component = heldItem.getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS, WaywardItemEnchantmentsDataComponent.EMPTY);
        int unlockedSlots = component.getEnchantmentBeltCapacity();
        if (unlockedSlots >= 9) return;
        int itemXp = heldItem.getOrDefault(ModDataComponents.ITEM_EXPERIENCE.get(), new ItemExperienceDataComponent(0)).xp();
        int neededXp = Config.slotUpgradeCosts[unlockedSlots];
        int remainingXp = neededXp - itemXp;

        boolean changed = false;
        for (int i = enchmod$xpTransferPlayers.size() - 1; i >= 0; i--) {
            UUID uuid = enchmod$xpTransferPlayers.get(i);
            Player player = level.getPlayerByUUID(uuid);
            if (player != null) {
                int playerXp = ModUtils.getTotalExperience(player);
                if ((playerXp <= 0) && (!player.isCreative())) {
                    enchmod$xpTransferPlayers.remove(i);
                    continue;
                }

                float fillProgress = (float)itemXp / neededXp;
                float easeMult = Math.max((1 - fillProgress) * 2f, 0.2f);
                float demandXpSmooth = (1 + unlockedSlots) * easeMult;
                int demandXp = ModUtils.ditherFloatToInt(demandXpSmooth, level.getGameTime());
                int takeXp = (player.isCreative()) ? remainingXp : Math.min(demandXp, remainingXp);
                int transferXp = (player.isCreative()) ? takeXp : Math.min(takeXp, playerXp);

                itemXp += transferXp;
                player.giveExperiencePoints(-transferXp);

                changed = true;
                continue;
            }
            enchmod$xpTransferPlayers.remove(i);
        }
        if (changed) {
            if (itemXp >= neededXp) {
                component = component.increaseEnchantmentCapacity(heldItem, 1);
                EnchantmentComponentHandler.modifyRarityForCapacity(heldItem, component);
                heldItem.set(ModDataComponents.ENCHANTMENT_BRICKS.get(), component);
                float randomPitch = Easing.SINE_IN_OUT.asWeighedRandom(level.getRandom(), 1.0f, 1.3f);
                level.playSound(null, getBlockPos(), ModSoundEvents.ENCHANTMENT_TABLE_UPGRADE.get(), SoundSource.BLOCKS, 1.0f, randomPitch);
                itemXp = 0;
                if (level instanceof ServerLevel serverLevel) {
                    PacketDistributor.sendToPlayersTrackingChunk(serverLevel, serverLevel.getChunk(pos).getPos(), new EnchantmentTableUpgradeItemPayload(pos));
                }
                enchmod$xpTransferPlayers.clear();
            }
            heldItem.set(ModDataComponents.ITEM_EXPERIENCE.get(), new ItemExperienceDataComponent(itemXp));
            enchmod$items.setStackInSlot(0, heldItem);
        }
    }
}
