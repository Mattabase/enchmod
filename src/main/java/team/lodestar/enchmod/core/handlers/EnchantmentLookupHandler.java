package team.lodestar.enchmod.core.handlers;

import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEnchantItemEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import team.lodestar.enchmod.common.ModUtils;
import team.lodestar.enchmod.common.data.component.EnchantmentBrickDataComponent;
import team.lodestar.enchmod.common.enchanting.EnchantRollProvider;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;
import team.lodestar.enchmod.common.enchanting.EnchantmentTableInfo;
import team.lodestar.enchmod.registry.ModDataComponents;

public class EnchantmentLookupHandler {

    public static void enchantmentInfoRequested(GetEnchantmentLevelEvent event) {
        ItemStack stack = event.getStack();
        EnchantmentBrickDataComponent bricks = stack.getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS.get(), EnchantmentBrickDataComponent.EMPTY);
        bricks.fillIntoItemEnchantments(event.getEnchantments());
    }

    public static void redirectEnchantmentInfo(PlayerEnchantItemEvent event) {
        ItemStack stack = event.getEnchantedItem();
        EnchantmentBrickDataComponent bricks = stack.getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS.get(), EnchantmentBrickDataComponent.EMPTY);
        for (EnchantmentInstance enchantment : event.getEnchantments()) {
            for (int i = 0; i < enchantment.level; i++) {
                bricks.addBrick(EnchantmentBrick.getEnchantmentBrick(enchantment));
            }
        }
        stack.set(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
    }

    public static void processBookshelfPlacement(BlockEvent.EntityPlaceEvent event) {
        if (!event.getPlacedBlock().is(Tags.Blocks.BOOKSHELVES) || !(event.getEntity() instanceof Player))
            return;

        var enchantingTablePos = ModUtils.locateNearbyEnchantingTable(event.getLevel(), event.getPos(), EnchantRollProvider.CHECKED_RADIUS);
        if (enchantingTablePos.isEmpty())
            return;

        var nearby = EnchantmentTableInfo.getNearbyInfo(event.getLevel(), enchantingTablePos.get());
        int bookshelves = nearby.bookshelfCount();

        if (bookshelves % EnchantRollProvider.BOOKSHELVES_PER_ROLL == 0) {
            if (bookshelves <= EnchantRollProvider.MAXIMUM_EFFECTIVE_BOOKSHELVES) {
                event.getLevel().playSound(null, enchantingTablePos.get(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 3f, 0.6f);
            }
        }
    }
}