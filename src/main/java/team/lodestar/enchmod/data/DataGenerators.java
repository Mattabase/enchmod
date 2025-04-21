package team.lodestar.enchmod.data;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import team.lodestar.enchmod.EnchMod;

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

        var registryDataProvider = new RegistryDataGenerator(output, provider);
        generator.addProvider(includeServer, registryDataProvider);
        generator.addProvider(includeServer, new EnchantmentLangDatagen(output));

        var blockTagDatagen = new BlockTagDatagen(output, provider, helper);
        var itemTagDatagen = new ItemTagDatagen(output, provider, blockTagDatagen.contentsGetter(), helper);
        var damageTypeDatagen = new DamageTypeTagDatagen(output, provider, helper);
        generator.addProvider(includeServer, blockTagDatagen);
        generator.addProvider(includeServer, itemTagDatagen);
        generator.addProvider(includeServer, damageTypeDatagen);

    }
}
