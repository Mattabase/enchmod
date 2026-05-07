package team.lodestar.enchmod.core.handlers;

import net.minecraft.core.component.*;
import net.minecraft.util.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.level.*;
import net.neoforged.neoforge.event.entity.living.*;
import team.lodestar.enchmod.common.entity.*;
import team.lodestar.enchmod.registry.enchant.*;
import team.lodestar.lodestone.modules.core.easing.Easing;
import team.lodestar.lodestone.modules.toolkit.enchanting.LodestoneEnchantmentDataHelper;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;

import java.awt.*;
import java.util.*;

public class InfinityHandler {

    public static final Color INFINITY_COLOR = new Color(197, 44, 221);

    public static boolean isInfinityProjectile(Entity projectile) {
        return projectile instanceof IInfinityState infinityState && infinityState.isInfinitySourced();
    }

    public static Optional<InfinityArrow> createInfinityArrow(Level level, LivingEntity shooter, ItemStack weapon, ItemStack ammo, boolean isCrit) {
        if (ammo.has(DataComponents.INTANGIBLE_PROJECTILE)) {
            if (shooter instanceof Player player && player.isCreative()) {
                return Optional.empty();
            }
            InfinityArrow arrow = new InfinityArrow(level, shooter, ammo.copyWithCount(1), weapon);
            if (isCrit) {
                arrow.setCritArrow(true);
            }
            return Optional.of(arrow);
        }
        return Optional.empty();
    }

    public static void getProjectile(LivingGetProjectileEvent event) {
        var shooter = event.getEntity();
        var arrow = event.getProjectileItemStack();
        var weapon = event.getProjectileWeaponItemStack();
        if (arrow.isEmpty()) {
            if (LodestoneEnchantmentDataHelper.getEnchantmentLevel(shooter.level(), Enchantments.INFINITY, weapon) > 0) {
                var stack = Items.ARROW.getDefaultInstance();
                stack.set(DataComponents.INTANGIBLE_PROJECTILE, Unit.INSTANCE);
                event.setProjectileItemStack(stack);
            }
        }
    }

    public static void handleInfinityDamage(LivingDamageEvent.Pre event) {
        boolean isInfinity = false;
        Entity directEntity = event.getSource().getDirectEntity();
        if (directEntity instanceof AbstractArrow arrow) {
            if (arrow.getPickupItem().has(DataComponents.INTANGIBLE_PROJECTILE)) {
                isInfinity = true;
            }
        }
        else if (directEntity instanceof IInfinityState state) {
            isInfinity = state.isInfinitySourced();
        }
        if (isInfinity) {
            event.setNewDamage(event.getNewDamage() * 0.9f);
        }
    }

    public static ColorParticleData createInfinityParticleColor(RandomSource random) {
        return createInfinityParticleColor(random, 0.6f, 1f);
    }

    public static ColorParticleData createInfinityParticleColor(RandomSource random, float min, float max) {
        float brightness = Easing.SINE_IN_OUT.asWeighedRandom(random, min, max);
        Color color = new Color(
                Mth.floor(INFINITY_COLOR.getRed() * brightness),
                Mth.floor(INFINITY_COLOR.getGreen() * brightness),
                Mth.floor(INFINITY_COLOR.getBlue() * brightness)
        );
        return ColorParticleData.create(color, color.darker()).setEasing(Easing.SINE_IN_OUT).build();
    }

    public interface IInfinityState {
        boolean isInfinitySourced();
    }
}
