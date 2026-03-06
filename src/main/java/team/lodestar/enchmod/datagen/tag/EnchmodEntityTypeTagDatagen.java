package team.lodestar.enchmod.datagen.tag;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.tags.EntityTypeTags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.registry.ModTags;

import java.util.concurrent.CompletableFuture;

public class EnchmodEntityTypeTagDatagen extends EntityTypeTagsProvider {

    public EnchmodEntityTypeTagDatagen(PackOutput pOutput, CompletableFuture<Provider> pProvider, ExistingFileHelper existingFileHelper) {
        super(pOutput, pProvider, EnchMod.MODID, existingFileHelper);
    }

    @SuppressWarnings("unchecked")
    @Override
    protected void addTags(Provider pProvider) {
        tag(ModTags.EntityTypeTags.SENSETIVE_TO_SOUL_EATER)
                .addTag(EntityTypeTags.UNDEAD);
    }
}