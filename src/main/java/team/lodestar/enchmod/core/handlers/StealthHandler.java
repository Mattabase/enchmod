package team.lodestar.enchmod.core.handlers;

import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.registry.ModAttributeTypes;

public class StealthHandler {
    public static void handleStealth(LivingEvent.LivingVisibilityEvent event) {
        LivingEntity entity = event.getEntity();
        double stealth = Math.max(entity.getAttributeValue(ModAttributeTypes.STEALTH), 0.1f);
        event.modifyVisibility(1.0 / stealth);
    }
}
