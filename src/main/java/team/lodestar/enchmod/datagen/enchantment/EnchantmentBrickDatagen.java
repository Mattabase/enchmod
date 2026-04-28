package team.lodestar.enchmod.datagen.enchantment;

import com.google.gson.JsonObject;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import team.lodestar.enchmod.EnchMod;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static net.minecraft.data.PackOutput.Target.DATA_PACK;

public record EnchantmentBrickDatagen(PackOutput packOutput, String modId) implements DataProvider {

    public EnchantmentBrickDatagen(PackOutput packOutput) {
        this(packOutput, EnchMod.MODID);
    }
    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        PackOutput.PathProvider pathProvider = packOutput.createPathProvider(DATA_PACK, "enchmod_data/enchant");
        List<CompletableFuture<?>> results = new ArrayList<>();
        for (EnchantmentDatagenDatabase.EnchantmentDatagenData datum : EnchantmentDatagenDatabase.DATA.values()) {
            JsonObject json = datum.addBrickData(this);
            var key = datum.getKey();
            key = ResourceLocation.fromNamespaceAndPath(modId, key.getNamespace() + "/" + key.getPath());
            results.add(DataProvider.saveStable(cache, json, pathProvider.json(key)));
        }
        return CompletableFuture.allOf(results.toArray(CompletableFuture[]::new));
    }

    @Override
    public String getName() {
        return "Enchantment Bricks";
    }

    public String getTextureLocation(String texture, boolean curse) {
        return modId + ":brick/" + (curse ? "curse" : "enchant") + "/" + texture;
    }
}
