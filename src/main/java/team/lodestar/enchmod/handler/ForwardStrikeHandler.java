package team.lodestar.enchmod.handler;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.SweepAttackEvent;
import team.lodestar.enchmod.common.data.component.EnchantmentBrickDataComponent;
import team.lodestar.enchmod.registry.ModDataComponents;
import team.lodestar.enchmod.registry.key.ModEnchantmentKeys;

import java.util.Optional;

public class ForwardStrikeHandler {

    public static void enableSweeping(SweepAttackEvent event) {
        Player entity = event.getEntity();
        Level level = entity.level();
        ItemStack weaponItem = entity.getWeaponItem();
        if (getForwardStrikeLevel(level, weaponItem) > 0) {
            event.setSweeping(true);
        }
    }

    public static Optional<AABB> modifySweepingArea(Player player, Entity target, AABB aabb) {
        if (getForwardStrikeLevel(player.level(), player.getWeaponItem()) == 0) {
            return Optional.empty();
        }
        float scaleBonus = 1 + (float)player.getAttributeValue(Attributes.SWEEPING_DAMAGE_RATIO);
        var lookAngle = player.getLookAngle();
        var forwardsOffset = lookAngle.scale(scaleBonus);
        var targetPosition = target.position().add(0, target.getBbHeight()/2f, 0);
        var bottomLeft = targetPosition.subtract(1, 1, 1);
        var topRight = targetPosition.add(1, 1, 1);
        AABB forwardStrikeRadius = new AABB(bottomLeft, topRight)
                .move(forwardsOffset)
                .expandTowards(forwardsOffset);
        return Optional.of(forwardStrikeRadius);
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
