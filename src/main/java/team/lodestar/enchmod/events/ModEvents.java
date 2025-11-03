package team.lodestar.enchmod.events;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.client.model.BookModel;

@EventBusSubscriber(modid = EnchMod.MOD_ID)
public class ModEvents {
    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(BookModel.LAYER_LOCATION, BookModel::createBodyLayer);
    }
}