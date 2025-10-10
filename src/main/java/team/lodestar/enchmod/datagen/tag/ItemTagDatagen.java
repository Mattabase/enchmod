package team.lodestar.enchmod.datagen.tag;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.registry.ModTags;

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

        tag(ModTags.ItemTags.BUBBLE_PRESERVATION_ENCHANTABLE)
                .addTags(ItemTags.SWORD_ENCHANTABLE, ItemTags.TRIDENT_ENCHANTABLE, ItemTags.MACE_ENCHANTABLE, ItemTags.MINING_ENCHANTABLE, ModTags.ItemTags.RANGED_ENCHANTABLE);
        tag(ModTags.ItemTags.WIND_UP_ENCHANTABLE)
                .addTags(ItemTags.SWORD_ENCHANTABLE, ModTags.ItemTags.AXE_ENCHANTABLE, ItemTags.TRIDENT_ENCHANTABLE, ItemTags.PICKAXES, ItemTags.AXES, ItemTags.SHOVELS);
        tag(ModTags.ItemTags.SHIELD_ENCHANTABLE)
                .add(Items.SHIELD);


        tag(ModTags.ItemTags.REACH_ENCHANTABLE)
                .addTags(ItemTags.CHEST_ARMOR_ENCHANTABLE);
        tag(ModTags.ItemTags.IRON_STANCE_ENCHANTABLE)
                .addTags(ItemTags.CHEST_ARMOR_ENCHANTABLE);
        tag(ModTags.ItemTags.QUICK_EATER_ENCHANTABLE)
                .addTags(ItemTags.HEAD_ARMOR_ENCHANTABLE);
        tag(ModTags.ItemTags.STEALTH_ENCHANTABLE)
                .addTags(ItemTags.ARMOR_ENCHANTABLE);
        tag(ModTags.ItemTags.SHRINK_ENCHANTABLE)
                .addTags(ItemTags.ARMOR_ENCHANTABLE);
        tag(ModTags.ItemTags.PETRIFYING_GAZE_ENCHANTABLE)
                .addTags(ItemTags.HEAD_ARMOR_ENCHANTABLE);

        tag(ModTags.ItemTags.FRENZY_ENCHANTABLE)
                .addTags(ItemTags.SWORD_ENCHANTABLE, ModTags.ItemTags.AXE_ENCHANTABLE, ItemTags.MACE_ENCHANTABLE, ItemTags.TRIDENT_ENCHANTABLE, ModTags.ItemTags.RANGED_ENCHANTABLE);
        tag(ModTags.ItemTags.SOUL_EATER_ENCHANTABLE)
                .addTags(ItemTags.SWORD_ENCHANTABLE, ModTags.ItemTags.AXE_ENCHANTABLE, ItemTags.TRIDENT_ENCHANTABLE);
        tag(ModTags.ItemTags.FORWARD_STRIKE_ENCHANTABLE)
                .addTags(ItemTags.SWORD_ENCHANTABLE, ItemTags.TRIDENT_ENCHANTABLE);
        tag(ModTags.ItemTags.GRUDGE_ENCHANTABLE)
                .addTags(ItemTags.SWORD_ENCHANTABLE, ModTags.ItemTags.AXE_ENCHANTABLE, ItemTags.TRIDENT_ENCHANTABLE);
        tag(ModTags.ItemTags.SKULL_BREAKER_ENCHANTABLE)
                .addTags(ItemTags.MACE_ENCHANTABLE, ModTags.ItemTags.AXE_ENCHANTABLE);
        tag(ModTags.ItemTags.SUPLEX_ENCHANTABLE)
                .addTags(ItemTags.MACE_ENCHANTABLE, ModTags.ItemTags.AXE_ENCHANTABLE);
        tag(ModTags.ItemTags.SPIN_ATTACK_ENCHANTABLE)
                .addTags(ItemTags.SWORD_ENCHANTABLE);

        tag(ModTags.ItemTags.ARROW_PRESERVATION_ENCHANTABLE)
                .addTags(ModTags.ItemTags.RANGED_ENCHANTABLE);
        tag(ModTags.ItemTags.BALLISTA_ENCHANTABLE)
                .addTags(ModTags.ItemTags.RANGED_ENCHANTABLE);
        tag(ModTags.ItemTags.EAGLES_EYE_ENCHANTABLE)
                .addTags(ModTags.ItemTags.RANGED_ENCHANTABLE);
        tag(ModTags.ItemTags.RECOIL_ENCHANTABLE)
                .addTags(ModTags.ItemTags.RANGED_ENCHANTABLE);
        tag(ModTags.ItemTags.RICOCHET_ENCHANTABLE)
                .addTags(ModTags.ItemTags.RANGED_ENCHANTABLE);
        tag(ModTags.ItemTags.GROWTH_ENCHANTABLE)
                .addTags(ModTags.ItemTags.RANGED_ENCHANTABLE);

        tag(ModTags.ItemTags.KNOCKBACK_ENCHANTABLE)
                .addTags(ItemTags.SWORD_ENCHANTABLE, ModTags.ItemTags.AXE_ENCHANTABLE, ItemTags.TRIDENT_ENCHANTABLE, ItemTags.MACE_ENCHANTABLE);

        tag(ModTags.ItemTags.AXE_ENCHANTABLE)
                .addTags(ItemTags.AXES);
        tag(ModTags.ItemTags.RANGED_ENCHANTABLE)
                .addTags(ItemTags.CROSSBOW_ENCHANTABLE, ItemTags.BOW_ENCHANTABLE);
        tag(ModTags.ItemTags.TEMPEST_ENCHANTABLE)
                .addTags(ModTags.ItemTags.SHIELD_ENCHANTABLE);
    }
}