package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.entity.player.SweepAttackEvent;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentKeys;
import team.lodestar.lodestone.modules.toolkit.enchanting.*;

import java.util.Optional;

public class ForwardStrikeHandler {

    public static void enableSweeping(SweepAttackEvent event) {
        if (event.isSweeping()) {
            return;
        }
        Player entity = event.getEntity();
        Level level = entity.level();
        ItemStack weaponItem = entity.getWeaponItem();
        if (hasForwardStrike(level, weaponItem)) {
            if (LodestoneEnchantmentEffectCommonsHelper.isChargedAttack(entity)) {
                event.setSweeping(true);
            }
        }
    }

    public static void spawnParticle(Player player, Entity target) {
        if (player.level() instanceof ServerLevel level) {
            ItemStack weaponItem = player.getWeaponItem();
            if (hasForwardStrike(level, weaponItem)) {
                ModParticleEffectTypes.FORWARD_STRIKE.createEffect()
                        .originatesFrom(player)
                        .forwardOffset(2.6f)
                        .upwardOffset(0.2f)
                        .spawn(level);
            }
        }
    }

    public static Optional<AABB> modifySweepingArea(Player player, Entity target, AABB aabb) {
        if (!hasForwardStrike(player.level(), player.getWeaponItem())) {
            return Optional.empty();
        }
        float offsetStrength = 1.8f;
        float areaGain = 0.6f;
        var targetPosition = target.position().add(0, target.getBbHeight() / 2f, 0);
        var playerPosition = player.position().add(0, player.getBbHeight() / 2f, 0);
        var direction = targetPosition.subtract(playerPosition).normalize();
        var lookOffset = player.getLookAngle().scale(offsetStrength);
        var targetOffset = direction.scale(offsetStrength);
        AABB forwardStrikeRadius = aabb
                .move(targetOffset)
                .move(lookOffset)
                .inflate(areaGain, areaGain/2, areaGain);
        return Optional.of(forwardStrikeRadius);
    }

    public static boolean hasForwardStrike(Level level, ItemStack stack) {
        return LodestoneEnchantmentDataHelper.getEnchantmentLevel(level, ModEnchantmentKeys.FORWARD_STRIKE, stack) > 0;
    }
}