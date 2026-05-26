package team.lodestar.enchmod.datagen.enchantment;

import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.datagen.EnchmodLangDatagen;
import team.lodestar.enchmod.datagen.enchantment.database.dataentry.WaywardDatagenDatabaseEntry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static net.minecraft.data.PackOutput.Target.DATA_PACK;

public class EnchantmentEverythingDatagen implements DataProvider {

    protected final PackOutput packOutput;
    protected final EnchmodLangDatagen langDatagen;
    protected final String modId;

    public EnchantmentEverythingDatagen(PackOutput packOutput, EnchmodLangDatagen langDatagen) {
        this(packOutput, langDatagen, EnchMod.MODID);
    }
    public EnchantmentEverythingDatagen(PackOutput packOutput, EnchmodLangDatagen langDatagen, String modId) {
        this.packOutput = packOutput;
        this.langDatagen = langDatagen;
        this.modId = modId;

    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        HashMap<String, PackOutput.PathProvider> paths = new HashMap<>();
        List<CompletableFuture<?>> results = new ArrayList<>();
        EnchantmentDatagenSystemCommons.forAllData(builder -> {
            var path = builder.getDataLocation();
            if (path == null) {
                return;
            }
            var json = builder.build(this);
            if (json == null) {
                return;
            }
            var key = builder.getId();
            path = path + "/" + key.getNamespace();
            if (!paths.containsKey(path)) {
                paths.put(path, packOutput.createPathProvider(DATA_PACK, path));
            }
            key = ResourceLocation.fromNamespaceAndPath(modId, key.getPath());
            results.add(DataProvider.saveStable(cache, json, paths.get(path).json(key)));
        });
        return CompletableFuture.allOf(results.toArray(CompletableFuture[]::new));
    }

    @Override
    public String getName() {
        return "Enchmod Enchantment Commons Datagen";
    }

    public String getBrickTextureLocation(String texture, boolean curse) {
        return modId + ":brick/" + (curse ? "curse" : "enchant") + "/" + texture;
    }

}
