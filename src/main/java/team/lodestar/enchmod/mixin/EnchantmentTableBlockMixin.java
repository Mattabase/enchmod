package team.lodestar.enchmod.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import team.lodestar.enchmod.mixin_extras.EnchantingTableAccessor;
import team.lodestar.enchmod.common.menu.NewEnchantingTableMenu;

@Mixin(EnchantingTableBlock.class)
public abstract class EnchantmentTableBlockMixin extends Block {

    public EnchantmentTableBlockMixin(Properties p_49795_) {
        super(p_49795_);
    }

    /**
     * @author Trivaxy
     * @reason We're throwing out all the old enchantment table logic, compatibility here is moot anyway
     */
    @Override
    @Overwrite
    public MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        var inventory = level.getBlockEntity(pos) instanceof EnchantingTableAccessor accessor ? accessor.getItems() : new ItemStackHandler(2);
        return new SimpleMenuProvider((containerId, playerInventory, player) -> new NewEnchantingTableMenu(
                containerId,
                playerInventory,
                inventory,
                ContainerLevelAccess.create(level, pos),
                pos
        ), Component.empty());
    }

    /**
     * @author Trivaxy
     * @reason We're throwing out all the old enchantment table logic, compatibility here is moot anyway
     */
    @Override
    @Overwrite
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            serverPlayer.openMenu(state.getMenuProvider(level, pos));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState pState, Level pLevel, BlockPos pPos, BlockState pNewState, boolean pMovedByPiston) {
        EnchantingTableAccessor access = (EnchantingTableAccessor) pLevel.getBlockEntity(pPos);

        for (int i = 0; i < access.getItems().getSlots(); i++)
            Containers.dropItemStack(pLevel, pPos.getX(), pPos.getY(), pPos.getZ(), access.getItems().getStackInSlot(i));

        super.onRemove(pState, pLevel, pPos, pNewState, pMovedByPiston);
    }
}
