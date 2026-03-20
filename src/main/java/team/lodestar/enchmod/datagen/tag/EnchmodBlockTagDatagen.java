package team.lodestar.enchmod.datagen.tag;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import team.lodestar.enchmod.EnchMod;

import javax.annotation.Nullable;
import java.util.concurrent.CompletableFuture;

public class EnchmodBlockTagDatagen extends BlockTagsProvider {

    public EnchmodBlockTagDatagen(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, EnchMod.MODID, existingFileHelper);
    }

    @Override
    public String getName() {
        return "Enchmod Block Tags";
    }

    @Override
    protected void addTags(HolderLookup.Provider pProvider) {
    }
}