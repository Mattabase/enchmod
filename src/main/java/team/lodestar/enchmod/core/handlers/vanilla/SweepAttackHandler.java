package team.lodestar.enchmod.core.handlers.vanilla;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import team.lodestar.enchmod.core.handlers.ForwardStrikeHandler;
import team.lodestar.enchmod.registry.ModAttributeTypes;

import java.util.Optional;

public class SweepAttackHandler {

    public static AABB modifySweepingArea(Player player, AABB aabb) {
        float radius = (float) player.getAttributeValue(ModAttributeTypes.SWEEPING_DAMAGE_RADIUS);
        float vertical = 0.25f * radius;
        var center = aabb.getCenter();
        var min = aabb.getMinPosition();
        var max = aabb.getMaxPosition();
        var minOffset = min.subtract(center);
        var maxOffset = max.subtract(center);
        var newMin = center.add(minOffset.multiply(radius, vertical, radius));
        var newMax = center.add(maxOffset.multiply(radius, vertical, radius));
        return new AABB(newMin, newMax);
    }
}