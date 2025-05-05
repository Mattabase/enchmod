package team.lodestar.enchmod.core.listeners;

import com.google.gson.*;
import com.mojang.serialization.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.resources.*;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.profiling.*;
import net.minecraft.world.item.enchantment.*;
import net.neoforged.neoforge.event.*;
import team.lodestar.enchmod.*;
import team.lodestar.enchmod.common.enchanting.*;

import java.util.*;

public class EnchantmentCategoryDataReloadListener extends SimpleJsonResourceReloadListener {

    public static final Map<ResourceLocation, EnchantmentCategory> CATEGORY_DATA = new HashMap<>();
    public static final List<ResourceLocation> CATEGORY_ORDER = new ArrayList<>();

    private static final Gson GSON = new GsonBuilder().create();

    public EnchantmentCategoryDataReloadListener() {
        super(GSON, "enchmod_data/category");
    }

    public static void register(AddReloadListenerEvent event) {
        event.addListener(new EnchantmentCategoryDataReloadListener());
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> objectIn, ResourceManager resourceManagerIn, ProfilerFiller profilerIn) {
        CATEGORY_DATA.clear();
        CATEGORY_ORDER.clear();
        for (int i = 0; i < objectIn.size(); i++) {
            var location = (ResourceLocation) objectIn.keySet().toArray()[i];

            var object = objectIn.get(location).getAsJsonObject();
            if (location.getPath().startsWith("category_order")) {
                var array = object.get("order").getAsJsonArray();
                boolean replace = object.has("replace") && object.get("replace").getAsBoolean();
                if (replace) {
                    CATEGORY_ORDER.clear();
                }
                for (JsonElement jsonElement : array) {
                    var category = jsonElement.getAsString();
                    CATEGORY_ORDER.add(ResourceLocation.parse(category));
                }
                continue;
            }

            try {
                var category = EnchantmentCategory.DIRECT_CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, getRegistryLookup()), object).getOrThrow(JsonParseException::new);
                var key = category.id();
                CATEGORY_DATA.put(key, category);
            }
            catch (JsonParseException exception) {
                EnchMod.LOGGER.info("Could not parse Enchantment Category Definition: ", exception);
            }
        }
    }
}