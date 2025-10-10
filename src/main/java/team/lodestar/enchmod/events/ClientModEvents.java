package team.lodestar.enchmod.events;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.*;
import team.lodestar.enchmod.client.renderer.BookRenderer;
import team.lodestar.enchmod.client.tooltip.ItemEnchantmentBricksTooltipComponent;
import team.lodestar.enchmod.common.data.component.*;
import team.lodestar.enchmod.registry.ModParticleTypes;
import team.lodestar.lodestone.systems.rendering.LodestoneRenderSystem;
import team.lodestar.lodestone.systems.rendering.renderpass.RenderPassHandler;

@EventBusSubscriber(value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public class ClientModEvents {

    @SubscribeEvent
    public static void registerParticleFactory(RegisterParticleProvidersEvent event) {
        ModParticleTypes.ClientOnly.registerParticleFactory(event);
    }

    @SubscribeEvent
    public static void onRegisterTooltipComponents(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(EnchantmentBrickDataComponent.class, ItemEnchantmentBricksTooltipComponent::new);
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        LodestoneRenderSystem.wrap(() -> {
            RenderPassHandler.registerRenderPass(new BookRenderer());
        });
    }
}
