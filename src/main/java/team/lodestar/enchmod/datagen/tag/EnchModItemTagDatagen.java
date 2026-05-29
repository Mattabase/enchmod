package team.lodestar.enchmod.datagen.tag;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.datagen.enchantment.database.dataentry.EnchantmentDefinitionJsonBody;
import team.lodestar.enchmod.datagen.enchantment.EnchantmentDatagenSystemCommons;
import team.lodestar.enchmod.registry.ModItems;
import team.lodestar.enchmod.registry.ModTags;

import java.util.concurrent.CompletableFuture;

import static team.lodestar.enchmod.registry.ModTags.ItemTags.ENCHANTING_TABLE_CURSE_FUEL;
import static team.lodestar.enchmod.registry.ModTags.ItemTags.ENCHANTING_TABLE_ENCHANTMENT_FUEL;

public class EnchModItemTagDatagen extends ItemTagsProvider {

    public EnchModItemTagDatagen(PackOutput pOutput, CompletableFuture<HolderLookup.Provider> pLookupProvider, CompletableFuture<TagLookup<Block>> pBlockTags, @Nullable ExistingFileHelper existingFileHelper) {
        super(pOutput, pLookupProvider, pBlockTags, EnchMod.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(Provider pProvider) {
        EnchantmentDatagenSystemCommons.forAllMatchingData(EnchantmentDefinitionJsonBody.class, f -> f.addItemTags(this));

        tag(ENCHANTING_TABLE_ENCHANTMENT_FUEL).add(Items.LAPIS_LAZULI);
        tag(ENCHANTING_TABLE_CURSE_FUEL).add(ModItems.LAPIS_RUBORIS.get());
    }

    public final IntrinsicTagAppender<Item> enchantmentTag(ResourceKey<Enchantment> enchantment) {
        TagKey<Item> enchantable = ModTags.ItemTags.ENCHANTABLE_TAGS.get(enchantment);
        return tag(enchantable);
    }
}