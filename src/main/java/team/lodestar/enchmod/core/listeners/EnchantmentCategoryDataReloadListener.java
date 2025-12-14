package team.lodestar.enchmod.core.listeners;

import com.google.gson.*;
import com.mojang.serialization.*;
import net.minecraft.resources.*;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.profiling.*;
import net.neoforged.neoforge.event.*;
import team.lodestar.enchmod.*;
import team.lodestar.enchmod.common.enchanting.category.EnchantmentCategory;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentData;

import java.util.*;

public class EnchantmentCategoryDataReloadListener extends SimpleJsonResourceReloadListener {

    private static final Gson GSON = new GsonBuilder().create();

    public EnchantmentCategoryDataReloadListener() {
        super(GSON, "enchmod_data/category");
    }

    public static void register(AddReloadListenerEvent event) {
        event.addListener(new EnchantmentCategoryDataReloadListener());
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> objectIn, ResourceManager resourceManagerIn, ProfilerFiller profilerIn) {
        ModEnchantmentData.ENCHANTMENT_CATEGORIES.clear();
        for (int i = 0; i < objectIn.size(); i++) {
            var location = (ResourceLocation) objectIn.keySet().toArray()[i];
            var array = objectIn.get(location).getAsJsonArray();
            var context = RegistryOps.create(JsonOps.INSTANCE, getRegistryLookup());
            for (JsonElement jsonElement : array) {
                try {
                    var category = EnchantmentCategory.DIRECT_CODEC.parse(context, jsonElement).getOrThrow(JsonParseException::new);
                    var key = category.id();
                    ModEnchantmentData.ENCHANTMENT_CATEGORIES.put(key, category);
                } catch (JsonParseException exception) {
                    EnchMod.LOGGER.info("Could not parse Enchantment Category Definition: ", exception);
                }
            }
        }
    }
}