package team.lodestar.enchmod.listeners;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.enchant.EnchantmentBrick;

import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

public class NewEnchantmentDataReloadListener extends SimpleJsonResourceReloadListener {

    public static final Map<ResourceKey<Enchantment>, EnchantmentBrick> ENCHANTMENT_DATA = new HashMap<>();

    private static final Gson GSON = (new GsonBuilder()).create();

    public NewEnchantmentDataReloadListener() {
        super(GSON, "enchmod_data");
    }

    public static void register(AddReloadListenerEvent event) {
        event.addListener(new NewEnchantmentDataReloadListener());
    }

    public static EnchantmentBrick getEnchantmentShape(RegistryAccess access, int id) {
        return getEnchantmentShape(access.registryOrThrow(Registries.ENCHANTMENT), id);
    }

    /**
     * @author SammySemicolon
     * The enchantment registry will always contain a key for the enchantment variable assuming it isn't null, no need to worry about unsafe optional get call
     */
    @SuppressWarnings("OptionalGetWithoutIsPresent")
    public static EnchantmentBrick getEnchantmentShape(Registry<Enchantment> registry, int id) {
        Enchantment enchantment = registry.byId(id);
        if (enchantment == null) {
            throw new NoSuchElementException("Enchantment with numeral id: \"" + id + "\" does not exist. This is most likely a networking error");
        }
        return getEnchantmentShape(registry.getResourceKey(enchantment).get());
    }

    public static EnchantmentBrick getEnchantmentShape(ResourceKey<Enchantment> key) {
        return ENCHANTMENT_DATA.get(key);
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> objectIn, ResourceManager resourceManagerIn, ProfilerFiller profilerIn) {
        ENCHANTMENT_DATA.clear();

        for (int i = 0; i < objectIn.size(); i++) {
            ResourceLocation location = (ResourceLocation) objectIn.keySet().toArray()[i];
            JsonObject object = objectIn.get(location).getAsJsonObject();

            ResourceLocation enchantmentName = ResourceLocation.parse(object.getAsJsonPrimitive("enchantment").getAsString());
            ResourceKey<Enchantment> enchantmentKey = ResourceKey.create(Registries.ENCHANTMENT, enchantmentName);
            if (getRegistryLookup().lookupOrThrow(Registries.ENCHANTMENT).get(enchantmentKey).isEmpty()) {
                EnchMod.LOGGER.info("\"{}\" enchantment type does not exist", enchantmentName);
                continue;
            }

            String typeName = object.getAsJsonPrimitive("size").getAsString();
            EnchantmentBrick.Type shapeType = EnchantmentBrick.getType(typeName);
            if (shapeType == null) {
                EnchMod.LOGGER.info("\"{}\" is not a valid enchantment shape type", typeName);
                continue;
            }
            ResourceLocation enchantmentTexture = ResourceLocation.parse(object.getAsJsonPrimitive("texture").getAsString());

            ENCHANTMENT_DATA.put(enchantmentKey, new EnchantmentBrick(getRegistryLookup().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(enchantmentKey), shapeType, enchantmentTexture));
        }

        populateUnknownEntries(getRegistryLookup());
    }

    private void populateUnknownEntries(HolderLookup.Provider provider) {
        provider.lookupOrThrow(Registries.ENCHANTMENT).listElements()
            .forEach(enchantment -> ENCHANTMENT_DATA.computeIfAbsent(enchantment.key(), key -> createUnknownEntryFor(enchantment)));
    }

    private EnchantmentBrick createUnknownEntryFor(Holder<Enchantment> enchantment) {
        Enchantment.EnchantmentDefinition definition = enchantment.value().definition();

        if (definition.maxLevel() == 1)
            return unknownLarge(enchantment);

        if (definition.weight() >= 5)
            return unknownSmall(enchantment);
        else
            return unknownMedium(enchantment);
    }

    private static EnchantmentBrick unknownSmall(Holder<Enchantment> enchantment) {
        return new EnchantmentBrick(enchantment, EnchantmentBrick.Type.SMALL, EnchMod.in("enchant/unknown_small"));
    }

    private static EnchantmentBrick unknownMedium(Holder<Enchantment> enchantment) {
        return new EnchantmentBrick(enchantment, EnchantmentBrick.Type.MEDIUM, EnchMod.in("enchant/unknown_medium"));
    }

    private static EnchantmentBrick unknownLarge(Holder<Enchantment> enchantment) {
        return new EnchantmentBrick(enchantment, EnchantmentBrick.Type.LARGE, EnchMod.in("enchant/unknown_large"));
    }
}