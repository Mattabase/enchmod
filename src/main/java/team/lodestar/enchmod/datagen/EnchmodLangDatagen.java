package team.lodestar.enchmod.datagen;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemNameBlockItem;
import net.neoforged.neoforge.common.data.LanguageProvider;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.client.screen.enchanting.button.UpgradeButton;
import team.lodestar.enchmod.client.tooltip.enchantment.EnchantmentTooltipHelper;
import team.lodestar.enchmod.client.tooltip.enchantment.EnchantmentTooltipHelper.DisplayType;
import team.lodestar.enchmod.common.enchanting.category.EnchantmentCategory;
import team.lodestar.enchmod.datagen.enchantment.EnchantmentDatagenSystemCommons;
import team.lodestar.enchmod.datagen.enchantment.database.dataentry.display.EnchantmentDefinitionReaderJsonBody;
import team.lodestar.enchmod.registry.*;
import team.lodestar.lodestone.helpers.DataHelper;

import java.util.HashSet;

public class EnchmodLangDatagen extends LanguageProvider {

    public EnchmodLangDatagen(PackOutput gen) {
        super(gen, EnchMod.MODID, "en_us");
    }

    @Override
    protected void addTranslations() {
        var items = new HashSet<>(ModItems.ITEMS.getEntries());
        var sounds = new HashSet<>(ModSoundEvents.SOUNDS.getEntries());
        var effects = new HashSet<>(ModMobEffectTypes.EFFECT_TYPES.getEntries());
        var attributes = new HashSet<>(ModAttributeTypes.ATTRIBUTES.getEntries());
        var entities = new HashSet<>(ModEntityTypes.ENTITY_TYPES.getEntries());

        DataHelper.takeAll(items, i -> i.get() instanceof BlockItem && !(i.get() instanceof ItemNameBlockItem));
        items.forEach(i -> {
            String name = i.get().getDescriptionId().replaceFirst("item\\.enchmod\\.", "");
            name = DataHelper.toTitleCase(name, "_");
            add(i.get().getDescriptionId(), name);
        });

        sounds.forEach(s -> {
            String name = correctSoundName(s.getId().getPath()).replaceAll("_", " ");
            name = name.substring(0, 1).toUpperCase() + name.substring(1);
            add(EnchMod.MODID + ".subtitle." + s.getId().getPath(), name);
        });

        effects.forEach(e -> {
            var name = DataHelper.toTitleCase(makeProperEnglish(e.getId().getPath()), "_");
            add("effect." + EnchMod.MODID + "." + e.getId().getPath(), name);
        });

        attributes.forEach(a -> {
            String name = DataHelper.toTitleCase(a.getId().getPath(), "_");
            add("attribute.name." + EnchMod.MODID + "." + BuiltInRegistries.ATTRIBUTE.getKey(a.get()).getPath(), name);
        });

        entities.forEach(e -> addEntityType(e, DataHelper.toTitleCase(BuiltInRegistries.ENTITY_TYPE.getKey(e.get()).getPath(), "_")));

        EnchantmentDatagenSystemCommons.forAllData(d -> d.addLang(this));

        add(UpgradeButton.UPGRADE, "Channel experience into your gear to enhance it:");
        add(EnchantmentTooltipHelper.MAGIC_CAPACITY, "Magic Capacity: %2$s");
        add(EnchantmentTooltipHelper.comparison(EnchantmentTooltipHelper.MAGIC_CAPACITY), "Magic Capacity: %1$s >> %2$s");

        addCategoryNames();
        addSharedValueDisplayNames();

        add("enchmod.container.enchant.reroll", "Stocks new Enchantments to pick from");
        add("enchmod.container.enchant.reroll.bookshelves", "Bookshelves Stock More");

        add("enchmod.container.empty_tome", "An Empty Book, It's Magic Spent");
    }

    public void addCategoryNames() {
        addCategoryName("axe", "Axes");
        addCategoryName("boots", "Boots");
        addCategoryName("bow", "Bows");
        addCategoryName("brush", "Brushes");
        addCategoryName("category_order", "Category Order");
        addCategoryName("chestplate", "Chestplates");
        addCategoryName("compass", "Compasses");
        addCategoryName("crossbow", "Crossbows");
        addCategoryName("elytra", "Elytras");
        addCategoryName("fishing_rod", "Fishing Rods");
        addCategoryName("helmet", "Helmets");
        addCategoryName("hoe", "Hoes");
        addCategoryName("igniter", "Igniters");
        addCategoryName("leggings", "Leggings");
        addCategoryName("mace", "Maces");
        addCategoryName("pickaxe", "Pickaxes");
        addCategoryName("scythe", "Scythes");
        addCategoryName("shears", "Shears");
        addCategoryName("shield", "Shields");
        addCategoryName("shovel", "Shovels");
        addCategoryName("sword", "Swords");
        addCategoryName("trident", "Tridents");
    }

    public void addSharedValueDisplayNames() {
    }

    private void addCategoryName(String key, String name) {
        add(EnchantmentCategory.createCategoryLangKey(key), name);
    }

    public void addModifierKey(String key, EnchantmentDefinitionReaderJsonBody.VariantEntry variantEntry) {
        var translation = variantEntry.translation();
        var langKey = EnchantmentTooltipHelper.createValueDisplayLangKey(key, variantEntry.enchantment());
        addDisplay(langKey, translation);
        addComparison(langKey, translation);
    }

    public void addModifierKey(String key, DisplayType type, String translation) {
        var langKey = EnchantmentTooltipHelper.createDisplayLangKey(type, key);
        addDisplay(langKey, translation);
        addComparison(langKey, translation);
    }

    public void addDisplay(String key, String translation) {
        add(key, translation + ": %2$s");
    }

    public void addComparison(String key, String translation) {
        add(EnchantmentTooltipHelper.comparison(key), translation + ": %1$s >> %2$s");
    }

    public String correctSoundName(String name) {
        if ((name.endsWith("_step"))) {
            return "footsteps";
        }
        if ((name.endsWith("_place"))) {
            return "block_placed";
        }
        if ((name.endsWith("_break"))) {
            return "block_broken";
        }
        if ((name.endsWith("_hit"))) {
            return "block_breaking";
        }
        return name;
    }

    public String makeProperEnglish(String name) {
        String[] replacements = new String[]{"ns_", "rs_", "ts_"};
        String properName = name;
        for (String replacement : replacements) {
            int index = properName.indexOf(replacement);
            if (index != -1) {
                properName = properName.replaceFirst("s_", "'s_");
                break;
            }
        }
        return properName;
    }
}