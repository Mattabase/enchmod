package team.lodestar.enchmod.core.listeners;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.enchanting.EnchantmentBoon;

import java.util.ArrayList;
import java.util.Map;

public class EnchantmentBoonDataReloadListener extends SimpleJsonResourceReloadListener {

    public static final ArrayList<EnchantmentBoon> ENCHANTMENT_BOONS = new ArrayList<>();

    private static final Gson GSON = new GsonBuilder().create();

    public EnchantmentBoonDataReloadListener() {
        super(GSON, "enchmod_data/boon");
    }

    public static void register(AddReloadListenerEvent event) {
        event.addListener(new EnchantmentBoonDataReloadListener());
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> objectIn, ResourceManager resourceManagerIn, ProfilerFiller profilerIn) {
        ENCHANTMENT_BOONS.clear();

        for (int i = 0; i < objectIn.size(); i++) {
            var location = (ResourceLocation) objectIn.keySet().toArray()[i];
            var object = objectIn.get(location).getAsJsonObject();

            try {
                var result = EnchantmentBoon.DIRECT_CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, getRegistryLookup()), object).result();
                result.ifPresent(ENCHANTMENT_BOONS::add);
            } catch (JsonParseException exception) {
                EnchMod.LOGGER.info("Could not parse Bonus Enchantment Source Data: ", exception);
            }
        }
    }
}