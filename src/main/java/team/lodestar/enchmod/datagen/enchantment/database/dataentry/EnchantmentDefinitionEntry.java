package team.lodestar.enchmod.datagen.enchantment.database.dataentry;

import com.google.gson.JsonObject;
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
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;
import team.lodestar.enchmod.datagen.EnchmodLangDatagen;
import team.lodestar.enchmod.datagen.enchantment.EnchantmentEverythingDatagen;
import team.lodestar.enchmod.datagen.tag.EnchModItemTagDatagen;
import team.lodestar.enchmod.datagen.tag.EnchmodEnchantmentTagDatagen;
import team.lodestar.lodestone.helpers.DataHelper;

import java.util.ArrayList;
import java.util.List;

public class EnchantmentDefinitionEntry extends WaywardDatagenDatabaseEntry {
    private final Either<ResourceKey<Enchantment>, ResourceLocation> key;
    private final EnchantmentBrick.BrickShape shape;
    private final int maxLevel;
    private String texture;
    private String name;
    private String description;
    private String subtext;

    private OptionalBoolean treasureStatus = OptionalBoolean.empty();
    private boolean curseStatus = false;

    private final List<TagKey<Item>> validItems = new ArrayList<>();
    private final List<TagKey<Item>> invalidItems = new ArrayList<>();

    public EnchantmentDefinitionEntry(ResourceKey<Enchantment> key, EnchantmentBrick.BrickShape shape, int maxLevel) {
        super(key.location());
        this.key = Either.left(key);
        this.shape = shape;
        this.maxLevel = maxLevel;
    }

    public EnchantmentDefinitionEntry(ResourceLocation key, EnchantmentBrick.BrickShape shape, int maxLevel) {
        super(key);
        this.key = Either.right(key);
        this.shape = shape;
        this.maxLevel = maxLevel;
    }

    public int getMaxLevel() {
        return maxLevel;
    }

    public EnchantmentDefinitionEntry changedTexture(String texture) {
        this.texture = texture;
        return this;
    }

    public EnchantmentDefinitionEntry changedName(String name) {
        this.name = name;
        return this;
    }

    public EnchantmentDefinitionEntry description(String description) {
        this.description = description;
        return this;
    }

    public EnchantmentDefinitionEntry subtext(String subtext) {
        this.subtext = subtext;
        return this;
    }

    public EnchantmentDefinitionEntry removeExistingTreasureStatus() {
        this.treasureStatus = OptionalBoolean.of(false);
        return this;
    }

    public EnchantmentDefinitionEntry addTreasureStatus() {
        this.treasureStatus = OptionalBoolean.of(true);
        return this;
    }

    public EnchantmentDefinitionEntry addCurseStatus() {
        this.curseStatus = true;
        return this;
    }

    @SafeVarargs
    public final EnchantmentDefinitionEntry validItems(TagKey<Item>... tags) {
        validItems.addAll(List.of(tags));
        return this;
    }

    @SafeVarargs
    public final EnchantmentDefinitionEntry invalidItems(TagKey<Item>... tags) {
        invalidItems.addAll(List.of(tags));
        return this;
    }

    public ResourceLocation getKey() {
        return key.map(ResourceKey::location, r -> r);
    }

    @Override
    public void addLang(EnchmodLangDatagen langDatagen) {
        var key = getKey();
        var modId = key.getNamespace();
        var id = key.getPath();
        var langKey = "enchantment." + modId + "." + id;
        var enchantmentName = name != null ? name : fixName(DataHelper.toTitleCase(id, "_"));
        langDatagen.add(langKey, enchantmentName);
        langDatagen.add(langKey + ".desc", description);
        langDatagen.add(langKey + ".subtext", subtext);
    }

    public String getDataLocation() {
        return "enchmod_data/enchant";
    }
    @Override
    public JsonObject build(EnchantmentEverythingDatagen datagen) {
        JsonObject object = new JsonObject();
        var location = getKey();
        object.addProperty("enchantment", location.toString());
        object.addProperty("shape", shape.getSerializedName());
        object.addProperty("texture", datagen.getBrickTextureLocation(texture != null ? texture : location.getPath(), curseStatus));
        return object;
    }

    private String fixName(String name) {
        if (curseStatus) {
            name = "Curse of " + name.replace(" Curse", "");
        }
        return name;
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
                } else {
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
            if (curseStatus) {
                datagen.enchantmentTag(EnchantmentTags.CURSE).add(k);
            }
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
            if (k.location().getNamespace().equals(EnchMod.MODID)) {
                datagen.enchantmentTag(EnchantmentTags.NON_TREASURE).add(k);
            }
        });
    }
}
