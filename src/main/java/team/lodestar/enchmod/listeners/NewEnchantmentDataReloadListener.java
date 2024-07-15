package team.lodestar.enchmod.listeners;

import com.google.gson.*;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.EnchantmentShape;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

public class NewEnchantmentDataReloadListener extends SimpleJsonResourceReloadListener {

    public static final Map<ResourceKey<Enchantment>, EnchantmentShape> ENCHANTMENT_DATA = new HashMap<>();

    private static final Gson GSON = (new GsonBuilder()).create();

    public NewEnchantmentDataReloadListener() {
        super(GSON, "enchmod_data");
    }

    public static void register(AddReloadListenerEvent event) {
        event.addListener(new NewEnchantmentDataReloadListener());
    }

    public static EnchantmentShape getValidEnchantmentShape(RegistryAccess access, ResourceKey<Enchantment> key) {
        return getValidEnchantmentShape(access.registryOrThrow(Registries.ENCHANTMENT), key);
    }

    public static EnchantmentShape getValidEnchantmentShape(RegistryAccess access, int id) {
        return getValidEnchantmentShape(access.registryOrThrow(Registries.ENCHANTMENT), id);
    }

    /**
     * @author SammySemicolon
     * The enchantment registry will always contain a key for the enchantment variable assuming it isn't null, no need to worry about unsafe optional get call
     */
    @SuppressWarnings("OptionalGetWithoutIsPresent")
    public static EnchantmentShape getValidEnchantmentShape(Registry<Enchantment> registry, int id) {
        Enchantment enchantment = registry.byId(id);
        if (enchantment == null) {
            throw new NoSuchElementException("Enchantment with numeral id: \"" + id + "\" does not exist. This is most likely a networking error");
        }
        return getValidEnchantmentShape(registry, registry.getResourceKey(enchantment).get());
    }

    /**
     * @author SammySemicolon
     * We can't check if the passed enchantment registry names are valid during data collection, so we call this instead.
     */
    public static EnchantmentShape getValidEnchantmentShape(Registry<Enchantment> registry, ResourceKey<Enchantment> key) {
        if (!registry.containsKey(key)) {
            ENCHANTMENT_DATA.remove(key);
            throw new NoSuchElementException("Enchantment with id: \"" + key.location() + "\" does not exist");
        }
        return ENCHANTMENT_DATA.get(key);
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> objectIn, ResourceManager resourceManagerIn, ProfilerFiller profilerIn) {
        ENCHANTMENT_DATA.clear();
        for (int i = 0; i < objectIn.size(); i++) {
            ResourceLocation location = (ResourceLocation) objectIn.keySet().toArray()[i];
            JsonObject object = objectIn.get(location).getAsJsonObject();

            ResourceLocation enchantmentName = ResourceLocation.parse(object.getAsJsonPrimitive("registry_name").getAsString());
            ResourceKey<Enchantment> enchantmentKey = ResourceKey.create(Registries.ENCHANTMENT, enchantmentName);
            String typeName = object.getAsJsonPrimitive("shape_type").getAsString();
            EnchantmentShape.Type shapeType = EnchantmentShape.getType(typeName);

            if (shapeType == null) {
                EnchMod.LOGGER.info("\"{}\" is not a valid enchantment shape type", typeName);
                continue;
            }
            ResourceLocation enchantmentTexture = ResourceLocation.parse(object.getAsJsonPrimitive("texture").getAsString());

            ENCHANTMENT_DATA.put(enchantmentKey, new EnchantmentShape(shapeType, enchantmentTexture));
            float test = 0;
        }
    }

    public record MalignantConversionData(Attribute sourceAttribute, double consumptionRatio, List<Pair<Attribute, Double>> targetAttributes) {
    }
}
