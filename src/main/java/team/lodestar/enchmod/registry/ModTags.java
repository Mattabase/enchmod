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
import net.minecraft.world.item.enchantment.Enchantments;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentKeys;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;

public class ModTags {

    public static class ItemTags {

        public static final HashMap<ResourceKey<Enchantment>, TagKey<Item>> ENCHANTABLE_TAGS = new HashMap<>();

        static {
            generateEnchantableTags(ModEnchantmentKeys.ENCHANTMENTS);
            generateEnchantableTags(
                    Enchantments.PROTECTION, Enchantments.FIRE_PROTECTION, Enchantments.FEATHER_FALLING,
                    Enchantments.BLAST_PROTECTION, Enchantments.PROJECTILE_PROTECTION, Enchantments.RESPIRATION,
                    Enchantments.AQUA_AFFINITY, Enchantments.THORNS, Enchantments.DEPTH_STRIDER,
                    Enchantments.FROST_WALKER, Enchantments.BINDING_CURSE, Enchantments.SOUL_SPEED,
                    Enchantments.SWIFT_SNEAK, Enchantments.SHARPNESS, Enchantments.SMITE,
                    Enchantments.BANE_OF_ARTHROPODS, Enchantments.KNOCKBACK, Enchantments.FIRE_ASPECT,
                    Enchantments.LOOTING, Enchantments.SWEEPING_EDGE, Enchantments.EFFICIENCY,
                    Enchantments.SILK_TOUCH, Enchantments.UNBREAKING, Enchantments.FORTUNE,
                    Enchantments.POWER, Enchantments.PUNCH, Enchantments.FLAME,
                    Enchantments.INFINITY, Enchantments.LUCK_OF_THE_SEA, Enchantments.LURE,
                    Enchantments.LOYALTY, Enchantments.IMPALING, Enchantments.RIPTIDE,
                    Enchantments.CHANNELING, Enchantments.MULTISHOT, Enchantments.QUICK_CHARGE,
                    Enchantments.PIERCING, Enchantments.DENSITY, Enchantments.BREACH,
                    Enchantments.WIND_BURST, Enchantments.MENDING, Enchantments.VANISHING_CURSE
            );
        }

        public static final TagKey<Item> SCYTHE_ENCHANTABLE = tag("malum:enchantable/scythe");
        public static final TagKey<Item> STAFF_ENCHANTABLE = tag("malum:enchantable/staff");

        public static final TagKey<Item> ENCHANTING_TABLE_ENCHANTMENT_FUEL = tag("enchanting_table_enchantment_fuel");
        public static final TagKey<Item> ENCHANTING_TABLE_CURSE_FUEL = tag("enchanting_table_curse_fuel");

        public static TagKey<Item> vanilla(String path) {
            return ModTags.tag(Registries.ITEM, "minecraft:" + path);
        }

        public static TagKey<Item> tag(String path) {
            return ModTags.tag(Registries.ITEM, path);
        }


        @SafeVarargs
        private static void generateEnchantableTags(ResourceKey<Enchantment>... enchantments) {
            generateEnchantableTags(List.of(enchantments));
        }

        private static void generateEnchantableTags(Collection<ResourceKey<Enchantment>> enchantments) {
            for (ResourceKey<Enchantment> enchantment : enchantments) {
                ENCHANTABLE_TAGS.put(enchantment, tag(enchantment.location().withPath(p -> "enchantable/" + p).toString()));
            }
        }
    }

    public static class DamageTypeTags {

        public static final TagKey<DamageType> IS_CONTACT_DAMAGE = tag("is_contact_damage");

        public static final TagKey<DamageType> TRIGGERS_ASPECTS = tag("triggers_aspects");

        public static final TagKey<DamageType> TRIGGERS_VECTOR_READING = tag("triggers_vector_reading");

        public static TagKey<DamageType> tag(String path) {
            return ModTags.tag(Registries.DAMAGE_TYPE, path);
        }
    }

    public static class EntityTypeTags {
        public static final TagKey<EntityType<?>> SENSETIVE_TO_SOUL_EATER = tag("sensetive_to_soul_eater");

        public static TagKey<EntityType<?>> tag(String path) {
            return ModTags.tag(Registries.ENTITY_TYPE, path);
        }
    }

    private static <T> TagKey<T> tag(ResourceKey<Registry<T>> registry, String path) {
        if (path.contains(":")) {
            return TagKey.create(registry, ResourceLocation.parse(path));
        }
        return TagKey.create(registry, EnchMod.path(path));
    }
}
