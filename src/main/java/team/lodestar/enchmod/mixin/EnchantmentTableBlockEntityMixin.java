package team.lodestar.enchmod.mixin;

import com.mojang.serialization.JsonOps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.RegistryOps;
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
import static net.minecraft.nbt.Tag.TAG_LIST;

@Mixin(EnchantingTableBlockEntity.class)
public abstract class EnchantmentTableBlockEntityMixin extends BlockEntity implements EnchantingTableAccessor {

    @Unique
    private List<Optional<EnchantmentBrick>> bricks = new ArrayList<>();

    @Unique
    private final ItemStackHandler items = new ItemStackHandler(2) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    @Unique
    private EnchantmentTableInfo info = EnchantmentTableInfo.DEFAULT;

    @Override
    public ItemStackHandler getItems() {
        return items;
    }

    @Override
    public List<Optional<EnchantmentBrick>> getBricks() {
        return bricks;
    }

    @Override
    public void setBricks(List<Optional<EnchantmentBrick>> bricks) {
        this.bricks = bricks;
    }

    @Override
    public EnchantmentTableInfo getInfo() {
        return info;
    }

    @Override
    public void setInfo(EnchantmentTableInfo info) {
        this.info = info;
    }

    public EnchantmentTableBlockEntityMixin(BlockEntityType<?> pType, BlockPos pPos, BlockState pBlockState) {
        super(pType, pPos, pBlockState);
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void enchMod$saveAdditional(CompoundTag pTag, HolderLookup.Provider pRegistries, CallbackInfo ci) {
        pTag.put("items", items.serializeNBT(pRegistries));
        pTag.put("bricks", EnchantmentBrick.LIST_CODEC.encodeStart(NbtOps.INSTANCE, getBricks()).getOrThrow());
        pTag.put("info", EnchantmentTableInfo.CODEC.encodeStart(NbtOps.INSTANCE, info).getOrThrow());
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void enchMod$loadAdditional(CompoundTag pTag, HolderLookup.Provider pRegistries, CallbackInfo ci) {
        items.deserializeNBT(pRegistries, pTag.getCompound("items"));
        bricks = EnchantmentBrick.LIST_CODEC.parse(NbtOps.INSTANCE, pTag.getList("bricks", TAG_COMPOUND)).result().orElse(new ArrayList<>());
        info = EnchantmentTableInfo.CODEC.parse(NbtOps.INSTANCE, pTag.getCompound("info")).result().orElse(EnchantmentTableInfo.DEFAULT);
    }
}
