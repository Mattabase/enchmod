package team.lodestar.enchmod.registry.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.lodestone.systems.asset.ReloadListener;
import team.lodestar.lodestone.systems.model.IRenderableModel;
import team.lodestar.lodestone.systems.model.geo.BedrockGeometryModel;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = EnchMod.MODID, value = Dist.CLIENT)
public class ModModels {
    public static List<IRenderableModel> MODELS = new ArrayList<>();
    private static final ReloadListener reloadListener = new ReloadListener(ModModels::loadModels);

    public static final BedrockGeometryModel BOOK = register(new BedrockGeometryModel(EnchMod.path("models/book3.geo.json")));

    public static <T extends IRenderableModel> T register(T model) {
        MODELS.add(model);
        return model;
    }

    private static void loadModels() {
        MODELS.forEach(IRenderableModel::loadModel);
    }

    @SubscribeEvent
    public static void registerReloadListener(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(reloadListener);
    }
}
