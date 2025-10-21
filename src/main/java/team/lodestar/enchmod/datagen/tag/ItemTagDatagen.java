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
import net.minecraft.world.item.enchantment.Enchantments;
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

        enchantmentTag(ModEnchantmentKeys.WIND_UP, ModTags.ItemTags.MELEE_ENCHANTABLE, ItemTags.MINING_ENCHANTABLE, ItemTags.CROSSBOW_ENCHANTABLE);
        enchantmentTag(ModEnchantmentKeys.BUBBLE_PRESERVATION, ItemTags.SWORD_ENCHANTABLE, ItemTags.TRIDENT_ENCHANTABLE, ItemTags.MACE_ENCHANTABLE, ItemTags.MINING_ENCHANTABLE, ModTags.ItemTags.RANGED_ENCHANTABLE);

        enchantmentTag(ModEnchantmentKeys.SHRINK, ItemTags.ARMOR_ENCHANTABLE);
        enchantmentTag(ModEnchantmentKeys.STEALTH, ItemTags.ARMOR_ENCHANTABLE);

        enchantmentTag(ModEnchantmentKeys.QUICK_EATER, ItemTags.HEAD_ARMOR_ENCHANTABLE);
        enchantmentTag(ModEnchantmentKeys.PETRIFYING_GAZE, ItemTags.HEAD_ARMOR_ENCHANTABLE);

        enchantmentTag(ModEnchantmentKeys.REACH, ItemTags.CHEST_ARMOR_ENCHANTABLE);
        enchantmentTag(ModEnchantmentKeys.IRON_STANCE, ItemTags.CHEST_ARMOR_ENCHANTABLE);

        enchantmentTag(ModEnchantmentKeys.MARATHON, ItemTags.FOOT_ARMOR_ENCHANTABLE);
        enchantmentTag(ModEnchantmentKeys.HEAD_STOMPER, ItemTags.FOOT_ARMOR_ENCHANTABLE);

        enchantmentTag(ModEnchantmentKeys.TEMPEST, ModTags.ItemTags.SHIELD_ENCHANTABLE);

        enchantmentTag(ModEnchantmentKeys.FRENZY, ItemTags.SWORD_ENCHANTABLE, ModTags.ItemTags.AXE_ENCHANTABLE, ItemTags.MACE_ENCHANTABLE, ItemTags.TRIDENT_ENCHANTABLE, ModTags.ItemTags.RANGED_ENCHANTABLE);
        enchantmentTag(ModEnchantmentKeys.RAGE, ItemTags.SWORD_ENCHANTABLE, ModTags.ItemTags.AXE_ENCHANTABLE, ItemTags.TRIDENT_ENCHANTABLE);
        enchantmentTag(ModEnchantmentKeys.SUPLEX, ModTags.ItemTags.AXE_ENCHANTABLE, ItemTags.MACE_ENCHANTABLE);
        enchantmentTag(ModEnchantmentKeys.SHOCKWAVE, ModTags.ItemTags.AXE_ENCHANTABLE, ItemTags.MACE_ENCHANTABLE);
        enchantmentTag(ModEnchantmentKeys.SOUL_EATER, ItemTags.SWORD_ENCHANTABLE, ModTags.ItemTags.AXE_ENCHANTABLE, ItemTags.TRIDENT_ENCHANTABLE);
        enchantmentTag(ModEnchantmentKeys.SPIN_ATTACK, ItemTags.SWORD_ENCHANTABLE);
        enchantmentTag(ModEnchantmentKeys.LIGHT_ALLOY, ItemTags.MACE_ENCHANTABLE);
        enchantmentTag(ModEnchantmentKeys.SKULL_BREAKER, ModTags.ItemTags.AXE_ENCHANTABLE, ItemTags.MACE_ENCHANTABLE);
        enchantmentTag(ModEnchantmentKeys.FORWARD_STRIKE, ItemTags.SWORD_ENCHANTABLE, ItemTags.TRIDENT_ENCHANTABLE);

        enchantmentTag(ModEnchantmentKeys.RECOIL, ModTags.ItemTags.RANGED_ENCHANTABLE);
        enchantmentTag(ModEnchantmentKeys.GROWTH, ModTags.ItemTags.RANGED_ENCHANTABLE);
        enchantmentTag(ModEnchantmentKeys.NAILING, ItemTags.CROSSBOW_ENCHANTABLE);
        enchantmentTag(ModEnchantmentKeys.RICOCHET, ModTags.ItemTags.RANGED_ENCHANTABLE);
        enchantmentTag(ModEnchantmentKeys.ACID_RAIN, ModTags.ItemTags.RANGED_ENCHANTABLE);
        enchantmentTag(ModEnchantmentKeys.HEAVY_SHOT, ModTags.ItemTags.RANGED_ENCHANTABLE);
        enchantmentTag(ModEnchantmentKeys.EAGLES_EYE, ModTags.ItemTags.RANGED_ENCHANTABLE);
        enchantmentTag(ModEnchantmentKeys.BOMB_ARROWS, ModTags.ItemTags.RANGED_ENCHANTABLE);
        enchantmentTag(ModEnchantmentKeys.BUBBLE_ARROWS, ModTags.ItemTags.RANGED_ENCHANTABLE);
        enchantmentTag(ModEnchantmentKeys.ARROW_PRESERVATION, ModTags.ItemTags.RANGED_ENCHANTABLE);

        //We change the datagen of these enchantments to use unique tags instead of the default
        //Only the enchantments we actually modify go here though
        enchantmentTag(Enchantments.PROTECTION, ItemTags.ARMOR_ENCHANTABLE);
        enchantmentTag(Enchantments.FIRE_PROTECTION, ItemTags.ARMOR_ENCHANTABLE);
        enchantmentTag(Enchantments.BLAST_PROTECTION, ItemTags.ARMOR_ENCHANTABLE);
        enchantmentTag(Enchantments.PROJECTILE_PROTECTION, ItemTags.ARMOR_ENCHANTABLE);
        enchantmentTag(Enchantments.THORNS, ItemTags.CHEST_ARMOR_ENCHANTABLE);
        enchantmentTag(Enchantments.SHARPNESS, ItemTags.SWORD_ENCHANTABLE, ModTags.ItemTags.AXE_ENCHANTABLE, ItemTags.TRIDENT_ENCHANTABLE);
        enchantmentTag(Enchantments.KNOCKBACK, ModTags.ItemTags.MELEE_ENCHANTABLE);
        enchantmentTag(Enchantments.FIRE_ASPECT, ModTags.ItemTags.AXE_ENCHANTABLE);
        enchantmentTag(Enchantments.SWEEPING_EDGE, ItemTags.SWORD_ENCHANTABLE);
        enchantmentTag(Enchantments.EFFICIENCY, ItemTags.MINING_ENCHANTABLE);
        enchantmentTag(Enchantments.POWER, ModTags.ItemTags.RANGED_ENCHANTABLE);
        enchantmentTag(Enchantments.FLAME, ModTags.ItemTags.RANGED_ENCHANTABLE);
        enchantmentTag(Enchantments.INFINITY, ModTags.ItemTags.RANGED_ENCHANTABLE);
        enchantmentTag(Enchantments.LURE, ItemTags.FISHING_ENCHANTABLE);
        enchantmentTag(Enchantments.MULTISHOT, ItemTags.CROSSBOW_ENCHANTABLE);
        enchantmentTag(Enchantments.QUICK_CHARGE, ItemTags.CROSSBOW_ENCHANTABLE);
        enchantmentTag(Enchantments.PIERCING, ModTags.ItemTags.RANGED_ENCHANTABLE);
        enchantmentTag(Enchantments.DENSITY, ItemTags.MACE_ENCHANTABLE);
        enchantmentTag(Enchantments.BREACH, ItemTags.MACE_ENCHANTABLE);
        enchantmentTag(Enchantments.WIND_BURST, ItemTags.MACE_ENCHANTABLE);

        tag(ModTags.ItemTags.AFFECTED_BY_DRAW_SPEED).addTags(ModTags.ItemTags.RANGED_ENCHANTABLE);

        tag(ModTags.ItemTags.AXE_ENCHANTABLE).addTags(ItemTags.AXES);
        tag(ModTags.ItemTags.MELEE_ENCHANTABLE).addTags(ItemTags.SWORD_ENCHANTABLE, ModTags.ItemTags.AXE_ENCHANTABLE, ItemTags.TRIDENT_ENCHANTABLE, ItemTags.MACE_ENCHANTABLE);
        tag(ModTags.ItemTags.RANGED_ENCHANTABLE).addTags(ItemTags.CROSSBOW_ENCHANTABLE, ItemTags.BOW_ENCHANTABLE);
        tag(ModTags.ItemTags.SHIELD_ENCHANTABLE).add(Items.SHIELD);
    }

    @SuppressWarnings("unchecked")
    @SafeVarargs
    public final void enchantmentTag(ResourceKey<Enchantment> enchantment, TagKey<Item>... tags) {
        TagKey<Item> enchantable = ModTags.ItemTags.ENCHANTABLE_TAGS.get(enchantment);
        for (TagKey<Item> tag : tags) {
            tag(enchantable).addTags(tag);
        }
    }
}