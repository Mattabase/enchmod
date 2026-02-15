package team.lodestar.enchmod.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.EnchantingTableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;
import team.lodestar.enchmod.common.enchanting.EnchantmentTableInfo;
import team.lodestar.enchmod.mixin_extras.EnchantingTableAccessor;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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
}
