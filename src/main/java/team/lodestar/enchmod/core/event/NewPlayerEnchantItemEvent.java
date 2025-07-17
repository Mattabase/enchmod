package team.lodestar.enchmod.core.event;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.neoforged.neoforge.event.entity.player.PlayerEnchantItemEvent;

import java.util.List;

public class NewPlayerEnchantItemEvent extends PlayerEnchantItemEvent {
    public NewPlayerEnchantItemEvent(Player player, ItemStack enchantedItem, List<EnchantmentInstance> enchantments) {
        super(player, enchantedItem, enchantments);
    }
}
