package team.lodestar.enchmod.core.listeners.value_display;

import com.google.gson.*;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import team.lodestar.enchmod.common.enchanting.value_display.DisplayedAttribute;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentData;

import java.util.Map;

public class EnchantmentAttributeDisplayDataReloadListener extends SimpleJsonResourceReloadListener {

    public static final String DIRECTORY = "enchmod_data/value_display/attribute";
    private static final Gson GSON = new GsonBuilder().create();

    public EnchantmentAttributeDisplayDataReloadListener() {
        super(GSON, DIRECTORY);
    }

    public static void register(AddReloadListenerEvent event) {
        event.addListener(new EnchantmentAttributeDisplayDataReloadListener());
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> objectIn, ResourceManager resourceManagerIn, ProfilerFiller profilerIn) {
        ModEnchantmentData.DISPLAYED_ATTRIBUTES.clear();
        var context = getRegistryLookup().createSerializationContext(JsonOps.INSTANCE);
        for (int i = 0; i < objectIn.size(); i++) {
            var location = (ResourceLocation) objectIn.keySet().toArray()[i];
            var object = objectIn.get(location).getAsJsonObject();
            var optional = DisplayedAttribute.DIRECT_CODEC.parse(context, object).result();
            if (optional.isPresent()) {
                var result = optional.get();
                ModEnchantmentData.DISPLAYED_ATTRIBUTES.put(result.attribute(), result);
            }
        }
    }
}