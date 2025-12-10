package team.lodestar.enchmod.registry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.BaseMappedRegistry;
import net.neoforged.neoforge.registries.ModifyRegistriesEvent;
import team.lodestar.enchmod.EnchMod;

import java.lang.reflect.Method;
import java.util.Set;

public class ModRegistryChanges {

    //We need all this data on the client, maybe except whatever enchantment provider types are

    private static final Set<Registry<?>> ENCHMOD_VANILLA_SYNC_REGISTRIES = Set.of(
            BuiltInRegistries.ENCHANTMENT_EFFECT_COMPONENT_TYPE,
            BuiltInRegistries.ENCHANTMENT_LEVEL_BASED_VALUE_TYPE,
            BuiltInRegistries.ENCHANTMENT_ENTITY_EFFECT_TYPE,
            BuiltInRegistries.ENCHANTMENT_LOCATION_BASED_EFFECT_TYPE,
            BuiltInRegistries.ENCHANTMENT_VALUE_EFFECT_TYPE,
            BuiltInRegistries.ENCHANTMENT_PROVIDER_TYPE
    );

    @SuppressWarnings("UnstableApiUsage")
    public static void modifyRegistries(ModifyRegistriesEvent event) {
        for (var registry : ENCHMOD_VANILLA_SYNC_REGISTRIES) {
            setSync((BaseMappedRegistry<?>) registry);
        }
        EnchMod.LOGGER.info("Successfully modified vanilla enchantment registries");
    }

    @SuppressWarnings("UnstableApiUsage")
    public static void setSync(BaseMappedRegistry<?> registry) {
        try {
            Method m = BaseMappedRegistry.class.getDeclaredMethod("setSync", boolean.class);
            m.setAccessible(true); // bypass visibility
            m.invoke(registry, true);
        } catch (Exception e) {
            throw new RuntimeException("Failed to call BaseMappedRegistry#setSync", e);
        }
    }
}
