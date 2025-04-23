package team.lodestar.enchmod.core.handlers;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import team.lodestar.enchmod.common.data.component.EnchantmentBrickDataComponent;
import team.lodestar.enchmod.effects.networked.ThornsRetaliationParticleEffect;
import team.lodestar.enchmod.registry.ModDataComponents;
import team.lodestar.enchmod.registry.ModParticleEffectTypes;
import team.lodestar.enchmod.registry.key.ModEnchantmentKeys;
import team.lodestar.lodestone.helpers.WeaponParticleEffectHelper;
import team.lodestar.lodestone.systems.network.WeaponParticleEffectType;
import team.lodestar.lodestone.systems.network.particle.NetworkedParticleEffectColorData;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;

import java.util.Optional;

public class ThornsHandler {

    public static void spawnParticle(LivingDamageEvent.Post event) {
        DamageSource source = event.getSource();
        if (source.getEntity() instanceof Player player) {
            Level level = player.level();
            if (!source.is(DamageTypes.THORNS)) {
                return;
            }
            int thornsLevel = getThornsLevel(level, player.getItemBySlot(EquipmentSlot.CHEST));
            if (thornsLevel > 0) {
                var target = event.getEntity();
                var playerPosition = player.position().add(0, player.getBbHeight() / 2f, 0);
                var targetPosition = target.position().add(0, target.getBbHeight() / 2f, 0);
                var direction = targetPosition.subtract(playerPosition).normalize();
                var particle = WeaponParticleEffectHelper.createEffect(ModParticleEffectTypes.THORN,
                        (d, b) -> ThornsRetaliationParticleEffect.createData(d, b.isMirrored(), b.getSlashAngle(), thornsLevel));
                particle
                        .setVerticalDirectionDeviation(0.4f)
                        .setForwardOffset(-0.5f)
                        .spawnForwardSlashingParticle(player, direction);
            }
        }
    }

    public static int getThornsLevel(Level level, ItemStack stack) {
        EnchantmentBrickDataComponent data = stack.get(ModDataComponents.ENCHANTMENT_BRICKS);
        if (data != null) {
            return ModEnchantmentKeys.getEnchantmentLevel(level, Enchantments.THORNS, stack);
        }
        return 0;
    }
}
