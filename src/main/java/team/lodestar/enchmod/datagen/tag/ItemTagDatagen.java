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
import team.lodestar.enchmod.registry.ModTags;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentKeys;

import java.util.concurrent.CompletableFuture;

public class ItemTagDatagen extends ItemTagsProvider {

    public ItemTagDatagen(PackOutput pOutput, CompletableFuture<HolderLookup.Provider> pLookupProvider, CompletableFuture<TagLookup<Block>> pBlockTags, @Nullable ExistingFileHelper existingFileHelper) {
        super(pOutput, pLookupProvider, pBlockTags, EnchMod.MOD_ID, existingFileHelper);
    }

    @SuppressWarnings("unchecked")
    @Override
    protected void addTags(Provider pProvider) {
        tag(ModTags.ItemTags.ENCHANTMENT_HOLDER)
                .add(Items.BOOK, Items.ENCHANTED_BOOK);

        tag(ModEnchantmentKeys.BUBBLE_PRESERVATION, ItemTags.SWORD_ENCHANTABLE, ItemTags.TRIDENT_ENCHANTABLE, ItemTags.MACE_ENCHANTABLE, ItemTags.MINING_ENCHANTABLE, ModTags.ItemTags.RANGED_ENCHANTABLE);
        tag(ModEnchantmentKeys.WIND_UP, ItemTags.SWORD_ENCHANTABLE, ModTags.ItemTags.AXE_ENCHANTABLE, ItemTags.TRIDENT_ENCHANTABLE, ItemTags.MINING_ENCHANTABLE, ModTags.ItemTags.RANGED_ENCHANTABLE);

        tag(ModEnchantmentKeys.STEALTH, ItemTags.ARMOR_ENCHANTABLE);
        tag(ModEnchantmentKeys.SHRINK, ItemTags.ARMOR_ENCHANTABLE);

        tag(ModEnchantmentKeys.QUICK_EATER, ItemTags.HEAD_ARMOR_ENCHANTABLE);
        tag(ModEnchantmentKeys.PETRIFYING_GAZE, ItemTags.HEAD_ARMOR_ENCHANTABLE);

        tag(ModEnchantmentKeys.REACH, ItemTags.CHEST_ARMOR_ENCHANTABLE);
        tag(ModEnchantmentKeys.IRON_STANCE, ItemTags.CHEST_ARMOR_ENCHANTABLE);

        tag(ModEnchantmentKeys.HEAD_STOMPER, ItemTags.FOOT_ARMOR_ENCHANTABLE);
        tag(ModEnchantmentKeys.MARATHON, ItemTags.FOOT_ARMOR_ENCHANTABLE);

        tag(ModEnchantmentKeys.TEMPEST, ModTags.ItemTags.SHIELD_ENCHANTABLE);

        tag(ModEnchantmentKeys.FRENZY, ItemTags.SWORD_ENCHANTABLE, ModTags.ItemTags.AXE_ENCHANTABLE, ItemTags.MACE_ENCHANTABLE, ItemTags.TRIDENT_ENCHANTABLE, ModTags.ItemTags.RANGED_ENCHANTABLE);
        tag(ModEnchantmentKeys.SOUL_EATER, ItemTags.SWORD_ENCHANTABLE, ModTags.ItemTags.AXE_ENCHANTABLE, ItemTags.TRIDENT_ENCHANTABLE);
        tag(ModEnchantmentKeys.FORWARD_STRIKE, ItemTags.SWORD_ENCHANTABLE, ItemTags.TRIDENT_ENCHANTABLE);
        tag(ModEnchantmentKeys.GRUDGE, ItemTags.SWORD_ENCHANTABLE, ModTags.ItemTags.AXE_ENCHANTABLE, ItemTags.TRIDENT_ENCHANTABLE);
        tag(ModEnchantmentKeys.SKULL_BREAKER, ItemTags.MACE_ENCHANTABLE, ModTags.ItemTags.AXE_ENCHANTABLE);
        tag(ModEnchantmentKeys.SUPLEX, ItemTags.MACE_ENCHANTABLE, ModTags.ItemTags.AXE_ENCHANTABLE);
        tag(ModEnchantmentKeys.SPIN_ATTACK, ItemTags.SWORD_ENCHANTABLE);

        tag(ModEnchantmentKeys.ARROW_PRESERVATION, ModTags.ItemTags.RANGED_ENCHANTABLE);
        tag(ModEnchantmentKeys.NAILING, ModTags.ItemTags.RANGED_ENCHANTABLE);
        tag(ModEnchantmentKeys.EAGLES_EYE, ModTags.ItemTags.RANGED_ENCHANTABLE);
        tag(ModEnchantmentKeys.RECOIL, ModTags.ItemTags.RANGED_ENCHANTABLE);
        tag(ModEnchantmentKeys.RICOCHET, ModTags.ItemTags.RANGED_ENCHANTABLE);
        tag(ModEnchantmentKeys.GROWTH, ModTags.ItemTags.RANGED_ENCHANTABLE);

        tag(ModTags.ItemTags.KNOCKBACK_ENCHANTABLE)
                .addTags(ItemTags.SWORD_ENCHANTABLE, ModTags.ItemTags.AXE_ENCHANTABLE, ItemTags.TRIDENT_ENCHANTABLE, ItemTags.MACE_ENCHANTABLE);
        tag(ModTags.ItemTags.AXE_ENCHANTABLE)
                .addTags(ItemTags.AXES);
        tag(ModTags.ItemTags.RANGED_ENCHANTABLE)
                .addTags(ItemTags.CROSSBOW_ENCHANTABLE, ItemTags.BOW_ENCHANTABLE);
        tag(ModTags.ItemTags.SHIELD_ENCHANTABLE)
                .add(Items.SHIELD);
    }

    @SuppressWarnings("unchecked")
    @SafeVarargs
    public final void tag(ResourceKey<Enchantment> enchantment, TagKey<Item>... tags) {
        TagKey<Item> enchantable = ModTags.ItemTags.ENCHANTABLE_TAGS.get(enchantment);
        for (TagKey<Item> tag : tags) {
            tag(enchantable).addTags(tag);
        }
    }
}