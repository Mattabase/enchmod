package team.lodestar.enchmod.core.listeners.value_display;

import com.google.gson.*;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import team.lodestar.enchmod.common.enchanting.value_display.DisplayedValueComponent;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentData;

import java.util.Map;

public class EnchantmentValueComponentDisplayDataReloadListener extends SimpleJsonResourceReloadListener {

    public static final String DIRECTORY = "enchmod_data/value_display/value_component";
    private static final Gson GSON = new GsonBuilder().create();

    public EnchantmentValueComponentDisplayDataReloadListener() {
        super(GSON, DIRECTORY);
    }

    public static void register(AddReloadListenerEvent event) {
        event.addListener(new EnchantmentValueComponentDisplayDataReloadListener());
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> objectIn, ResourceManager resourceManagerIn, ProfilerFiller profilerIn) {
        ModEnchantmentData.DISPLAYED_VALUE_COMPONENTS.clear();
        var context = getRegistryLookup().createSerializationContext(JsonOps.INSTANCE);
        for (int i = 0; i < objectIn.size(); i++) {
            var location = (ResourceLocation) objectIn.keySet().toArray()[i];
            var object = objectIn.get(location).getAsJsonObject();
            var optional = DisplayedValueComponent.DIRECT_CODEC.parse(context, object).result();
            if (optional.isPresent()) {
                var result = optional.get();
                ModEnchantmentData.DISPLAYED_VALUE_COMPONENTS.put(result.valueComponent(), result);
            }
        }
    }
}