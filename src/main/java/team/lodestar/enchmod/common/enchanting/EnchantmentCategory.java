package team.lodestar.enchmod.common.enchanting;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.*;
import net.minecraft.tags.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.core.listeners.*;

import java.util.*;

public record EnchantmentCategory(ResourceLocation id, List<TagKey<Item>> tags) {

    public static final ResourceLocation LEFT_BRACKET = EnchMod.path("category/bracket_left");
    public static final ResourceLocation RIGHT_BRACKET = EnchMod.path("category/bracket_right");

    public static String createCategoryLangKey(String name) {
        return "enchmod.container.enchant.category." + name;
    }

    public static final Codec<EnchantmentCategory> CODEC = ResourceLocation.CODEC.xmap(
            EnchantmentCategoryDataReloadListener.CATEGORY_DATA::get,
            EnchantmentCategory::id
    );

    public static final Codec<EnchantmentCategory> DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("id").forGetter(EnchantmentCategory::id),
            TagKey.codec(Registries.ITEM).listOf().fieldOf("tags").forGetter(EnchantmentCategory::tags)
    ).apply(instance, EnchantmentCategory::new));


    public static ArrayList<EnchantmentCategory> getCategories(Enchantment enchantment) {
        ArrayList<EnchantmentCategory> list = new ArrayList<>();
        for (ResourceLocation order : EnchantmentCategoryDataReloadListener.CATEGORY_ORDER) {
            EnchantmentCategory category = EnchantmentCategoryDataReloadListener.CATEGORY_DATA.get(order);
            if (category == null) {
                continue;
            }
            if (category.belongs(enchantment)) {
                list.add(category);
            }
        }
        return list;
    }

    public Component getCategoryName() {
        return Component.translatable(createCategoryLangKey(id.getPath()));
    }

    public boolean belongs(ItemStack stack) {
        return tags.stream().anyMatch(stack::is);
    }

    public boolean belongs(Enchantment enchantment) {
        final HolderSet<Item> supportedItems = enchantment.definition().supportedItems();
        for (Holder<Item> supportedItem : supportedItems) {
            if (tags.stream().anyMatch(supportedItem::is)) {
                return true;
            }
        }
        return false;
    }

    public ResourceLocation getTexture() {
        return id.withPrefix("category/");
    }
}