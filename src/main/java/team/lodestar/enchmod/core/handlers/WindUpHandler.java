package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.data.component.WindUpStatusDataComponent;
import team.lodestar.enchmod.registry.ModDataComponents;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentComponents;

import static team.lodestar.enchmod.core.handlers.EnchantmentComponentHandler.createEffectActivator;

public class WindUpHandler {
    public static void itemStackTick(ItemStack stack, ServerLevel level, Entity entity) {
        float boostDuration = createEffectActivator(ModEnchantmentComponents.WIND_UP_BOOST_DURATION.get(), level)
                .setItemContext(stack)
                .countValue(stack, entity);
        if (boostDuration > 0) {
            int boostDurationTicks = (int) (boostDuration * 20);
            var data = stack.getOrDefault(ModDataComponents.WIND_UP_STATUS.get(), new WindUpStatusDataComponent(0, 0));
            int timeSinceUsage = (int) (level.getGameTime() - data.timeOfUsage());
            int timeSinceActivation = (int) (level.getGameTime() - data.timeOfActivation());

            if (timeSinceUsage == 6 * 20) {
                EnchMod.LOGGER.info("Wind Up Ready for item {}", stack.getHoverName().getString());
            } else if (timeSinceActivation == boostDurationTicks) {
                EnchMod.LOGGER.info("Wind Up Boost Ended for item {}", stack.getHoverName().getString());
            }
        }
    }
}
