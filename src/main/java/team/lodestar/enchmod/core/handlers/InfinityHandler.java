package team.lodestar.enchmod.core.handlers;

import net.minecraft.core.component.*;
import net.minecraft.util.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.level.*;
import net.neoforged.neoforge.event.entity.living.*;
import team.lodestar.enchmod.common.data.attachment.*;
import team.lodestar.enchmod.common.entity.*;
import team.lodestar.enchmod.registry.*;
import team.lodestar.enchmod.registry.enchant.*;

import java.awt.*;
import java.util.*;

public class InfinityHandler {

    public static final Color INFINITY_COLOR = new Color(197, 44, 221);

    public static boolean isInfinityArrow(Projectile projectile) {
        return projectile instanceof InfinityArrow;
    }

    public static Optional<InfinityArrow> createInfinityArrow(Level level, LivingEntity shooter, ItemStack weapon, ItemStack ammo, boolean isCrit) {
        if (ammo.has(DataComponents.INTANGIBLE_PROJECTILE)) {
            //TODO: The Infinity check should be present here but only when a config option is enabled and whatnot
            // Add that config option basically
//            if (ModEnchantmentKeys.getEnchantmentLevel(level, Enchantments.INFINITY, weapon) > 0) {
                InfinityArrow arrow = new InfinityArrow(level, shooter, ammo.copyWithCount(1), weapon);
                if (isCrit) {
                    arrow.setCritArrow(true);
                }
                return Optional.of(arrow);
//            }
        }
        return Optional.empty();
    }

    public static void getProjectile(LivingGetProjectileEvent event) {
        var shooter = event.getEntity();
        var arrow = event.getProjectileItemStack();
        var weapon = event.getProjectileWeaponItemStack();
        if (arrow.isEmpty()) {
            if (ModEnchantmentKeys.getEnchantmentLevel(shooter.level(), Enchantments.INFINITY, weapon) > 0) {
                var stack = Items.ARROW.getDefaultInstance();
                stack.set(DataComponents.INTANGIBLE_PROJECTILE, Unit.INSTANCE);
                event.setProjectileItemStack(stack);
            }
        }
    }

    public static void handleInfinityDamage(LivingDamageEvent.Pre event) {
        if (event.getSource().getDirectEntity() instanceof AbstractArrow arrow) {
            if (arrow.getPickupItem().has(DataComponents.INTANGIBLE_PROJECTILE)) {
                event.setNewDamage(event.getOriginalDamage() * 0.9f);
            }
        }
    }
}
