package team.lodestar.enchmod.registry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentKeys;

import java.util.HashMap;

public class ModTags {

    public static class ItemTags {

        public static final HashMap<ResourceKey<Enchantment>, TagKey<Item>> ENCHANTABLE_TAGS = new HashMap<>();
        static {
            for (ResourceKey<Enchantment> enchantment : ModEnchantmentKeys.ENCHANTMENTS) {
                ENCHANTABLE_TAGS.put(enchantment, tag("enchantable/" + enchantment.location().getPath()));
            }
        }

        public static final TagKey<Item> ENCHANTMENT_HOLDER = tag("enchantment_holder");

        public static final TagKey<Item> KNOCKBACK_ENCHANTABLE = tag("enchantable/knockback");
        public static final TagKey<Item> AXE_ENCHANTABLE = tag("enchantable/axes");
        public static final TagKey<Item> RANGED_ENCHANTABLE = tag("enchantable/ranged");
        public static final TagKey<Item> SHIELD_ENCHANTABLE = tag("enchantable/shield");

        private static TagKey<Item> modTag(String path) {
            return ModTags.modTag(Registries.ITEM, path);
        }

        public static TagKey<Item> tag(String path) {
            return ModTags.tag(Registries.ITEM, path);
        }
    }

    public static class DamageTypeTags {

        public static final TagKey<DamageType> IS_CONTACT_DAMAGE = tag("is_contact_damage");

        private static TagKey<DamageType> modTag(String path) {
            return ModTags.modTag(Registries.DAMAGE_TYPE, path);
        }

        public static TagKey<DamageType> tag(String path) {
            return ModTags.tag(Registries.DAMAGE_TYPE, path);
        }
    }

    public static class EntityTypeTags {

        public static final TagKey<EntityType<?>> TRIGGERS_SOUL_EATER = modTag("triggers_soul_eater");

        private static TagKey<EntityType<?>> modTag(String path) {
            return ModTags.modTag(Registries.ENTITY_TYPE, path);
        }

        public static TagKey<EntityType<?>> tag(String path) {
            return ModTags.tag(Registries.ENTITY_TYPE, path);
        }
    }

    private static <T> TagKey<T> modTag(ResourceKey<Registry<T>> registry, String path) {
        return TagKey.create(registry, ResourceLocation.parse(path));
    }
    private static <T> TagKey<T> tag(ResourceKey<Registry<T>> registry, String path) {
        return TagKey.create(registry, EnchMod.path(path));
    }
}
