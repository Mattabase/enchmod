package team.lodestar.enchmod.datagen.tag;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup.*;
import net.minecraft.data.*;
import net.minecraft.data.tags.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.*;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.neoforge.common.data.*;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentKeys;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class EnchantmentTagDatagen extends EnchantmentTagsProvider {

    public EnchantmentTagDatagen(PackOutput pOutput, CompletableFuture<Provider> pProvider, ExistingFileHelper existingFileHelper) {
        super(pOutput, pProvider, EnchMod.MOD_ID, existingFileHelper);
    }

    @SuppressWarnings("unchecked")
    @Override
    protected void addTags(Provider pProvider) {
        var boons = new ArrayList<>(List.of(
                Enchantments.UNBREAKING, Enchantments.EFFICIENCY, Enchantments.SHARPNESS, Enchantments.POWER, Enchantments.LURE
        ));
        var notTreasure = new ArrayList<>(List.of(
                Enchantments.MENDING
        ));
        for (ResourceKey<Enchantment> enchantment : ModEnchantmentKeys.ENCHANTMENTS) {
            tag(EnchantmentTags.NON_TREASURE).add(enchantment);
        }
        for (ResourceKey<Enchantment> boon : boons) {
            tag(EnchantmentTags.IN_ENCHANTING_TABLE).remove(boon);
        }
        for (ResourceKey<Enchantment> enchantment : notTreasure) {
            tag(EnchantmentTags.TREASURE).remove(enchantment);
            tag(EnchantmentTags.NON_TREASURE).add(enchantment);
        }
    }
}