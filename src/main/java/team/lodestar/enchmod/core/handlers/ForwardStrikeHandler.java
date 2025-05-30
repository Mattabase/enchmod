package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.*;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.SweepAttackEvent;
import team.lodestar.enchmod.common.data.component.EnchantmentBrickDataComponent;
import team.lodestar.enchmod.registry.ModDataComponents;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.enchmod.registry.ModDamageTypeKeys;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentKeys;
import team.lodestar.lodestone.helpers.DamageTypeHelper;

import java.util.Optional;

public class ForwardStrikeHandler {

    public static void enableSweeping(SweepAttackEvent event) {
        Player entity = event.getEntity();
        Level level = entity.level();
        ItemStack weaponItem = entity.getWeaponItem();
        if (getForwardStrikeLevel(level, weaponItem) > 0) {
            if (entity.getAttackStrengthScale(0) > 0.9f) {
                event.setSweeping(true);
            }
        }
    }

    public static void spawnParticle(Player player, Entity target) {
        if (player.level() instanceof ServerLevel level) {
            ItemStack weaponItem = player.getWeaponItem();
            if (getForwardStrikeLevel(level, weaponItem) > 0) {
                ModParticleEffectTypes.FORWARD_STRIKE.createEffect()
                        .originatesFrom(player)
                        .forwardOffset(2.6f)
                        .upwardOffset(-0.2f)
                        .spawn(level);
            }
        }
    }

    public static Optional<AABB> modifySweepingArea(Player player, Entity target, AABB aabb) {
        if (getForwardStrikeLevel(player.level(), player.getWeaponItem()) == 0) {
            return Optional.empty();
        }
        float scaleBonus = 0.7f + (float) player.getAttributeValue(Attributes.SWEEPING_DAMAGE_RATIO);
        var lookAngle = player.getLookAngle();
        var forwardsOffset = lookAngle.scale(scaleBonus);
        var targetPosition = target.position().add(0, target.getBbHeight() / 2f, 0);
        float offset = 0.6f + scaleBonus * 0.5f;
        var bottomLeft = targetPosition.subtract(offset, offset, offset);
        var topRight = targetPosition.add(offset, offset, offset);
        AABB forwardStrikeRadius = new AABB(bottomLeft, topRight)
                .move(forwardsOffset)
                .expandTowards(forwardsOffset.scale(0.5f));
        return Optional.of(forwardStrikeRadius);
    }

    public static int getForwardStrikeLevel(Level level, ItemStack stack) {
        return ModEnchantmentKeys.getEnchantmentLevel(level, ModEnchantmentKeys.FORWARD_STRIKE, stack);
    }
}