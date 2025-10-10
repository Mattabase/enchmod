package team.lodestar.enchmod.registry.enchant;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import team.lodestar.enchmod.EnchMod;

public class ModEnchantmentKeys {

    //Tool
    public static final ResourceKey<Enchantment> BUBBLE_PRESERVATION = keyOf("bubble_preservation");
    public static final ResourceKey<Enchantment> WIND_UP = keyOf("wind_up");

    //Armor
    public static final ResourceKey<Enchantment> REACH = keyOf("reach");
    public static final ResourceKey<Enchantment> IRON_STANCE = keyOf("iron_stance");
    public static final ResourceKey<Enchantment> QUICK_EATER = keyOf("quick_eater");
    public static final ResourceKey<Enchantment> STEALTH = keyOf("stealth");
    public static final ResourceKey<Enchantment> SHRINK = keyOf("shrink");
    public static final ResourceKey<Enchantment> PETRIFYING_GAZE = keyOf("petrifying_gaze");

    //Weapons
    public static final ResourceKey<Enchantment> FRENZY = keyOf("frenzy");
    public static final ResourceKey<Enchantment> SOUL_EATER = keyOf("soul_eater");
    public static final ResourceKey<Enchantment> FORWARD_STRIKE = keyOf("forward_strike");
    public static final ResourceKey<Enchantment> GRUDGE = keyOf("grudge");
    public static final ResourceKey<Enchantment> SKULL_BREAKER = keyOf("skull_breaker");
    public static final ResourceKey<Enchantment> SUPLEX = keyOf("suplex");
    public static final ResourceKey<Enchantment> SPIN_ATTACK = keyOf("spin_attack");

    //Ranged
    public static final ResourceKey<Enchantment> ARROW_PRESERVATION = keyOf("arrow_preservation");
    public static final ResourceKey<Enchantment> NAILING = keyOf("nailing");
    public static final ResourceKey<Enchantment> EAGLES_EYE = keyOf("eagles_eye");
    public static final ResourceKey<Enchantment> RECOIL = keyOf("recoil");
    public static final ResourceKey<Enchantment> RICOCHET = keyOf("ricochet");
    public static final ResourceKey<Enchantment> GROWTH = keyOf("growth");

    //Shields
    public static final ResourceKey<Enchantment> TEMPEST = keyOf("tempest");

    static ResourceKey<Enchantment> keyOf(String id) {
        return ResourceKey.create(Registries.ENCHANTMENT, EnchMod.path(id));
    }

    //TODO: move this to lodestone, there's a duplicate in malum
    public static int getEnchantmentLevel(Level level, ResourceKey<Enchantment> key, ItemStack stack) {
        HolderGetter<Enchantment> enchantmentLookup = level.registryAccess().asGetterLookup().lookupOrThrow(Registries.ENCHANTMENT);
        return stack.getEnchantmentLevel(enchantmentLookup.getOrThrow(key));
    }
    public static boolean hasEnchantment(Level level, ResourceKey<Enchantment> key, ItemStack stack) {
        return getEnchantmentLevel(level, key, stack) > 0;
    }
}