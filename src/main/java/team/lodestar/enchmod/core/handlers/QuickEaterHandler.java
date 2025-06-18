package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.event.entity.living.*;
import team.lodestar.enchmod.registry.*;
import team.lodestar.enchmod.registry.enchant.*;
import team.lodestar.lodestone.helpers.*;

import static team.lodestar.enchmod.core.handlers.EnchantmentComponentHandler.createEffectActivator;

public class QuickEaterHandler {

    public static void modifyEating(LivingEntityUseItemEvent.Start event) {
        final LivingEntity entity = event.getEntity();
        double eatingSpeedMultiplier = Math.max(entity.getAttributeValue(ModAttributeTypes.EATING_SPEED), 0.1f);
        event.setDuration((int) (event.getDuration() / eatingSpeedMultiplier));
    }
}
