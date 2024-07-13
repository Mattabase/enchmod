package team.lodestar.enchmod.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
import team.lodestar.enchmod.common.EnchantingTableAccess;

@Mixin(EnchantingTableBlockEntity.class)
public abstract class EnchantmentTableBlockEntityMixin extends BlockEntity implements EnchantingTableAccess {

    @Unique
    private final ItemStackHandler items = new ItemStackHandler(10) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    @Override
    public ItemStackHandler getItems() {
        return items;
    }

    public EnchantmentTableBlockEntityMixin(BlockEntityType<?> pType, BlockPos pPos, BlockState pBlockState) {
        super(pType, pPos, pBlockState);
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void saveItems(CompoundTag pTag, HolderLookup.Provider pRegistries, CallbackInfo ci) {
        pTag.put("items", items.serializeNBT(pRegistries));
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void loadItems(CompoundTag pTag, HolderLookup.Provider pRegistries, CallbackInfo ci) {
        items.deserializeNBT(pRegistries, pTag.getCompound("items"));
    }
}
