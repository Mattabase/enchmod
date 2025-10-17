package team.lodestar.enchmod.core.listeners;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.enchanting.EnchantmentBoon;
import team.lodestar.enchmod.common.enchanting.conversion.EnchantmentConversion;

import java.util.ArrayList;
import java.util.Map;

public class EnchantmentConversionDataReloadListener extends SimpleJsonResourceReloadListener {

    public static final ArrayList<EnchantmentConversion> ENCHANTMENT_CONVERSIONS = new ArrayList<>();

    private static final Gson GSON = new GsonBuilder().create();

    public EnchantmentConversionDataReloadListener() {
        super(GSON, "enchmod_data/conversion");
    }

    public static void register(AddReloadListenerEvent event) {
        event.addListener(new EnchantmentConversionDataReloadListener());
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> objectIn, ResourceManager resourceManagerIn, ProfilerFiller profilerIn) {
        ENCHANTMENT_CONVERSIONS.clear();

        for (int i = 0; i < objectIn.size(); i++) {
            var location = (ResourceLocation) objectIn.keySet().toArray()[i];
            var object = objectIn.get(location).getAsJsonObject();
            try {
                var result = EnchantmentConversion.DIRECT_CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, getRegistryLookup()), object).result();
                result.ifPresent(ENCHANTMENT_CONVERSIONS::add);
            } catch (JsonParseException exception) {
                EnchMod.LOGGER.info("Could not parse Enchantment Conversion Data: ", exception);
            }
        }
    }
}