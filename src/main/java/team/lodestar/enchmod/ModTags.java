package team.lodestar.enchmod;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;

public class ModTags {

    public class DamageTypeTags {

        public static final TagKey<DamageType> IS_CONTACT_DAMAGE = tag("is_contact_damage");

        private static TagKey<DamageType> modTag(String path) {
            return ModTags.modTag(Registries.DAMAGE_TYPE, path);
        }

        public static TagKey<DamageType> tag(String path) {
            return ModTags.tag(Registries.DAMAGE_TYPE, path);
        }
    }

    private static <T> TagKey<T> modTag(ResourceKey<Registry<T>> registry, String path) {
        return TagKey.create(registry, ResourceLocation.parse(path));
    }
    private static <T> TagKey<T> tag(ResourceKey<Registry<T>> registry, String path) {
        return TagKey.create(registry, EnchMod.path(path));
    }
}
