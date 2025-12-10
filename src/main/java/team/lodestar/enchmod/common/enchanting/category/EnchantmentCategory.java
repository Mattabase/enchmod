package team.lodestar.enchmod.common.enchanting.category;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.*;
import net.minecraft.tags.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.enchanting.EnchantmentBoon;
import team.lodestar.enchmod.core.listeners.*;

import java.util.*;

public record EnchantmentCategory(ResourceLocation id, ResourceLocation texture, List<TagKey<Item>> tags, List<TagKey<Item>> blacklist) {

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
            ResourceLocation.CODEC.fieldOf("texture").forGetter(EnchantmentCategory::texture),
            TagKey.codec(Registries.ITEM).listOf().fieldOf("tags").forGetter(EnchantmentCategory::tags),
            TagKey.codec(Registries.ITEM).listOf().optionalFieldOf("blacklist", Collections.emptyList()).forGetter(EnchantmentCategory::blacklist)
    ).apply(instance, EnchantmentCategory::new));

    //TODO: make this a proper stream codec
    public static final StreamCodec<ByteBuf, EnchantmentCategory> STREAM_CODEC = ByteBufCodecs.fromCodec(DIRECT_CODEC);

    public static final StreamCodec<ByteBuf, List<EnchantmentCategory>> LIST_STREAM_CODEC = STREAM_CODEC.apply(ByteBufCodecs.list());


    public static ArrayList<EnchantmentCategory> getCategories(Enchantment enchantment) {
        var categories = new ArrayList<EnchantmentCategory>();
        for (Map.Entry<ResourceLocation, EnchantmentCategory> entry : EnchantmentCategoryDataReloadListener.CATEGORY_DATA.entrySet()) {
            EnchantmentCategory category = entry.getValue();
            if (category == null) {
                continue;
            }
            if (category.belongs(enchantment)) {
                categories.add(category);
            }

        }
        return categories;
    }

    public Component getCategoryName() {
        return Component.translatable(createCategoryLangKey(id.getPath()));
    }

    public boolean belongs(ItemStack stack) {
        return tags.stream().anyMatch(stack::is);
    }

    public boolean belongs(Enchantment enchantment) {
        var supportedItems = enchantment.definition().supportedItems();
        for (Holder<Item> supportedItem : supportedItems) {
            if (blacklist.stream().anyMatch(supportedItem::is)) {
                return false;
            }
            if (tags.stream().anyMatch(supportedItem::is)) {
                return true;
            }
        }
        return false;
    }
}