package team.lodestar.enchmod.core.listeners;

import com.google.gson.*;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.enchanting.modifier.EnchantmentEffectComponentValueInterpreter;

import java.util.*;

public class EnchantmentModifierDisplayDataReloadListener extends SimpleJsonResourceReloadListener {

    public static final ArrayList<Holder<Attribute>> DISPLAYED_ATTRIBUTES = new ArrayList<>();

    public static final ArrayList<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>> DISPLAYED_VALUE_COMPONENTS = new ArrayList<>();
    public static final HashMap<DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>, String> VALUE_COMPONENT_NAMES = new HashMap<>();

    public static final ArrayList<MapCodec<? extends EnchantmentEntityEffect>> DISPLAYED_ENTITY_EFFECTS = new ArrayList<>();
    public static final HashMap<MapCodec<? extends EnchantmentEntityEffect>, EnchantmentEffectComponentValueInterpreter> ENTITY_EFFECT_INTERPRETERS = new HashMap<>();

    private static final Gson GSON = new GsonBuilder().create();

    public EnchantmentModifierDisplayDataReloadListener() {
        super(GSON, "enchmod_data/displayed_values");
    }

    public static String createModifierLangKey(Holder<Attribute> attribute) {
        return createModifierLangKey(attribute.getKey().location().toString());
    }

    public static String createModifierLangKey(DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>> component) {
        return createModifierLangKey(EnchantmentModifierDisplayDataReloadListener.VALUE_COMPONENT_NAMES.get(component));
    }

    public static String createModifierLangKey(String name) {
        return "enchmod.container.enchant.modifier." + name;
    }

    public static void register(AddReloadListenerEvent event) {
        event.addListener(new EnchantmentModifierDisplayDataReloadListener());
    }

    @SuppressWarnings("unchecked")
    @Override
    protected void apply(Map<ResourceLocation, JsonElement> objectIn, ResourceManager resourceManagerIn, ProfilerFiller profilerIn) {
        DISPLAYED_ATTRIBUTES.clear();
        DISPLAYED_VALUE_COMPONENTS.clear();
        VALUE_COMPONENT_NAMES.clear();
        DISPLAYED_ENTITY_EFFECTS.clear();
        ENTITY_EFFECT_INTERPRETERS.clear();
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
            for (JsonElement json : displayedAttributes) {
                try {
                    RegistryOps<JsonElement> context = getRegistryLookup().createSerializationContext(JsonOps.INSTANCE);
                    var result = Attribute.CODEC.parse(context, json).result();
                    result.ifPresent(DISPLAYED_ATTRIBUTES::add);
                } catch (JsonParseException exception) {
                    EnchMod.LOGGER.info("Could not parse Component Display Data: ", exception);
                }
            }
        }
    }

    public void addValueComponents(JsonObject object) {
        if (object.has("displayed_value_components")) {
            var displayedComponents = object.get("displayed_value_components").getAsJsonArray();
            for (JsonElement json : displayedComponents) {
                try {
                    RegistryOps<JsonElement> context = getRegistryLookup().createSerializationContext(JsonOps.INSTANCE);
                    var result = EnchantmentEffectComponents.COMPONENT_CODEC.parse(context, json).result();
                    result.ifPresent(c -> {
                        var component = (DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>>) c;
                        DISPLAYED_VALUE_COMPONENTS.add(component);
                        VALUE_COMPONENT_NAMES.put(component, json.getAsString());
                    });
                } catch (JsonParseException exception) {
                    EnchMod.LOGGER.info("Could not parse Component Display Data: ", exception);
                }
            }
        }
    }

    public void addEntityComponents(JsonObject object) {
        if (object.has("displayed_entity_components")) {
            var displayedComponents = object.get("displayed_entity_components").getAsJsonArray();
            for (JsonElement json : displayedComponents) {
                try {
                    RegistryOps<JsonElement> context = getRegistryLookup().createSerializationContext(JsonOps.INSTANCE);
                    var result = EnchantmentEffectComponentValueInterpreter.CODEC.parse(context, json).result();
                    result.ifPresent(interpreter -> {
                        MapCodec<? extends EnchantmentEntityEffect> effectType = interpreter.effectType();
                        DISPLAYED_ENTITY_EFFECTS.add(effectType);
                        ENTITY_EFFECT_INTERPRETERS.put(effectType, interpreter);
                    });
                } catch (JsonParseException exception) {
                    EnchMod.LOGGER.info("Could not parse Entity Component Display Data: ", exception);
                }
            }
        }
    }
}