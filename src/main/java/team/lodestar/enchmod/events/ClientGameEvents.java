package team.lodestar.enchmod.events;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.AddAttributeTooltipsEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.common.util.AttributeTooltipContext;
import team.lodestar.enchmod.client.renderer.BookRenderer;
import team.lodestar.enchmod.client.tooltip.attribute.AttributeTooltipRenderer;
import team.lodestar.enchmod.registry.ModParticleTypes;
import team.lodestar.lodestone.systems.rendering.LodestoneRenderSystem;
import team.lodestar.lodestone.systems.rendering.renderpass.RenderPassHandler;

@EventBusSubscriber(value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public class ClientGameEvents {

    @SubscribeEvent
    public static void addAttributeTooltip(AddAttributeTooltipsEvent event) {
        AttributeTooltipRenderer.addAttributeTooltip(event);
    }
}
