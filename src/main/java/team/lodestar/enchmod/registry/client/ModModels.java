package team.lodestar.enchmod.registry.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.lodestone.systems.model.IRenderableModel;
import team.lodestar.lodestone.systems.model.geo.BedrockGeometryModel;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = EnchMod.MOD_ID, value = Dist.CLIENT)
public class ModModels {
    public static List<IRenderableModel> MODELS = new ArrayList<>();

    public static final BedrockGeometryModel BOOK = register(new BedrockGeometryModel(EnchMod.path("models/book3.geo.json")));

    public static <T extends IRenderableModel> T register(T model) {
        MODELS.add(model);
        return model;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void loadModels(FMLClientSetupEvent event) {
        MODELS.forEach(IRenderableModel::loadModel);
    }

    public static void cleanup() {
        MODELS.forEach(IRenderableModel::cleanup);
    }
}
