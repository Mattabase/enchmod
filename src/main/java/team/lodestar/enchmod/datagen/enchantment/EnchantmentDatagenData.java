package team.lodestar.enchmod.datagen.enchantment;

import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import team.lodestar.enchmod.datagen.EnchmodLangDatagen;
import team.lodestar.enchmod.datagen.tag.EnchModItemTagDatagen;
import team.lodestar.lodestone.helpers.DataHelper;

import java.util.ArrayList;
import java.util.List;

public class EnchantmentDatagenData {

    public static final ArrayList<LangDataBuilder> DATA = new ArrayList<>();

    static {
        VanillaEnchantmentDatagenData.init();
        EnchmodEnchantmentDatagenData.init();
    }

    public static LangDataBuilder addEnchantmentKeys(ResourceKey<Enchantment> key) {
        LangDataBuilder builder = new LangDataBuilder(key);
        DATA.add(builder);
        return builder;
    }

    public static class LangDataBuilder {
        private final ResourceKey<Enchantment> key;
        private String name;
        private String description;
        private String subtext;
        private final List<TagKey<Item>> itemTags = new ArrayList<>();

        public LangDataBuilder(ResourceKey<Enchantment> key) {
            this.key = key;
        }

        public LangDataBuilder name(String name) {
            this.name = name;
            return this;
        }

        public LangDataBuilder description(String description) {
            this.description = description;
            return this;
        }

        public LangDataBuilder subtext(String subtext) {
            this.subtext = subtext;
            return this;
        }

        @SafeVarargs
        public final LangDataBuilder validItems(TagKey<Item>... tags) {
            itemTags.addAll(List.of(tags));
            return this;
        }

        public void addLang(EnchmodLangDatagen langDatagen) {
            var modId = key.location().getNamespace();
            var id = key.location().getPath();
            var langKey = "enchantment." + modId + "." + id;
            var enchantmentName = name != null ? name : DataHelper.toTitleCase(id, "_");
            langDatagen.add(langKey, enchantmentName);
            langDatagen.add(langKey + ".desc", description);
            langDatagen.add(langKey + ".subtext", subtext);
        }

        public void addItemTags(EnchModItemTagDatagen itemTagDatagen) {
            if (itemTags.isEmpty()) {
                return;
            }
            itemTagDatagen.enchantmentTag(key, itemTags);
        }
    }
}