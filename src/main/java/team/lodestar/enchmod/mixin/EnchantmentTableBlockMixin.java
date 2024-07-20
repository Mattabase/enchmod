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
import net.minecraft.world.level.block.entity.EnchantingTableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.injection.Inject;
import team.lodestar.enchmod.accessor.EnchantingTableAccess;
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
        return new SimpleMenuProvider((id, inventory, player) -> new NewEnchantingTableMenu(
            id,
            inventory,
            ((EnchantingTableAccess)level.getBlockEntity(pos)).getItems(),
            ContainerLevelAccess.create(level, pos)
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
        EnchantingTableAccess access = (EnchantingTableAccess) pLevel.getBlockEntity(pPos);

        for (int i = 0; i < access.getItems().getSlots(); i++)
            Containers.dropItemStack(pLevel, pPos.getX(), pPos.getY(), pPos.getZ(), access.getItems().getStackInSlot(i));

        super.onRemove(pState, pLevel, pPos, pNewState, pMovedByPiston);
    }
}
