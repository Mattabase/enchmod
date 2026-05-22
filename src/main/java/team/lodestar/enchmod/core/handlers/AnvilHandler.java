package team.lodestar.enchmod.core.handlers;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import team.lodestar.enchmod.common.data.component.WaywardItemEnchantmentsDataComponent;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;
import team.lodestar.enchmod.core.handlers.enchantment.EnchantmentComponentHandler;
import team.lodestar.enchmod.registry.ModDataComponents;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.atomic.AtomicInteger;

public class AnvilHandler {

    public static int combineItems(ItemPair pair, String itemName) {
        pair.a = pair.a.copy();
        pair.b = pair.b.copy();

        AtomicInteger cost = new AtomicInteger(0);

        boolean changed = renameItem(pair, itemName, cost)
                || transferEnchantments(pair, cost)
                || transferDurability(pair, cost)
                || repairItem(pair, cost);

        return changed ? cost.get() : -1;
    }

    private static boolean renameItem(ItemPair pair, String itemName, AtomicInteger cost) {
        if (pair.a.isEmpty()) return false;

        if (itemName != null && !StringUtil.isBlank(itemName)) {
            if (!itemName.equals(pair.a.getHoverName().getString())) {
                pair.a.set(DataComponents.CUSTOM_NAME, Component.literal(itemName));
            }
            else {
                return false;
            }
        } else if (pair.a.has(DataComponents.CUSTOM_NAME)) {
            pair.a.remove(DataComponents.CUSTOM_NAME);
        }
        else {
            return false;
        }

        cost.addAndGet(1);

        return true;
    }

    private static boolean transferDurability(ItemPair pair, AtomicInteger cost) {
        if (pair.a.isEmpty() || pair.b.isEmpty()) return  false;
        if (!pair.a.isDamageableItem() || !pair.a.isDamaged()) return false;
        if (!pair.a.is(pair.b.getItem())) return false;

        int maxB = pair.b.getMaxDamage();
        int damageA = pair.a.getDamageValue();
        int damageB = pair.b.getDamageValue();

        int neededRepair = damageA;
        if (neededRepair <= 0) return false;

        int remainingDurabilityB = maxB - damageB;

        if (remainingDurabilityB > neededRepair) {
            pair.a.setDamageValue(0);
            pair.b.setDamageValue(damageB + neededRepair);
        } else {
            pair.a.setDamageValue(Math.max(0, damageA - remainingDurabilityB));

            int bonusRepair = (int) Math.ceil(maxB * 0.12);
            pair.a.setDamageValue(Math.max(0, pair.a.getDamageValue() - bonusRepair));

            pair.b = ItemStack.EMPTY;
        }

        cost.addAndGet(1);

        return true;
    }

    private static boolean repairItem(ItemPair pair, AtomicInteger cost) {
        if (pair.a.isEmpty() || pair.b.isEmpty()) return  false;
        if (!pair.a.isDamageableItem() || !pair.a.isDamaged()) return false;
        if (!pair.a.getItem().isValidRepairItem(pair.a, pair.b)) return false;
        int l2 = Math.min(pair.a.getDamageValue(), pair.a.getMaxDamage() / 4);
        if (l2 <= 0) return false;

        int j3;
        for(j3 = 0; l2 > 0 && j3 < pair.b.getCount(); ++j3) {
            int k3 = pair.a.getDamageValue() - l2;
            pair.a.setDamageValue(k3);
            l2 = Math.min(pair.a.getDamageValue(), pair.a.getMaxDamage() / 4);
        }
        if (pair.b.getCount() > j3) {
            pair.b.shrink(j3);
        } else {
            pair.b = ItemStack.EMPTY;
        }
        cost.addAndGet(j3);

        return true;
    }

    private static boolean transferEnchantments(ItemPair pair, AtomicInteger cost) {
        if (pair.a.isEmpty() || pair.b.isEmpty()) return  false;
        if (!pair.a.is(pair.b.getItem()) && !pair.b.is(Items.ENCHANTED_BOOK)) return false;
        if (!pair.b.has(ModDataComponents.ENCHANTMENT_BRICKS)) return false;

        var bricksA = pair.a.getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS, WaywardItemEnchantmentsDataComponent.EMPTY);
        var bricksB = pair.b.getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS, WaywardItemEnchantmentsDataComponent.EMPTY);

        Queue<EnchantmentBrick> bricksToFill = new LinkedList<>(bricksA.getEnchantmentBricks());
        int transfersRequired = bricksToFill.size() + 1;
        bricksToFill.addAll(bricksB.getEnchantmentBricks());
        bricksA = bricksA.removeAllBricks();
        bricksB = bricksB.removeAllBricks();
        List<EnchantmentBrick> leftoverBricks = new LinkedList<>();
        int freeSlots = bricksA.enchantments().getCapacity();
        while (!bricksToFill.isEmpty()) {
            EnchantmentComponentHandler.setEnchantmentComponentItemData(pair.a, bricksA);
            EnchantmentBrick brick = bricksToFill.remove();
            var enchantment = brick.enchantment();
            if (!pair.a.supportsEnchantment(enchantment) || (pair.a.getEnchantmentLevel(enchantment) >= enchantment.value().getMaxLevel())) {
                leftoverBricks.add(brick);
                continue;
            }
            freeSlots -= brick.shape().getWidthInSlots();
            if (freeSlots >= 0) {
                bricksA = bricksA.addBrick(brick);
                transfersRequired--;
            }
            else {
                leftoverBricks.add(brick);
                break;
            }
        }

        leftoverBricks.addAll(bricksToFill);
        bricksB = bricksB.addBricks(leftoverBricks, false);
        EnchantmentComponentHandler.setEnchantmentComponentItemData(pair.a, bricksA);
        EnchantmentComponentHandler.setEnchantmentComponentItemData(pair.b, bricksB);

        return (transfersRequired <= 0);
    }

    //TODO: Could just use Pair<ItemStack, ItemStack>
    public static class ItemPair {
        public ItemStack a;
        public ItemStack b;

        public ItemPair(ItemStack a, ItemStack b) {
            this.a = a;
            this.b = b;
        }
    }
}
