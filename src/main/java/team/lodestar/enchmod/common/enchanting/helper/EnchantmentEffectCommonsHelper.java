package team.lodestar.enchmod.common.enchanting.helper;

import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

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

    public static boolean triggerShieldAbility(LivingEntity shieldUser, int duration) {
        return disableShield(shieldUser, duration, true);
    }

    public static boolean disableShield(LivingEntity shieldUser, int duration, boolean swing) {
        InteractionHand shieldHand = shieldUser.getUsedItemHand();
        if (shieldUser instanceof Player player) {
            Item shieldItem = player.getItemInHand(shieldHand).getItem();
            boolean wasOnCooldown = player.getCooldowns().isOnCooldown(shieldItem);
            player.stopUsingItem();
            if (!player.isCreative()) {
                player.getCooldowns().addCooldown(shieldItem, duration);
            }
            return wasOnCooldown;
        }
        if (swing) {
            shieldUser.swing(shieldHand, true);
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