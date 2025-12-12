package team.lodestar.enchmod.core.listeners;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentData;

import java.util.Map;

public class EnchantmentBrickDataReloadListener extends SimpleJsonResourceReloadListener {

    private static final Gson GSON = new GsonBuilder().create();

    public EnchantmentBrickDataReloadListener() {
        super(GSON, "enchmod_data/enchant");
    }

    public static void register(AddReloadListenerEvent event) {
        event.addListener(new EnchantmentBrickDataReloadListener());
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> objectIn, ResourceManager resourceManagerIn, ProfilerFiller profilerIn) {
        ModEnchantmentData.ENCHANTMENT_BRICKS.clear();

        for (int i = 0; i < objectIn.size(); i++) {
            var location = (ResourceLocation) objectIn.keySet().toArray()[i];
            var object = objectIn.get(location).getAsJsonObject();

            try {
                var result = EnchantmentBrick.DIRECT_CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, getRegistryLookup()), object).result();
                result.ifPresent(brick -> {
                    var key = brick.enchantment().getKey();
                    ModEnchantmentData.ENCHANTMENT_BRICKS.put(key, brick);
                });
            } catch (JsonParseException exception) {
                EnchMod.LOGGER.info("Could not parse Enchantment Brick Data: ", exception);
            }
        }
        populateUnknownEntries(getRegistryLookup());
    }

    public static EnchantmentBrick getEnchantmentBrickSafe(Registry<Enchantment> registry, ResourceKey<Enchantment> key) {
        if (!ModEnchantmentData.ENCHANTMENT_BRICKS.containsKey(key)) {
            createUnknownEntry(registry, key);
        }
        return ModEnchantmentData.ENCHANTMENT_BRICKS.get(key);
    }

    public static EnchantmentBrick getEnchantmentBrickSafe(Holder<Enchantment> holder) {
        var key = holder.getKey();
        if (!ModEnchantmentData.ENCHANTMENT_BRICKS.containsKey(key)) {
            createUnknownEntry(holder);
        }
        return ModEnchantmentData.ENCHANTMENT_BRICKS.get(key);
    }

    private static void createUnknownEntry(Holder<Enchantment> holder) {
        ModEnchantmentData.ENCHANTMENT_BRICKS.computeIfAbsent(holder.getKey(), key -> createUnknownEntryFor(holder));
    }

    private static void createUnknownEntry(Registry<Enchantment> registry, ResourceKey<Enchantment> key) {
        ModEnchantmentData.ENCHANTMENT_BRICKS.computeIfAbsent(key, k -> createUnknownEntryFor(registry.getHolder(k).orElseThrow()));
    }

    private static void populateUnknownEntries(HolderLookup.Provider provider) {
        provider.lookupOrThrow(Registries.ENCHANTMENT).listElements()
                .forEach(EnchantmentBrickDataReloadListener::createUnknownEntry);
    }

    private static EnchantmentBrick createUnknownEntryFor(Holder<Enchantment> enchantment) {
        Enchantment.EnchantmentDefinition definition = enchantment.value().definition();

        if (definition.maxLevel() == 1)
            return unknownLarge(enchantment);

        if (definition.maxLevel() >= 4)
            return unknownSmall(enchantment);
        else
            return unknownMedium(enchantment);
    }

    private static EnchantmentBrick unknownSmall(Holder<Enchantment> enchantment) {
        return new EnchantmentBrick(enchantment, EnchantmentBrick.BrickShape.SMALL, EnchMod.path("enchant/unknown_small"));
    }

    private static EnchantmentBrick unknownMedium(Holder<Enchantment> enchantment) {
        return new EnchantmentBrick(enchantment, EnchantmentBrick.BrickShape.MEDIUM, EnchMod.path("enchant/unknown_medium"));
    }

    private static EnchantmentBrick unknownLarge(Holder<Enchantment> enchantment) {
        return new EnchantmentBrick(enchantment, EnchantmentBrick.BrickShape.LARGE, EnchMod.path("enchant/unknown_large"));
    }
}