package team.lodestar.enchmod.datagen.tag;

import net.minecraft.core.HolderLookup.*;
import net.minecraft.data.*;
import net.minecraft.data.tags.*;
import net.minecraft.tags.*;
import net.neoforged.neoforge.common.data.*;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentKeys;

import java.util.concurrent.CompletableFuture;

public class EnchantmentTagDatagen extends EnchantmentTagsProvider {

    public EnchantmentTagDatagen(PackOutput pOutput, CompletableFuture<Provider> pProvider, ExistingFileHelper existingFileHelper) {
        super(pOutput, pProvider, EnchMod.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(Provider pProvider) {
        tag(EnchantmentTags.NON_TREASURE).add(
                ModEnchantmentKeys.BUBBLE_PRESERVATION, ModEnchantmentKeys.WIND_UP,
                ModEnchantmentKeys.REACH, ModEnchantmentKeys.IRON_STANCE, ModEnchantmentKeys.QUICK_EATER, ModEnchantmentKeys.STEALTH, ModEnchantmentKeys.SHRINK, ModEnchantmentKeys.PETRIFYING_GAZE,
                ModEnchantmentKeys.FRENZY, ModEnchantmentKeys.SOUL_EATER, ModEnchantmentKeys.FORWARD_STRIKE, ModEnchantmentKeys.GRUDGE, ModEnchantmentKeys.SKULL_BREAKER, ModEnchantmentKeys.SUPLEX, ModEnchantmentKeys.SPIN_ATTACK,
                ModEnchantmentKeys.ARROW_PRESERVATION, ModEnchantmentKeys.NAILING, ModEnchantmentKeys.EAGLES_EYE, ModEnchantmentKeys.RECOIL, ModEnchantmentKeys.RICOCHET, ModEnchantmentKeys.GROWTH, ModEnchantmentKeys.TEMPEST
        );
        tag(EnchantmentTags.IN_ENCHANTING_TABLE).add(
                ModEnchantmentKeys.BUBBLE_PRESERVATION, ModEnchantmentKeys.WIND_UP,
                ModEnchantmentKeys.REACH, ModEnchantmentKeys.IRON_STANCE, ModEnchantmentKeys.QUICK_EATER, ModEnchantmentKeys.STEALTH, ModEnchantmentKeys.SHRINK, ModEnchantmentKeys.PETRIFYING_GAZE,
                ModEnchantmentKeys.FRENZY, ModEnchantmentKeys.SOUL_EATER, ModEnchantmentKeys.FORWARD_STRIKE, ModEnchantmentKeys.GRUDGE, ModEnchantmentKeys.SKULL_BREAKER, ModEnchantmentKeys.SUPLEX, ModEnchantmentKeys.SPIN_ATTACK,
                ModEnchantmentKeys.ARROW_PRESERVATION, ModEnchantmentKeys.NAILING, ModEnchantmentKeys.EAGLES_EYE, ModEnchantmentKeys.RECOIL, ModEnchantmentKeys.RICOCHET, ModEnchantmentKeys.GROWTH, ModEnchantmentKeys.TEMPEST
        );
    }
}