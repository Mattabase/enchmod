package team.lodestar.enchmod.datagen.enchantment;

import com.google.common.collect.ImmutableList;
import com.google.gson.JsonElement;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.conditions.ConditionalOps;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.conditions.WithConditions;
import org.apache.commons.lang3.tuple.Triple;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.datagen.EnchmodLangDatagen;
import team.lodestar.enchmod.datagen.enchantment.database.dataentry.WaywardDatagenJsonBody;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import static net.minecraft.data.PackOutput.Target.DATA_PACK;

public class EnchantmentEverythingDatagen implements DataProvider {

    protected final PackOutput packOutput;
    protected final EnchmodLangDatagen langDatagen;
    protected final CompletableFuture<HolderLookup.Provider> lookupProvider;
    protected final String modId;

    public EnchantmentEverythingDatagen(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider, EnchmodLangDatagen langDatagen) {
        this(packOutput, lookupProvider, langDatagen, EnchMod.MODID);
    }
    public EnchantmentEverythingDatagen(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider, EnchmodLangDatagen langDatagen, String modId) {
        this.packOutput = packOutput;
        this.langDatagen = langDatagen;
        this.lookupProvider = lookupProvider;
        this.modId = modId;
    }

    @SuppressWarnings("unchecked")
    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        HashMap<String, PackOutput.PathProvider> paths = new HashMap<>();
        ImmutableList.Builder<CompletableFuture<?>> futuresBuilder = new ImmutableList.Builder<>();

        return lookupProvider.thenCompose(provider -> {
            var dynamicOps = RegistryOps.create(JsonOps.INSTANCE, provider);
            EnchantmentDatagenSystemCommons.forAllMatchingData(WaywardDatagenJsonBody.class, builder -> {
                WaywardDatagenJsonBody body = builder;
                var awaaa = body.getCodec();
                futuresBuilder.add(CompletableFuture.supplyAsync(() -> {
                    var path = body.getDataLocation();
                    var key = body.getId();
                    path = path + "/" + key.getNamespace();
                    if (!paths.containsKey(path)) {
                        paths.put(path, packOutput.createPathProvider(DATA_PACK, path));
                    }
                    key = ResourceLocation.fromNamespaceAndPath(modId, key.getPath());

                    var instance = body.build(this, provider);

                    JsonElement wawa = body.buildJson(dynamicOps, instance);
                    return Pair.of(wawa, paths.get(path).json(key));
                }).thenComposeAsync((encoded) -> DataProvider.saveStable(cache, encoded.getFirst(), encoded.getSecond())));

            });
            return CompletableFuture.allOf(futuresBuilder.build().toArray(CompletableFuture[]::new));
        });
    }

    @Override
    public String getName() {
        return "Enchmod Enchantment Commons Datagen";
    }

    public ResourceLocation getBrickTextureLocation(String texture, boolean curse) {
        return EnchMod.path("brick/" + (curse ? "curse" : "enchant") + "/" + texture);
    }

}
