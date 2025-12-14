package team.lodestar.enchmod.core.handlers;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentComponents;

import java.util.Collection;
import java.util.Collections;

import static team.lodestar.lodestone.systems.enchanting.LodestoneEnchantmentEffectActivator.createEffectActivator;

public class FishingLootHandler {

    public static ObjectArrayList<ItemStack> adjustFishingLoot(ObjectArrayList<ItemStack> loot, FishingHook hook, ItemStack rod, LootParams params, LootTable lootTable) {
        if (!(hook.level() instanceof ServerLevel level)) {
            return loot;
        }
        var player = hook.getPlayerOwner();
        if (player == null) {
            return loot;
        }
        ObjectArrayList<ItemStack> adjusted = loot.clone();
        adjusted.addAll(triggerTwinCatch(level, player, rod, params, lootTable));
        return adjusted;
    }

    public static Collection<ItemStack> triggerTwinCatch(ServerLevel level, Player player, ItemStack rod, LootParams params, LootTable lootTable) {
        float twinCatchValue = createEffectActivator(ModEnchantmentComponents.TWIN_CATCH_CHANCE.get(), level)
                .setItemContext(rod)
                .countValue(rod, player);
        if (twinCatchValue > 0) {
            return lootTable.getRandomItems(params);
        }
        return Collections.emptyList();
    }
}