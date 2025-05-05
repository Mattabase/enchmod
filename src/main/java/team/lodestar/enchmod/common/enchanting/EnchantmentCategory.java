package team.lodestar.enchmod.common.enchanting;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.resources.*;
import net.minecraft.tags.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import team.lodestar.enchmod.core.listeners.*;

import java.util.*;

public record EnchantmentCategory(ResourceLocation id, List<TagKey<Item>> tags) {

    public static final Codec<EnchantmentCategory> CODEC = ResourceLocation.CODEC.xmap(
            EnchantmentCategoryDataReloadListener.CATEGORY_DATA::get,
            EnchantmentCategory::id
    );

    public static final Codec<EnchantmentCategory> DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("id").forGetter(EnchantmentCategory::id),
            TagKey.codec(Registries.ITEM).listOf().fieldOf("tags").forGetter(EnchantmentCategory::tags)
    ).apply(instance, EnchantmentCategory::new));


    public static ArrayList<EnchantmentCategory> getCategories(EnchantmentBrick brick) {
        return getCategories(brick.enchantment().value());
    }

    public static ArrayList<EnchantmentCategory> getCategories(Enchantment enchantment) {
        ArrayList<EnchantmentCategory> list = new ArrayList<>();
        for (ResourceLocation order : EnchantmentCategoryDataReloadListener.CATEGORY_ORDER) {
            EnchantmentCategory category = EnchantmentCategoryDataReloadListener.CATEGORY_DATA.get(order);
            if (category == null) {
                continue;
            }
            if (category.isValid(enchantment)) {
                list.add(category);
            }
        }
        return list;
    }

    public boolean isValid(ItemStack stack) {
        return tags.stream().anyMatch(stack::is);
    }

    public boolean isValid(Enchantment enchantment) {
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