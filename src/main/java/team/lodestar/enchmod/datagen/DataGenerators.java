package team.lodestar.enchmod.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.datagen.enchantment.EnchantmentBrickDatagen;
import team.lodestar.enchmod.datagen.enchantment.value_display.EnchantmentAttributeDisplayDatagen;
import team.lodestar.enchmod.datagen.enchantment.value_display.EnchantmentEntityEffectDisplayDatagen;
import team.lodestar.enchmod.datagen.enchantment.value_display.EnchantmentValueComponentDisplayDatagen;
import team.lodestar.enchmod.datagen.tag.*;

import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = EnchMod.MODID)
public class DataGenerators {

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> provider = event.getLookupProvider();
        ExistingFileHelper helper = event.getExistingFileHelper();

        boolean includeClient = event.includeClient();
        boolean includeServer = event.includeServer();

        var registryDataDatagen = new EnchmodRegistryDataGenerator(output, provider);
        var registryProvider = registryDataDatagen.getRegistryProvider();
        generator.addProvider(includeServer, registryDataDatagen);

        var langDatagen = new EnchmodLangDatagen(output);
        var soundDatagen = new EnchmodSoundEventDatagen(output, helper);
        var itemModelsDatagen = new EnchmodItemModelDatagen(output, helper);
        var blockStateDatagen = new EnchmodBlockStateDatagen(output, helper, itemModelsDatagen);

        var blockTagDatagen = new EnchmodBlockTagDatagen(output, registryProvider, helper);
        var itemTagDatagen = new EnchModItemTagDatagen(output, registryProvider, blockTagDatagen.contentsGetter(), helper);
        var enchantmentTagDatagen = new EnchmodEnchantmentTagDatagen(output, registryProvider, helper);
        var damageTypeTagDatagen = new EnchmodDamageTypeTagDatagen(output, registryProvider, helper);
        var entityTypeTagDatagen = new EnchmodEntityTypeTagDatagen(output, registryProvider, helper);

        var enchantmentBrickDatagen = new EnchantmentBrickDatagen(output);
        var enchantmentAttributeDisplayDatagen = new EnchantmentAttributeDisplayDatagen(output, langDatagen);
        var enchantmentEntityEffectDisplayDatagen = new EnchantmentEntityEffectDisplayDatagen(output, langDatagen);
        var enchantmentValueComponentDisplayDatagen = new EnchantmentValueComponentDisplayDatagen(output, langDatagen);

        generator.addProvider(includeServer, langDatagen);
        generator.addProvider(includeClient, soundDatagen);
        generator.addProvider(includeClient, itemModelsDatagen);
        generator.addProvider(includeClient, blockStateDatagen);

        generator.addProvider(includeServer, blockTagDatagen);
        generator.addProvider(includeServer, itemTagDatagen);
        generator.addProvider(includeServer, enchantmentTagDatagen);
        generator.addProvider(includeServer, damageTypeTagDatagen);
        generator.addProvider(includeServer, entityTypeTagDatagen);

        generator.addProvider(includeServer, enchantmentBrickDatagen);
        generator.addProvider(includeServer, enchantmentAttributeDisplayDatagen);
        generator.addProvider(includeServer, enchantmentEntityEffectDisplayDatagen);
        generator.addProvider(includeServer, enchantmentValueComponentDisplayDatagen);

    }
}
