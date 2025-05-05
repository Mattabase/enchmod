package team.lodestar.enchmod.data.tag;

import net.minecraft.core.HolderLookup.*;
import net.minecraft.data.*;
import net.minecraft.data.tags.*;
import net.minecraft.tags.*;
import net.neoforged.neoforge.common.data.*;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.registry.key.ModEnchantmentKeys;

import java.util.concurrent.CompletableFuture;

public class EnchantmentTagDatagen extends EnchantmentTagsProvider {

    public EnchantmentTagDatagen(PackOutput pOutput, CompletableFuture<Provider> pProvider, ExistingFileHelper existingFileHelper) {
        super(pOutput, pProvider, EnchMod.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(Provider pProvider) {
        tag(EnchantmentTags.NON_TREASURE).add(
                ModEnchantmentKeys.FORWARD_STRIKE, ModEnchantmentKeys.SNIPE, ModEnchantmentKeys.RECOIL, ModEnchantmentKeys.RICOCHET, ModEnchantmentKeys.EAGLES_EYE, ModEnchantmentKeys.BUBBLE_PRESERVATION
        );
        tag(EnchantmentTags.IN_ENCHANTING_TABLE).add(
                ModEnchantmentKeys.FORWARD_STRIKE, ModEnchantmentKeys.SNIPE, ModEnchantmentKeys.RECOIL, ModEnchantmentKeys.RICOCHET, ModEnchantmentKeys.EAGLES_EYE, ModEnchantmentKeys.BUBBLE_PRESERVATION
        );
    }
}