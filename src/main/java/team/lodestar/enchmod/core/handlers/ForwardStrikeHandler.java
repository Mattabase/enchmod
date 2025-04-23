package team.lodestar.enchmod.core.handlers;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.ArmorHurtEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.SweepAttackEvent;
import team.lodestar.enchmod.ModTags;
import team.lodestar.enchmod.common.data.component.EnchantmentBrickDataComponent;
import team.lodestar.enchmod.registry.ModDataComponents;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.enchmod.registry.key.ModDamageTypeKeys;
import team.lodestar.enchmod.registry.key.ModEnchantmentKeys;
import team.lodestar.lodestone.helpers.DamageTypeHelper;
import team.lodestar.lodestone.helpers.WeaponParticleEffectHelper;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectColorData;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;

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

    public static void spawnParticle(LivingDamageEvent.Post event) {
        DamageSource source = event.getSource();
        if (source.getEntity() instanceof Player player) {
            if (player.getAttackStrengthScale(0) <= 0.9f) {
                return;
            }
            Level level = player.level();
            ItemStack weaponItem = player.getWeaponItem();
            if (!source.is(ModDamageTypeKeys.TRIDENT)) {
                return;
            }
            if (getForwardStrikeLevel(level, weaponItem) > 0) {
                var target = event.getEntity();
                var particle = WeaponParticleEffectHelper.createEffect(ModParticleEffectTypes.FORWARD_STRIKE);
                var playerPosition = player.position().add(0, player.getBbHeight() / 2f, 0);
                var targetPosition = target.position().add(0, target.getBbHeight() / 2f, 0);
                var direction = targetPosition.subtract(playerPosition).normalize();
                particle
                        .setColor(NetworkedParticleEffectColorData.fromColor(ColorParticleData.createGrayParticleColor(player.getRandom())))
                        .setForwardOffset(1.5f)
                        .spawnForwardSlashingParticle(player, direction);
            }
        }
    }

    public static Optional<AABB> modifySweepingArea(Player player, Entity target, AABB aabb) {
        if (getForwardStrikeLevel(player.level(), player.getWeaponItem()) == 0) {
            return Optional.empty();
        }
        float scaleBonus = 0.7f + (float)player.getAttributeValue(Attributes.SWEEPING_DAMAGE_RATIO);
        var lookAngle = player.getLookAngle();
        var forwardsOffset = lookAngle.scale(scaleBonus);
        var targetPosition = target.position().add(0, target.getBbHeight()/2f, 0);
        var bottomLeft = targetPosition.subtract(1, 1, 1);
        var topRight = targetPosition.add(1, 1, 1);
        AABB forwardStrikeRadius = new AABB(bottomLeft, topRight)
                .move(forwardsOffset)
                .expandTowards(forwardsOffset.scale(0.5f));
        return Optional.of(forwardStrikeRadius);
    }

    public static DamageSource modifyDamageSource(Player player, DamageSource source) {
        if (player.getMainHandItem().is(ItemTags.TRIDENT_ENCHANTABLE)) {
            return DamageTypeHelper.create(player.level(), ModDamageTypeKeys.TRIDENT, player);
        }
        return source;
    }

    public static int getForwardStrikeLevel(Level level, ItemStack stack) {
        if (stack.is(ItemTags.TRIDENT_ENCHANTABLE)) {
            EnchantmentBrickDataComponent data = stack.get(ModDataComponents.ENCHANTMENT_BRICKS);
            if (data != null) {
                return ModEnchantmentKeys.getEnchantmentLevel(level, ModEnchantmentKeys.FORWARD_STRIKE, stack);
            }
        }
        return 0;
    }
}
