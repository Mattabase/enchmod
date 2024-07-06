package team.lodestar.enchmod.client;

import com.mojang.datafixers.util.Either;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.ModContent;
import team.lodestar.enchmod.common.item.component.NotchInfo;

public class ClientEvents {

    @EventBusSubscriber(modid = EnchMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
    public static class GameEvents {

        @SubscribeEvent
        public static void onTooltipGatherComponents(RenderTooltipEvent.GatherComponents event) {
            if (!event.getItemStack().isEnchanted())
                return;

            NotchInfo notches = event.getItemStack().get(ModContent.NOTCHES_COMPONENT.get());
            event.getTooltipElements().add(1, Either.right(notches));
        }
    }

    @EventBusSubscriber(modid = EnchMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ModEvents {

        @SubscribeEvent
        public static void onRegisterTooltipComponents(RegisterClientTooltipComponentFactoriesEvent event) {
            event.register(NotchInfo.class, NotchTooltipComponent::new);
        }
    }
}
