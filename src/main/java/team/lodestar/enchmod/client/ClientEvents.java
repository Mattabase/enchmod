package team.lodestar.enchmod.client;

import com.mojang.datafixers.util.Either;
import net.minecraft.network.chat.*;
import net.minecraft.world.inventory.tooltip.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.client.tooltip.EnchantmentTooltipDataCache;
import team.lodestar.enchmod.client.tooltip.ItemEnchantmentBricksTooltipComponent;
import team.lodestar.enchmod.common.data.component.*;
import team.lodestar.enchmod.registry.ModDataComponents;

import java.util.concurrent.atomic.*;

public class ClientEvents {

    @EventBusSubscriber(modid = EnchMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
    public static class GameEvents {

        @SubscribeEvent
        public static void onTooltipEvent(ItemTooltipEvent event) {
            EnchantmentTooltipDataCache.cacheRenderedTooltip(event.getToolTip());
        }

        @SubscribeEvent
        public static void onTooltipGatherComponents(RenderTooltipEvent.GatherComponents event) {
            if (event.getTooltipElements().isEmpty()) {
                return;
            }
            if (!event.getItemStack().has(ModDataComponents.ENCHANTMENT_BRICKS)) {
                return;
            }

            EnchantmentBrickDataComponent slots = event.getItemStack().get(ModDataComponents.ENCHANTMENT_BRICKS.get());
            AtomicInteger index = new AtomicInteger(1);
            for (Either<FormattedText, TooltipComponent> tooltipElement : event.getTooltipElements()) {
                tooltipElement.left().ifPresent(text -> {
                    if (text.toString().contains("itemGroup")) { //TODO: this really fuckign smells, need to figure out a better way to get the component's key
                        index.getAndIncrement();
                    }
                });
            }
            event.getTooltipElements().add(index.get(), Either.right(slots));
        }
    }
}
