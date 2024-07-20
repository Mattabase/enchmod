package team.lodestar.enchmod.common.enchant;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;
import team.lodestar.enchmod.listeners.NewEnchantmentDataReloadListener;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;

public class EnchantRollProvider {

    private static final int CHECKED_RADIUS = 2;
    private static final int BASE_MINIMUM_ROLLS = 1;
    private static final int BASE_MAXIMUM_ROLLS = 3;
    private static final int BOOKSHELVES_PER_ROLL = 5;
    private static final int MAXIMUM_ROLLS = 6;
    private static final RandomSource RANDOM = RandomSource.create();

    public static List<EnchantmentBrick> rollRandomBricks(Level level, BlockPos tablePos, ItemStack stack, RegistryAccess access) {
        NearbyInfo nearby = getNearbyInfo(level, tablePos);
        int rolls = RANDOM.nextInt(BASE_MINIMUM_ROLLS, BASE_MAXIMUM_ROLLS + 1) + nearby.bookshelfCount() / BOOKSHELVES_PER_ROLL;
        List<Holder<Enchantment>> enchantments = access
            .registryOrThrow(Registries.ENCHANTMENT)
            .getTag(EnchantmentTags.IN_ENCHANTING_TABLE)
            .get()
            .stream()
            .filter(stack::isPrimaryItemFor)
            .toList();

        if (rolls > MAXIMUM_ROLLS)
            rolls = MAXIMUM_ROLLS;

        List<EnchantmentBrick> bricks = new ArrayList<>();
        for (int i = 0; i < rolls; i++) {
            ResourceKey<Enchantment> chosenEnchant = enchantments.get(RANDOM.nextInt(enchantments.size())).unwrapKey().get();
            bricks.add(NewEnchantmentDataReloadListener.getEnchantmentShape(chosenEnchant));
        }

        return bricks;
    }

    private static NearbyInfo getNearbyInfo(Level level, BlockPos pos) {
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

        return new NearbyInfo(bookshelfCount);
    }

    private record NearbyInfo(int bookshelfCount) {}
}
