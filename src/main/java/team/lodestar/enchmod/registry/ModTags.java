package team.lodestar.enchmod.registry;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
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

        public static final TagKey<Item> ENCHANTMENT_HOLDER = tag("enchantment_holder");

        public static final TagKey<Item> AFFECTED_BY_DRAW_SPEED = tag("affected_by_draw_speed");

        public static final TagKey<Item> MELEE_ENCHANTABLE = vanilla("enchantable/melee");
        public static final TagKey<Item> RANGED_ENCHANTABLE = vanilla("enchantable/ranged");
        public static final TagKey<Item> WEAPON_ENCHANTABLE = vanilla("enchantable/weapon");

        public static final TagKey<Item> SHIELD_ENCHANTABLE = vanilla("enchantable/shield");
        public static final TagKey<Item> AXE_ENCHANTABLE = vanilla("enchantable/axe");
        public static final TagKey<Item> KNIFE_ENCHANTABLE = vanilla("enchantable/knife");

        public static final TagKey<Item> FD_KNIVES = tag("farmersdelight:tools/knives");
        public static final TagKey<Item> C_KNIVES = tag("c:tools/knives");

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
        public static final TagKey<DamageType> TRIGGERS_FIRE_ASPECT = tag("triggers_fire_aspect");

        public static TagKey<DamageType> tag(String path) {
            return ModTags.tag(Registries.DAMAGE_TYPE, path);
        }
    }

    public static class EntityTypeTags {

        public static final TagKey<EntityType<?>> TRIGGERS_SOUL_EATER = tag("triggers_soul_eater");

        public static TagKey<EntityType<?>> tag(String path) {
            return ModTags.tag(Registries.ENTITY_TYPE, path);
        }
    }

    public static class EnchantmentValueComponentTypeTags {

        public static final TagKey<DataComponentType<?>> HAS_TOOLTIP_DISPLAY = tag("has_tooltip_display");

        public static TagKey<DataComponentType<?>> tag(String path) {
            return ModTags.tag(Registries.ENCHANTMENT_EFFECT_COMPONENT_TYPE, path);
        }
    }

    private static <T> TagKey<T> tag(ResourceKey<Registry<T>> registry, String path) {
        if (path.contains(":")) {
            return TagKey.create(registry, ResourceLocation.parse(path));
        }
        return TagKey.create(registry, EnchMod.path(path));
    }
}
