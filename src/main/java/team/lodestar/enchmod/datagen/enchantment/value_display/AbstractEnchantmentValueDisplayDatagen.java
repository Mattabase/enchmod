package team.lodestar.enchmod.datagen.enchantment.value_display;

import com.google.gson.JsonObject;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import team.lodestar.enchmod.datagen.EnchmodLangDatagen;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static net.minecraft.data.PackOutput.Target.DATA_PACK;

public abstract class AbstractEnchantmentValueDisplayDatagen implements DataProvider {

    protected final List<AbstractEnchantmentDisplayBuilder> builders = new ArrayList<>();
    protected final PackOutput packOutput;
    protected final EnchmodLangDatagen langDatagen;
    protected final String modId;
    protected final String displayType;

    public AbstractEnchantmentValueDisplayDatagen(PackOutput packOutput, EnchmodLangDatagen langDatagen, String modId, String displayType) {
        this.packOutput = packOutput;
        this.langDatagen = langDatagen;
        this.modId = modId;
        this.displayType = displayType;
        addEntries();
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        PackOutput.PathProvider pathProvider = packOutput.createPathProvider(DATA_PACK, "enchmod_data/value_display/" + displayType);
        List<CompletableFuture<?>> results = new ArrayList<>();
        for (AbstractEnchantmentDisplayBuilder builder : builders) {
            var json = builder.build();
            var key = builder.id;
            key = ResourceLocation.fromNamespaceAndPath(modId, key.getPath());
            results.add(DataProvider.saveStable(cache, json, pathProvider.json(key)));
        }
        return CompletableFuture.allOf(results.toArray(CompletableFuture[]::new));
    }

    public abstract void addEntries();

    public void add(AbstractEnchantmentDisplayBuilder builder) {
        builders.add(builder);
    }

    public static abstract class AbstractEnchantmentDisplayBuilder {
        protected final ResourceLocation id;

        protected AbstractEnchantmentDisplayBuilder(ResourceLocation id) {
            this.id = id;
        }

        public abstract JsonObject build();

        public ResourceLocation getId() {
            return id;
        }
    }
}
