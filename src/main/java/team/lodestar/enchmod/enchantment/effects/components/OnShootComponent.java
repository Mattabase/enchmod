package team.lodestar.enchmod.enchantment.effects.components;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.neoforge.event.entity.player.ArrowLooseEvent;
import team.lodestar.enchmod.core.handlers.RecoilHandler;
import team.lodestar.enchmod.registry.ModEnchantmentEffects;

import java.util.function.Consumer;

public class OnShootComponent {

    public static void handleOnShoot(ArrowLooseEvent event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            onShootItem(serverLevel, event.getBow(), event.getEntity(), (item) -> {});
        }
    }

    public static void onShootItem(ServerLevel level, ItemStack firedFromWeapon, LivingEntity entity, Consumer<Item> onBreak) {
        EnchantedItemInUse enchantediteminuse = new EnchantedItemInUse(firedFromWeapon, null, entity, onBreak);
        EnchantmentHelper.runIterationOnItem(firedFromWeapon, (enchantment, enchantmentLevel) -> onShootForEnchantment(enchantment.value(), level, enchantmentLevel, enchantediteminuse, entity));
    }

    private static void onShootForEnchantment(Enchantment enchantment, ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity) {
        Enchantment.applyEffects(enchantment.getEffects(ModEnchantmentEffects.ON_SHOOT.get()), Enchantment.entityContext(level, enchantmentLevel, entity, entity.position()), (p_346231_) -> p_346231_.apply(level, enchantmentLevel, item, entity, entity.position()));
    }
}
