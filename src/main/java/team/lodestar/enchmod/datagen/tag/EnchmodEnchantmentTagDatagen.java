package team.lodestar.enchmod.datagen.tag;

import net.minecraft.core.HolderLookup.*;
import net.minecraft.data.*;
import net.minecraft.data.tags.*;
import net.minecraft.tags.*;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.common.data.*;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.datagen.enchantment.database.dataentry.EnchantmentDefinitionJsonBody;
import team.lodestar.enchmod.datagen.enchantment.EnchantmentDatagenSystemCommons;

import java.util.concurrent.CompletableFuture;

public class EnchmodEnchantmentTagDatagen extends EnchantmentTagsProvider {

    public EnchmodEnchantmentTagDatagen(PackOutput pOutput, CompletableFuture<Provider> pProvider, ExistingFileHelper existingFileHelper) {
        super(pOutput, pProvider, EnchMod.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(Provider pProvider) {
        EnchantmentDatagenSystemCommons.forAllMatchingData(EnchantmentDefinitionJsonBody.class, f -> f.addEnchantmentTags(this));
    }

    public TagAppender<Enchantment> enchantmentTag(TagKey<Enchantment> tag) {
        return super.tag(tag);
    }
}