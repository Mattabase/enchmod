package team.lodestar.enchmod.core.listeners;

import com.google.gson.*;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.enchanting.modifier.DisplayTypes;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentData;

import java.util.*;

public class EnchantmentModifierDisplayDataReloadListener extends SimpleJsonResourceReloadListener {

    private static final Gson GSON = new GsonBuilder().create();

    public EnchantmentModifierDisplayDataReloadListener() {
        super(GSON, "enchmod_data/value_display");
    }

    public static String createModifierLangKey(Holder<Attribute> attribute) {
        return createModifierLangKey(attribute.getKey().location().toString());
    }

    public static String createModifierLangKey(DataComponentType<?> component) {
        var displayedComponent = ModEnchantmentData.DISPLAYED_VALUE_COMPONENTS.values().stream().filter(c -> c.valueComponent().equals(component)).findAny().orElseThrow();
        return createModifierLangKey(displayedComponent.componentName());
    }

    public static String createModifierLangKey(String name) {
        return "enchmod.container.enchant.modifier." + name;
    }

    public static String comparison(String key) {
        return key + ".comparison";
    }

    public static void register(AddReloadListenerEvent event) {
        event.addListener(new EnchantmentModifierDisplayDataReloadListener());
    }

    @SuppressWarnings("unchecked")
    @Override
    protected void apply(Map<ResourceLocation, JsonElement> objectIn, ResourceManager resourceManagerIn, ProfilerFiller profilerIn) {
        ModEnchantmentData.DISPLAYED_ATTRIBUTES.clear();
        ModEnchantmentData.DISPLAYED_VALUE_COMPONENTS.clear();
        ModEnchantmentData.DISPLAYED_ENTITY_EFFECTS.clear();
        for (int i = 0; i < objectIn.size(); i++) {
            var location = (ResourceLocation) objectIn.keySet().toArray()[i];
            var object = objectIn.get(location).getAsJsonObject();
            addAttributes(object);
            addValueComponents(object);
            addEntityComponents(object);
        }
    }

    public void addAttributes(JsonObject object) {
        if (object.has("displayed_attributes")) {
            var displayedAttributes = object.get("displayed_attributes").getAsJsonArray();
            for (JsonElement element : displayedAttributes) {
                if (element.isJsonObject())  {
                    try {
                        var context = getRegistryLookup().createSerializationContext(JsonOps.INSTANCE);
                        var json = element.getAsJsonObject();
                        var result = DisplayTypes.DisplayedAttribute.create(context, json);
                        ModEnchantmentData.DISPLAYED_ATTRIBUTES.put(result.attribute(), result);
                    } catch (Exception exception) {
                        EnchMod.LOGGER.info("Could not parse Component Display Data: ", exception);
                    }
                }
            }
        }
    }

    public void addValueComponents(JsonObject object) {
        if (object.has("displayed_value_components")) {
            var displayedComponents = object.get("displayed_value_components").getAsJsonArray();
            for (JsonElement element : displayedComponents) {
                if (element.isJsonObject()) {
                    try {
                        var context = getRegistryLookup().createSerializationContext(JsonOps.INSTANCE);
                        var json = element.getAsJsonObject();
                        var result = DisplayTypes.DisplayedValueComponent.create(context, json);
                        ModEnchantmentData.DISPLAYED_VALUE_COMPONENTS.put(result.valueComponent(), result);
                    } catch (Exception exception) {
                        EnchMod.LOGGER.info("Could not parse Component Display Data: ", exception);
                    }
                }
            }
        }
    }

    public void addEntityComponents(JsonObject object) {
        if (object.has("displayed_entity_effects")) {
            var displayedComponents = object.get("displayed_entity_effects").getAsJsonArray();
            for (JsonElement json : displayedComponents) {
                try {
                    var context = getRegistryLookup().createSerializationContext(JsonOps.INSTANCE);
                    var result = DisplayTypes.DisplayedEntityEffect.create(context, json.getAsJsonObject());
                    ModEnchantmentData.DISPLAYED_ENTITY_EFFECTS.put(result.entityEffect(), result);
                } catch (JsonParseException exception) {
                    EnchMod.LOGGER.info("Could not parse Entity Effect Display Data: ", exception);
                }
            }
        }
    }
}