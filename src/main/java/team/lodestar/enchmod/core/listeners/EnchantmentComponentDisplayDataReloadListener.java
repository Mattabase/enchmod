package team.lodestar.enchmod.core.listeners;

import com.google.gson.*;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import team.lodestar.enchmod.EnchMod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EnchantmentComponentDisplayDataReloadListener extends SimpleJsonResourceReloadListener {

    public static final ArrayList<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> DISPLAYED_COMPONENTS = new ArrayList<>();
    public static final HashMap<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>, String> COMPONENT_NAMES = new HashMap<>();

    private static final Gson GSON = new GsonBuilder().create();

    public EnchantmentComponentDisplayDataReloadListener() {
        super(GSON, "enchmod_data/displayed_components");
    }

    public static String createModifierLangKey(DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>> component) {
        return createModifierLangKey(EnchantmentComponentDisplayDataReloadListener.COMPONENT_NAMES.get(component));
    }

    public static String createModifierLangKey(String name) {
        return "enchmod.container.enchant.modifier." + name;
    }

    public static void register(AddReloadListenerEvent event) {
        event.addListener(new EnchantmentComponentDisplayDataReloadListener());
    }

    @SuppressWarnings("unchecked")
    @Override
    protected void apply(Map<ResourceLocation, JsonElement> objectIn, ResourceManager resourceManagerIn, ProfilerFiller profilerIn) {
        DISPLAYED_COMPONENTS.clear();
        COMPONENT_NAMES.clear();
        for (int i = 0; i < objectIn.size(); i++) {
            var location = (ResourceLocation) objectIn.keySet().toArray()[i];
            var object = objectIn.get(location).getAsJsonObject();
            var componentNames = object.get("displayed_components").getAsJsonArray();
            for (JsonElement name : componentNames) {
                try {
                    var result = EnchantmentEffectComponents.COMPONENT_CODEC.parse(getRegistryLookup().createSerializationContext(JsonOps.INSTANCE), name).result();
                    result.ifPresent(c -> {
                        var component = (DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>) c;
                        DISPLAYED_COMPONENTS.add(component);
                        COMPONENT_NAMES.put(component, name.getAsString());
                    });
                } catch (JsonParseException exception) {
                    EnchMod.LOGGER.info("Could not parse Component Display Data: ", exception);
                }
            }
        }
    }
}