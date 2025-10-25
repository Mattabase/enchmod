package team.lodestar.enchmod.common.enchanting.helper;

import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.function.Predicate;

public class EnchantmentEffectCommonsHelper {

    public static boolean isChargedAttack(LivingEntity attacker) {
        return isChargedAttack(attacker, 0.9f);
    }

    public static boolean isChargedAttack(LivingEntity attacker, float threshold) {
        if (attacker instanceof Player player) {
            return !(player.getAttackStrengthScale(0.5F) <= threshold);
        }
        return true;
    }

    public static boolean triggerShieldAbility(LivingEntity shieldUser, ItemStack stack, int duration) {
        return disableShield(shieldUser, stack, duration, true);
    }

    public static boolean disableShield(LivingEntity shieldUser, ItemStack stack, int duration, boolean swing) {
        if (shieldUser instanceof Player player) {
            Item shieldItem = stack.getItem();
            boolean wasOnCooldown = player.getCooldowns().isOnCooldown(shieldItem);
            player.stopUsingItem();
            if (!player.isCreative() && !wasOnCooldown) {
                player.getCooldowns().addCooldown(shieldItem, duration);
            }
            return !wasOnCooldown;
        }
        if (swing) {
            var hand = shieldUser.getMainHandItem().equals(stack) ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            shieldUser.swing(hand, true);
        }
        return true;
    }

    @SuppressWarnings("RedundantIfStatement")
    public static Predicate<LivingEntity> attackPredicate(LivingEntity attacker) {
        return entity -> {
            if (entity.isSpectator()) {
                return false;
            }
            if (entity == attacker) {
                return false;
            }
            if (attacker.isAlliedTo(entity)) {
                return false;
            }
            if (entity instanceof TamableAnimal tamableanimal && tamableanimal.isTame() && attacker.getUUID().equals(tamableanimal.getOwnerUUID())) {
                return false;
            }
            if (entity instanceof ArmorStand armorstand && armorstand.isMarker()) {
                return false;
            }
            return true;
        };
    }
}