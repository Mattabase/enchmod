package team.lodestar.enchmod.client;

import com.mojang.datafixers.util.Either;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.ModContent;
import team.lodestar.enchmod.common.data.attachment.NotchInfo;

public class ClientEvents {

    @Mod.EventBusSubscriber(modid = EnchMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static class GameEvents {

        @SubscribeEvent
        public static void onTooltipGatherComponents(RenderTooltipEvent.GatherComponents event) {
            if (!event.getItemStack().isEnchanted())
                return;

            NotchInfo notches = event.getItemStack().getData(ModContent.NOTCH_INFO);
            event.getTooltipElements().add(1, Either.right(notches));
        }
    }

    @Mod.EventBusSubscriber(modid = EnchMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ModEvents {

        @SubscribeEvent
        public static void onRegisterTooltipComponents(RegisterClientTooltipComponentFactoriesEvent event) {
            event.register(NotchInfo.class, NotchTooltipComponent::new);
        }
    }
}
