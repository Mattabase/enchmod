package team.lodestar.enchmod.datagen.enchantment;

import com.machinezoo.noexception.optional.OptionalBoolean;
import com.mojang.datafixers.util.Either;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.fml.ModList;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.datagen.EnchmodLangDatagen;
import team.lodestar.enchmod.datagen.tag.EnchModItemTagDatagen;
import team.lodestar.enchmod.datagen.tag.EnchmodEnchantmentTagDatagen;
import team.lodestar.lodestone.helpers.DataHelper;

import java.util.ArrayList;
import java.util.List;

public class EnchantmentDatagenDatabase {

    public static final ArrayList<EnchantmentDatagenData> DATA = new ArrayList<>();

    static {
        VanillaEnchantmentDatagenData.init();
        EnchmodEnchantmentDatagenData.init();
        CompatEnchantmentDatagenData.init();
    }

    public static EnchantmentDatagenData addEnchantmentKeys(ResourceLocation key) {
        EnchantmentDatagenData builder = new EnchantmentDatagenData(key);
        DATA.add(builder);
        return builder;
    }
    public static EnchantmentDatagenData addEnchantmentKeys(ResourceKey<Enchantment> key) {
        EnchantmentDatagenData builder = new EnchantmentDatagenData(key);
        DATA.add(builder);
        return builder;
    }

    public static class EnchantmentDatagenData {
        private final Either<ResourceKey<Enchantment>, ResourceLocation> key;
        private String name;
        private String description;
        private String subtext;

        private OptionalBoolean treasureStatus = OptionalBoolean.empty();

        private final List<TagKey<Item>> validItems = new ArrayList<>();
        private final List<TagKey<Item>> invalidItems = new ArrayList<>();

        public EnchantmentDatagenData(ResourceKey<Enchantment> key) {
            this.key = Either.left(key);
        }

        public EnchantmentDatagenData(ResourceLocation key) {
            this.key = Either.right(key);
        }

        public EnchantmentDatagenData changedName(String name) {
            this.name = name;
            return this;
        }

        public EnchantmentDatagenData description(String description) {
            this.description = description;
            return this;
        }

        public EnchantmentDatagenData subtext(String subtext) {
            this.subtext = subtext;
            return this;
        }

        public EnchantmentDatagenData removeExistingTreasureStatus() {
            this.treasureStatus = OptionalBoolean.of(false);
            return this;
        }

        public EnchantmentDatagenData addTreasureStatus() {
            this.treasureStatus = OptionalBoolean.of(true);
            return this;
        }

        @SafeVarargs
        public final EnchantmentDatagenData validItems(TagKey<Item>... tags) {
            validItems.addAll(List.of(tags));
            return this;
        }

        @SafeVarargs
        public final EnchantmentDatagenData invalidItems(TagKey<Item>... tags) {
            invalidItems.addAll(List.of(tags));
            return this;
        }

        public ResourceLocation getKey() {
            return key.map(ResourceKey::location, r -> r);
        }

        public void addLang(EnchmodLangDatagen langDatagen) {
            var key = getKey();
            var modId = key.getNamespace();
            var id = key.getPath();
            var langKey = "enchantment." + modId + "." + id;
            var enchantmentName = name != null ? name : DataHelper.toTitleCase(id, "_");
            langDatagen.add(langKey, enchantmentName);
            langDatagen.add(langKey + ".desc", description);
            langDatagen.add(langKey + ".subtext", subtext);
        }

        public void addItemTags(EnchModItemTagDatagen datagen) {
            if (validItems.isEmpty()) {
                return;
            }
            key.ifLeft(k -> {
                var tag = datagen.enchantmentTag(k);
                for (TagKey<Item> validItem : validItems) {
                    String mod = validItem.location().getNamespace();
                    if (mod.equals("minecraft") || ModList.get().isLoaded(mod)) {
                        tag.addTag(validItem);
                    }
                    else {
                        tag.addOptionalTag(validItem);
                    }
                }
                for (TagKey<Item> invalidItem : invalidItems) {
                    tag.remove(invalidItem);
                }
            });
        }

        public void addEnchantmentTags(EnchmodEnchantmentTagDatagen datagen) {
            key.ifLeft(k -> {
                if (treasureStatus.isPresent()) {
                    var status = treasureStatus.getAsBoolean();
                    if (status) {
                        datagen.enchantmentTag(EnchantmentTags.TREASURE).add(k);

                        datagen.enchantmentTag(EnchantmentTags.NON_TREASURE).remove(k);
                        datagen.enchantmentTag(EnchantmentTags.IN_ENCHANTING_TABLE).remove(k);
                    } else {
                        datagen.enchantmentTag(EnchantmentTags.NON_TREASURE).add(k);
                        datagen.enchantmentTag(EnchantmentTags.IN_ENCHANTING_TABLE).add(k);

                        datagen.enchantmentTag(EnchantmentTags.TREASURE).remove(k);
                    }
                    return;
                }
                if (k.location().getNamespace().equals(EnchMod.MOD_ID)) {
                    datagen.enchantmentTag(EnchantmentTags.NON_TREASURE).add(k);
                }
            });
        }
    }
}