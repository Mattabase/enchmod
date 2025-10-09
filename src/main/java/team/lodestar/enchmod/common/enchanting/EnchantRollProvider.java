package team.lodestar.enchmod.common.enchanting;

import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import team.lodestar.enchmod.registry.ModTags;

import java.util.ArrayList;
import java.util.List;

import static team.lodestar.enchmod.common.enchanting.EnchantmentTableInfo.getNearbyInfo;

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
            bricks.add(EnchantmentBrick.getEnchantmentBrick(chosenEnchant));
        }

        return bricks;
    }

    public static boolean canBeApplied(RegistryAccess access, ItemStack stack, Holder<Enchantment> enchantment) {
        if (stack.isEmpty()) {
            return false;
        }
        if (!stack.is(ModTags.ItemTags.ENCHANTMENT_HOLDER) && !stack.supportsEnchantment(enchantment)) {
            return false;
        }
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
}
