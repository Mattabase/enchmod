package team.lodestar.enchmod.events;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import team.lodestar.enchmod.client.*;
import team.lodestar.enchmod.common.data.component.*;
import team.lodestar.enchmod.registry.client.ModParticleTypes;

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
}
