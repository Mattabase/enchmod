package team.lodestar.enchmod.events;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.*;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.client.renderer.BookRenderer;
import team.lodestar.enchmod.client.renderer.layer.BombArrowLayer;
import team.lodestar.enchmod.registry.ModEntityTypes;
import team.lodestar.enchmod.registry.ModParticleTypes;
import team.lodestar.lodestone.systems.rendering.LodestoneRenderSystem;
import team.lodestar.lodestone.systems.rendering.renderpass.RenderPassHandler;

@EventBusSubscriber(modid = EnchMod.MODID, value = Dist.CLIENT)
public class ClientEvents {

    @SubscribeEvent
    public static void registerParticleFactory(RegisterParticleProvidersEvent event) {
        ModParticleTypes.ClientOnly.registerParticleFactory(event);
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        BombArrowLayer.addLayer(event);
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        LodestoneRenderSystem.wrap(() -> {
            RenderPassHandler.registerRenderPass(new BookRenderer());
        });
    }

    @SubscribeEvent
    public static void bindEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        ModEntityTypes.ClientOnly.bindEntityRenderers(event);
    }
}