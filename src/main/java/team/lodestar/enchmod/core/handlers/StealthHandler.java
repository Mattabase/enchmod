package team.lodestar.enchmod.core.handlers;

import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import team.lodestar.enchmod.registry.ModAttributeTypes;

public class StealthHandler {
    public static void handleStealth(LivingEvent.LivingVisibilityEvent event) {
        LivingEntity entity = event.getEntity();
        double detectionRadius = Math.max(entity.getAttributeValue(ModAttributeTypes.DETECTION_RADIUS), 0.1f);
        event.modifyVisibility(event.getVisibilityModifier() * detectionRadius);
    }
}
