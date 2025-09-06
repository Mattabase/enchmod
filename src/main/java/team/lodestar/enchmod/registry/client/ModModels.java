package team.lodestar.enchmod.registry.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.client.model.BookModel;

@EventBusSubscriber(modid = EnchMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ModModels implements ResourceManagerReloadListener {
    public static BookModel bookModel;

    @SubscribeEvent
    public static void onClientSetup(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(new ModModels());
    }

    @Override
    public void onResourceManagerReload(ResourceManager resourceManager) {
        EntityModelSet modelSet = Minecraft.getInstance().getEntityModels();
        bookModel = new BookModel(modelSet.bakeLayer(BookModel.LAYER_LOCATION));
        EnchMod.LOGGER.info("EnchMod has been initialized!");
    }
}
