package team.lodestar.enchmod.core.handlers;

import net.minecraft.server.level.*;
import net.minecraft.util.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.effects.*;
import net.neoforged.neoforge.common.*;
import net.neoforged.neoforge.event.entity.living.*;
import team.lodestar.enchmod.common.data.attachment.*;
import team.lodestar.enchmod.registry.*;
import team.lodestar.enchmod.registry.enchant.*;
import team.lodestar.lodestone.systems.enchanting.*;
import team.lodestar.wayward_attributes.registry.*;

import static team.lodestar.lodestone.systems.enchanting.LodestoneEnchantmentEffectActivator.createEffectActivator;

public class OverdrawHandler {

    public static void tickOverdraw(LivingEntityUseItemEvent.Tick event) {
        var entity = event.getEntity();
        if (entity.level() instanceof ServerLevel level) {
            var stack = event.getItem();
            if (stack.is(Tags.Items.TOOLS_BOW)) {
                int timeLeft = event.getDuration();
                int time = stack.getUseDuration(entity) - timeLeft;
                if (entity instanceof Player player) {
                    time = net.neoforged.neoforge.event.EventHooks.onArrowLoose(stack, level, player, time, !stack.isEmpty());
                }
                float power = BowItem.getPowerForTime(time);
                if (power >= 1.0f) {
                    float drawSpeed = (float) entity.getAttributeValue(WaywardAttributeTypes.DRAW_SPEED);
                    var data = entity.getData(ModAttachmentTypes.OVERDRAW_DATA);
                    data.increment(drawSpeed);

                    var activator = createEffectActivator(ModEnchantmentComponents.BOW_AUTOFIRE_DELAY.get(), level)
                            .setItemContext(stack);
                    if (activator.hasEffect(stack, entity)) {
                        float delay = activator.countValue(stack, entity);
                        int delayTicks = Mth.floor(delay * 20);
                        if (data.getOverdraw() >= delayTicks) {
                            entity.releaseUsingItem();
                            entity.setData(ModAttachmentTypes.OVERDRAW_DATA, new OverdrawData());
                        }
                    }
                }
            }
        }
    }

    //TODO: Move this to Wayward Attributes or lodestone
    public static float modifyInaccuracy(float original, ServerLevel level, LivingEntity shooter, ItemStack stack) {
        return createEffectActivator(ModEnchantmentComponents.BOW_INACCURACY.get(), level)
                .setItemContext(stack)
                .modifyValue(stack, shooter, original);
    }
}