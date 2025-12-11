package team.lodestar.enchmod.datagen.tag;

import net.minecraft.core.HolderLookup.*;
import net.minecraft.data.*;
import net.minecraft.data.tags.*;
import net.minecraft.tags.*;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.common.data.*;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.datagen.enchantment.EnchantmentDatagenDatabase;

import java.util.concurrent.CompletableFuture;

public class EnchmodEnchantmentTagDatagen extends EnchantmentTagsProvider {

    public EnchmodEnchantmentTagDatagen(PackOutput pOutput, CompletableFuture<Provider> pProvider, ExistingFileHelper existingFileHelper) {
        super(pOutput, pProvider, EnchMod.MOD_ID, existingFileHelper);
    }

    @SuppressWarnings("unchecked")
    @Override
    protected void addTags(Provider pProvider) {
        for (EnchantmentDatagenDatabase.EnchantmentDatagenData lang : EnchantmentDatagenDatabase.DATA.values()) {
            lang.addEnchantmentTags(this);
        }
    }

    public TagAppender<Enchantment> enchantmentTag(TagKey<Enchantment> tag) {
        return super.tag(tag);
    }
}