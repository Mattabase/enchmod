package team.lodestar.enchmod.common.enchanting;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;

public record EnchantmentTableInfo(int bookshelfCount) {

    public static final int CHECKED_RADIUS = 2;

    public static EnchantmentTableInfo getNearbyInfo(LevelAccessor level, BlockPos pos) {
        int bookshelfCount = 0;

        for (int x = -CHECKED_RADIUS; x <= CHECKED_RADIUS; x++) {
            for (int y = -CHECKED_RADIUS; y <= CHECKED_RADIUS; y++) {
                for (int z = -CHECKED_RADIUS; z <= CHECKED_RADIUS; z++) {
                    BlockState block = level.getBlockState(pos.offset(x, y, z));

                    if (block.is(Tags.Blocks.BOOKSHELVES))
                        bookshelfCount++;
                }
            }
        }

        return new EnchantmentTableInfo(bookshelfCount);
    }
}
