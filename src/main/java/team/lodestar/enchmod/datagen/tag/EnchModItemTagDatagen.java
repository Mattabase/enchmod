package team.lodestar.enchmod.datagen.tag;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.datagen.enchantment.EnchantmentDatagenDatabase;
import team.lodestar.enchmod.registry.ModTags;

import java.util.concurrent.CompletableFuture;

public class EnchModItemTagDatagen extends ItemTagsProvider {

    public EnchModItemTagDatagen(PackOutput pOutput, CompletableFuture<HolderLookup.Provider> pLookupProvider, CompletableFuture<TagLookup<Block>> pBlockTags, @Nullable ExistingFileHelper existingFileHelper) {
        super(pOutput, pLookupProvider, pBlockTags, EnchMod.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(Provider pProvider) {
        for (EnchantmentDatagenDatabase.EnchantmentDatagenData lang : EnchantmentDatagenDatabase.DATA.values()) {
            lang.addItemTags(this);
        }
    }

    public final IntrinsicTagAppender<Item> enchantmentTag(ResourceKey<Enchantment> enchantment) {
        TagKey<Item> enchantable = ModTags.ItemTags.ENCHANTABLE_TAGS.get(enchantment);
        return tag(enchantable);
    }
}