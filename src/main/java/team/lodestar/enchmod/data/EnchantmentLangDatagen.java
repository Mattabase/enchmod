package team.lodestar.enchmod.data;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;
import team.lodestar.enchmod.EnchMod;

public class EnchantmentLangDatagen extends LanguageProvider {

    public EnchantmentLangDatagen(PackOutput gen) {
        super(gen, EnchMod.MOD_ID, "en_us");
    }

    @Override
    protected void addTranslations() {
        add("enchmod.container.enchant.upgrade", "Adds Enchantment Capacity and Durability");

        add("enchmod.container.enchant.reroll", "Stocks new Enchantments to pick from");
        add("enchmod.container.enchant.reroll.bookshelves", "Bookshelves Stock More");

        add("enchantment.minecraft.protection", "Contact Protection");
        add("enchantment.minecraft.protection.desc", "Reduces damage from physical attacks.");
        add("enchantment.minecraft.protection.subtext", "Endure punches & strikes");

        add("enchantment.minecraft.bane_of_arthropods", "Arthropods");
        add("enchantment.minecraft.bane_of_arthropods.desc", "Kills spawn friendly silverfishes :)");
        add("enchantment.minecraft.bane_of_arthropods.subtext", "Bugs.");

        add("enchantment.minecraft.impaling.desc", "Increases damage to wet targets.");
        add("enchantment.minecraft.impaling.subtext", "Bugs");

        add("enchantment.minecraft.efficiency.subtext", "Swiftier Swinging");
    }
}