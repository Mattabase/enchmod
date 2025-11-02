package team.lodestar.enchmod.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.registries.RegistryPatchGenerator;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.datagen.enchantment.EnchmodEnchantmentDatagen;
import team.lodestar.lodestone.*;

import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class EnchmodRegistryDataGenerator extends DatapackBuiltinEntriesProvider {

    private static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
            .add(Registries.ENCHANTMENT, EnchmodEnchantmentDatagen::bootstrap)
            .add(Registries.DAMAGE_TYPE, EnchmodDamageTypeDatagen::bootstrap);

    public EnchmodRegistryDataGenerator(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, RegistryPatchGenerator.createLookup(registries, BUILDER), Set.of("minecraft", EnchMod.MOD_ID, LodestoneLib.LODESTONE));
    }
}
