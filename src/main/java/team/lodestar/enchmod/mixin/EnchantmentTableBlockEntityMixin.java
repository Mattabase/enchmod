package team.lodestar.enchmod.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.EnchantmentTableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EnchantmentTableBlockEntity.class)
public abstract class EnchantmentTableBlockEntityMixin extends BlockEntity {

    private final ItemStackHandler items = new ItemStackHandler(10) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    public EnchantmentTableBlockEntityMixin(BlockEntityType<?> pType, BlockPos pPos, BlockState pBlockState) {
        super(pType, pPos, pBlockState);
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void saveItems(CompoundTag pTag, CallbackInfo ci) {
        pTag.put("items", items.serializeNBT());
    }

    @Inject(method = "load", at = @At("TAIL"))
    private void loadItems(CompoundTag pTag, CallbackInfo ci) {
        items.deserializeNBT(pTag.getCompound("items"));
    }
}
