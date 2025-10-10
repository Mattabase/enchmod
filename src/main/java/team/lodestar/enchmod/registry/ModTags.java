package team.lodestar.enchmod.registry;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import team.lodestar.enchmod.EnchMod;

public class ModTags {

    public static class ItemTags {

        public static final TagKey<Item> ENCHANTMENT_HOLDER = tag("enchantment_holder");

        public static final TagKey<Item> BUBBLE_PRESERVATION_ENCHANTABLE = tag("enchantable/bubble_preservation");
        public static final TagKey<Item> WIND_UP_ENCHANTABLE = tag("enchantable/wind_up");

        public static final TagKey<Item> REACH_ENCHANTABLE = tag("enchantable/reach");
        public static final TagKey<Item> IRON_STANCE_ENCHANTABLE = tag("enchantable/iron_stance");
        public static final TagKey<Item> QUICK_EATER_ENCHANTABLE = tag("enchantable/quick_eater");
        public static final TagKey<Item> STEALTH_ENCHANTABLE = tag("enchantable/stealth");
        public static final TagKey<Item> SHRINK_ENCHANTABLE = tag("enchantable/shrink");
        public static final TagKey<Item> PETRIFYING_GAZE_ENCHANTABLE = tag("enchantable/petrifying_gaze");

        public static final TagKey<Item> FRENZY_ENCHANTABLE = tag("enchantable/frenzy");
        public static final TagKey<Item> SOUL_EATER_ENCHANTABLE = tag("enchantable/soul_eater");
        public static final TagKey<Item> FORWARD_STRIKE_ENCHANTABLE = tag("enchantable/forward_strike");
        public static final TagKey<Item> GRUDGE_ENCHANTABLE = tag("enchantable/grudge");
        public static final TagKey<Item> SKULL_BREAKER_ENCHANTABLE = tag("enchantable/skull_breaker");
        public static final TagKey<Item> SUPLEX_ENCHANTABLE  = tag("enchantable/suplex");
        public static final TagKey<Item> SPIN_ATTACK_ENCHANTABLE = tag("enchantable/spin_attack");

        public static final TagKey<Item> ARROW_PRESERVATION_ENCHANTABLE = tag("enchantable/arrow_preservation");
        public static final TagKey<Item> BALLISTA_ENCHANTABLE = tag("enchantable/nailing");
        public static final TagKey<Item> EAGLES_EYE_ENCHANTABLE = tag("enchantable/eagles_eye");
        public static final TagKey<Item> RECOIL_ENCHANTABLE = tag("enchantable/recoil");
        public static final TagKey<Item> RICOCHET_ENCHANTABLE = tag("enchantable/ricochet");
        public static final TagKey<Item> GROWTH_ENCHANTABLE = tag("enchantable/growth");
        public static final TagKey<Item> TEMPEST_ENCHANTABLE = tag("enchantable/tempest");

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
