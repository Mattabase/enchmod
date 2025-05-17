package team.lodestar.enchmod.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.datagen.tag.DamageTypeTagDatagen;
import team.lodestar.enchmod.datagen.tag.EnchantmentTagDatagen;
import team.lodestar.enchmod.datagen.tag.ItemTagDatagen;

import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = EnchMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class DataGenerators {

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> provider = event.getLookupProvider();
        ExistingFileHelper helper = event.getExistingFileHelper();

        final boolean includeClient = event.includeClient();
        final boolean includeServer = event.includeServer();

        var registryDataDatagen = new RegistryDataGenerator(output, provider);
        var registryProvider = registryDataDatagen.getRegistryProvider();
        generator.addProvider(includeServer, registryDataDatagen);
        generator.addProvider(includeServer, new EnchantmentLangDatagen(output));

        var soundDatagen = new SoundEventDatagen(output, helper);

        var blockTagDatagen = new BlockTagDatagen(output, registryProvider, helper);
        var damageTypeDatagen = new DamageTypeTagDatagen(output, registryProvider, helper);
        var enchantmentTagDatagen = new EnchantmentTagDatagen(output, registryProvider, helper);
        var itemTagDatagen = new ItemTagDatagen(output, registryProvider, blockTagDatagen.contentsGetter(), helper);

        generator.addProvider(includeClient, soundDatagen);

        generator.addProvider(includeServer, blockTagDatagen);
        generator.addProvider(includeServer, damageTypeDatagen);
        generator.addProvider(includeServer, enchantmentTagDatagen);
        generator.addProvider(includeServer, itemTagDatagen);

    }
}
