package team.lodestar.enchmod.events;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.registries.BaseMappedRegistry;
import net.neoforged.neoforge.registries.ModifyRegistriesEvent;
import team.lodestar.enchmod.client.renderer.BookRenderer;
import team.lodestar.enchmod.registry.ModParticleTypes;
import team.lodestar.enchmod.registry.ModRegistryChanges;
import team.lodestar.lodestone.systems.rendering.LodestoneRenderSystem;
import team.lodestar.lodestone.systems.rendering.renderpass.RenderPassHandler;

@EventBusSubscriber()
public class ModEvents {

    @SubscribeEvent
    public static void modifyRegistries(ModifyRegistriesEvent event) {
        ModRegistryChanges.modifyRegistries(event);
    }
}
