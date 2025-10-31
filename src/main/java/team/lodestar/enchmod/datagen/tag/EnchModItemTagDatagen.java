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

    @SuppressWarnings("unchecked")
    @Override
    protected void addTags(Provider pProvider) {

        for (EnchantmentDatagenDatabase.EnchantmentDatagenData lang : EnchantmentDatagenDatabase.DATA) {
            lang.addItemTags(this);
        }


        tag(ModTags.ItemTags.ENCHANTMENT_HOLDER)
                .add(Items.BOOK, Items.ENCHANTED_BOOK);

        tag(ModTags.ItemTags.AFFECTED_BY_DRAW_SPEED).addTags(ModTags.ItemTags.RANGED_ENCHANTABLE);

        tag(ModTags.ItemTags.MELEE_ENCHANTABLE).addTags(ItemTags.SWORD_ENCHANTABLE, ModTags.ItemTags.AXE_ENCHANTABLE, ItemTags.TRIDENT_ENCHANTABLE, ItemTags.MACE_ENCHANTABLE, ModTags.ItemTags.KNIFE_ENCHANTABLE);
        tag(ModTags.ItemTags.RANGED_ENCHANTABLE).addTags(ItemTags.CROSSBOW_ENCHANTABLE, ItemTags.BOW_ENCHANTABLE);
        tag(ModTags.ItemTags.WEAPON_ENCHANTABLE).addTags(ModTags.ItemTags.MELEE_ENCHANTABLE, ModTags.ItemTags.RANGED_ENCHANTABLE);

        tag(ModTags.ItemTags.SHIELD_ENCHANTABLE).add(Items.SHIELD);
        tag(ModTags.ItemTags.AXE_ENCHANTABLE).addTags(ItemTags.AXES);
        tag(ModTags.ItemTags.KNIFE_ENCHANTABLE).addTags(ModTags.ItemTags.FD_KNIVES, ModTags.ItemTags.C_KNIVES);

        tag(ModTags.ItemTags.FD_KNIVES);
        tag(ModTags.ItemTags.C_KNIVES);

    }

    public final IntrinsicTagAppender<Item> enchantmentTag(ResourceKey<Enchantment> enchantment) {
        TagKey<Item> enchantable = ModTags.ItemTags.ENCHANTABLE_TAGS.get(enchantment);
        return tag(enchantable);
    }
}