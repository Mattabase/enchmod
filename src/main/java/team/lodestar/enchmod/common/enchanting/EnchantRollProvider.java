package team.lodestar.enchmod.common.enchanting;

import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;
import team.lodestar.enchmod.listeners.NewEnchantmentDataReloadListener;

import java.util.ArrayList;
import java.util.List;

public class EnchantRollProvider {

    public static final int CHECKED_RADIUS = 2;
    public static final int BASE_MINIMUM_ROLLS = 1;
    public static final int BASE_MAXIMUM_ROLLS = 3;
    public static final int BOOKSHELVES_PER_ROLL = 5;
    public static final int MAXIMUM_ROLLS = 6;
    public static final int MAXIMUM_EFFECTIVE_BOOKSHELVES = (MAXIMUM_ROLLS - BASE_MAXIMUM_ROLLS) * BOOKSHELVES_PER_ROLL;
    private static final RandomSource RANDOM = RandomSource.create();

    public static List<EnchantmentBrick> rollRandomBricks(Level level, BlockPos tablePos, ItemStack stack, RegistryAccess access) {
        var nearby = getNearbyInfo(level, tablePos);
        int rolls = RANDOM.nextInt(BASE_MINIMUM_ROLLS, BASE_MAXIMUM_ROLLS + 1) + nearby.bookshelfCount() / BOOKSHELVES_PER_ROLL;
        var enchantmentRegistry = access.registryOrThrow(Registries.ENCHANTMENT);
        var possibleEnchantments = enchantmentRegistry.getTag(EnchantmentTags.IN_ENCHANTING_TABLE).orElseThrow();
        List<Holder<Enchantment>> enchantments = new ArrayList<>();
        for (Holder<Enchantment> possibleEnchantment : possibleEnchantments) {
            if (!stack.isPrimaryItemFor(possibleEnchantment)) {
                continue;
            }
            if (stack.getEnchantmentLevel(possibleEnchantment) >= possibleEnchantment.value().getMaxLevel()) {
                continue;
            }
            if (!canBeApplied(access, stack, possibleEnchantment)) {
                continue;
            }
            enchantments.add(possibleEnchantment);
        }
        if (rolls > MAXIMUM_ROLLS)
            rolls = MAXIMUM_ROLLS;

        List<EnchantmentBrick> bricks = new ArrayList<>();
        for (int i = 0; i < rolls; i++) {
            ResourceKey<Enchantment> chosenEnchant = enchantments.get(RANDOM.nextInt(enchantments.size())).unwrapKey().orElseThrow();
            bricks.add(NewEnchantmentDataReloadListener.getEnchantmentShape(chosenEnchant));
        }

        return bricks;
    }

    public static boolean canBeApplied(RegistryAccess access, ItemStack stack, Holder<Enchantment> enchantment) {
        var enchantmentRegistry = access.registryOrThrow(Registries.ENCHANTMENT);
        var existingEnchantments = stack.getAllEnchantments(enchantmentRegistry.asLookup());
        for (Holder<Enchantment> existingEnchantment : existingEnchantments.keySet()) {
            if (existingEnchantment.equals(enchantment)) {
                continue;
            }
            if (!Enchantment.areCompatible(existingEnchantment, enchantment)) {
                return false;
            }
        }
        return true;
    }

    public static NearbyInfo getNearbyInfo(LevelAccessor level, BlockPos pos) {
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

    public record NearbyInfo(int bookshelfCount) {}
}
