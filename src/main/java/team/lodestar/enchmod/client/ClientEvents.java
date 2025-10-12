package team.lodestar.enchmod.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import team.lodestar.enchmod.EnchMod;

public class ClientEvents {

    @EventBusSubscriber(modid = EnchMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
    public static class GameEvents {


        @SubscribeEvent
        public static void onTooltipGatherComponents(RenderTooltipEvent.GatherComponents event) {
//            ItemEnchantmentBricksTooltipComponent.addToTooltip(event);

//            EnchantmentBrickDataComponent slots = event.getItemStack().get(ModDataComponents.ENCHANTMENT_BRICKS.get());
//            AtomicInteger index = new AtomicInteger(1);
//            for (Either<FormattedText, TooltipComponent> tooltipElement : event.getTooltipElements()) {
//                tooltipElement.left().ifPresent(text -> {
//                    if (text.toString().contains("itemGroup")) { //TODO: this really fuckign smells, need to figure out a better way to get the effectType's key
//                        index.getAndIncrement();
//                    }
//                });
//            }
//            event.getTooltipElements().add(index.get(), Either.right(slots));
        }
    }
}
