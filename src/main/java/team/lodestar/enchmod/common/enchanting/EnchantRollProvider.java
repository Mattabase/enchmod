package team.lodestar.enchmod.common.enchanting;

import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import team.lodestar.enchmod.common.data.component.EnchantmentBrickDataComponent;
import team.lodestar.enchmod.common.menu.NewEnchantingTableMenu;
import team.lodestar.enchmod.registry.ModDataComponents;
import team.lodestar.enchmod.registry.ModTags;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static net.darkhax.bookshelf.common.api.util.MathsHelper.RANDOM;
import static team.lodestar.enchmod.common.enchanting.EnchantmentTableInfo.getNearbyInfo;

public class EnchantRollProvider {

    public static final int CHECKED_RADIUS = 2;
    public static final int BASE_MINIMUM_ROLLS = 1;
    public static final int BASE_MAXIMUM_ROLLS = 3;
    public static final int BOOKSHELVES_PER_ROLL = 5;
    public static final int MAXIMUM_ROLLS = 6;
    public static final int MAXIMUM_EFFECTIVE_BOOKSHELVES = (MAXIMUM_ROLLS - BASE_MAXIMUM_ROLLS) * BOOKSHELVES_PER_ROLL;
    public static final float FAVORABLE_ROLL_CHANCE = 0.5f;
    public static final int MINIMUM_FAVORED_ROLLS = 1;
    public static final int MAXIMUM_FAVORED_ROLLS = 2;

    public static List<EnchantmentBrick> rollRandomBricks(Level level, NewEnchantingTableMenu menu) {
        var stack = menu.getEnchantItemSlot().getItem();
        var position = menu.getEnchantingTablePos();
        var nearby = getNearbyInfo(level, position);
        var access = level.registryAccess();
        var availableEnchantments = getApplicableEnchantments(access, stack);
        var chosenEnchantments = new ArrayList<Holder<Enchantment>>();
        RandomSource random = level.getRandom();
        int rolls = random.nextInt(BASE_MINIMUM_ROLLS, BASE_MAXIMUM_ROLLS + 1) + nearby.bookshelfCount() / BOOKSHELVES_PER_ROLL;
        if (rolls > MAXIMUM_ROLLS) {
            rolls = MAXIMUM_ROLLS;
        }
        List<EnchantmentBrick> bricks = new ArrayList<>();
        if (random.nextFloat() < FAVORABLE_ROLL_CHANCE) {
            var component = stack.get(ModDataComponents.ENCHANTMENT_BRICKS);
            var favorableEnchantments = new ArrayList<Holder<Enchantment>>();
            if (component != null) {
                for (Holder<Enchantment> availableEnchantment : availableEnchantments) {
                    if (component.hasEnchantment(availableEnchantment)) {
                        favorableEnchantments.add(availableEnchantment);
                    }
                }
            }
            if (!favorableEnchantments.isEmpty()) {
                int favorableRolls = random.nextInt(MINIMUM_FAVORED_ROLLS, MAXIMUM_FAVORED_ROLLS + 1);
                for (int i = 0; i < favorableRolls; i++) {
                    int index = random.nextInt(favorableEnchantments.size());
                    chosenEnchantments.add(favorableEnchantments.get(index));
                    rolls--;
                }
            }
        }

        for (int i = 0; i < rolls; i++) {
            int index = random.nextInt(availableEnchantments.size());
            chosenEnchantments.add(availableEnchantments.get(index));
        }
        for (int i = chosenEnchantments.size() - 1; i > 0; i--) {
            Collections.swap(chosenEnchantments, i, (int) (random.nextDouble() * (i + 1)));
        }
        return chosenEnchantments.stream().map(EnchantmentBrick::getEnchantmentBrick).toList();
    }

    public static List<Holder<Enchantment>> getApplicableEnchantments(RegistryAccess access, ItemStack stack) {
        var registry = access.registryOrThrow(Registries.ENCHANTMENT);
        var enchantingTableEnchantments = registry.getTag(EnchantmentTags.IN_ENCHANTING_TABLE).orElseThrow();
        List<Holder<Enchantment>> enchantments = new ArrayList<>();
        for (Holder<Enchantment> possible : enchantingTableEnchantments) {
            if (!stack.isPrimaryItemFor(possible)) {
                continue;
            }
            if (stack.getEnchantmentLevel(possible) >= possible.value().getMaxLevel()) {
                continue;
            }
            if (!canBeApplied(access, stack, possible)) {
                continue;
            }
            enchantments.add(possible);
        }
        return enchantments;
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
