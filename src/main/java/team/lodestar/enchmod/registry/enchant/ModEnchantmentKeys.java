package team.lodestar.enchmod.registry.enchant;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.lodestone.modules.toolkit.enchanting.LodestoneEnchantmentDataHelper;

import java.util.ArrayList;

public class ModEnchantmentKeys {

    public static final ArrayList<ResourceKey<Enchantment>> ENCHANTMENTS = new ArrayList<>();

    //Aspect
    public static final ResourceKey<Enchantment> FROST_ASPECT = keyOf("frost_aspect");
    public static final ResourceKey<Enchantment> FLUX_ASPECT = keyOf("flux_aspect");

    //Tool
    public static final ResourceKey<Enchantment> INSIGHT = keyOf("insight");
    public static final ResourceKey<Enchantment> WIND_UP = keyOf("wind_up");
    public static final ResourceKey<Enchantment> BUBBLE_PRESERVATION = keyOf("bubble_preservation");

    public static final ResourceKey<Enchantment> VOIDING_CURSE = keyOf("voiding_curse");

    //Fishing Rod
    public static final ResourceKey<Enchantment> PULL_HOOK = keyOf("pull_hook");
    public static final ResourceKey<Enchantment> INK_SNARE = keyOf("ink_snare");
    public static final ResourceKey<Enchantment> TWIN_CATCH = keyOf("twin_catch");
    public static final ResourceKey<Enchantment> HOOK_EFFICIENCY = keyOf("hook_efficiency");

    //Armor
    public static final ResourceKey<Enchantment> SHRINK = keyOf("shrink");
    public static final ResourceKey<Enchantment> IRON_STANCE = keyOf("iron_stance");
    public static final ResourceKey<Enchantment> COUNTER_PULSE = keyOf("counter_pulse");

    public static final ResourceKey<Enchantment> GLASS_CURSE = keyOf("glass_curse");

    //Helmet
    public static final ResourceKey<Enchantment> QUICK_EATER = keyOf("quick_eater");
    public static final ResourceKey<Enchantment> PETRIFYING_GAZE = keyOf("petrifying_gaze");

    //Chestplate
    public static final ResourceKey<Enchantment> REACH = keyOf("reach");
    public static final ResourceKey<Enchantment> HEALING_AURA = keyOf("healing_aura");
    public static final ResourceKey<Enchantment> SAFETY_SHELL = keyOf("safety_shell");
    public static final ResourceKey<Enchantment> MAGIC_BARRIER = keyOf("magic_barrier");

    //Leggings
    public static final ResourceKey<Enchantment> STEALTH = keyOf("stealth");
    public static final ResourceKey<Enchantment> MEDITATION = keyOf("meditation");

    //Boots
    public static final ResourceKey<Enchantment> MARATHON = keyOf("marathon");
    public static final ResourceKey<Enchantment> HITCHHIKER = keyOf("hitchhiker");
    public static final ResourceKey<Enchantment> HEAD_STOMPER = keyOf("head_stomper");

    public static final ResourceKey<Enchantment> FRAILTY_CURSE = keyOf("frailty_curse");

    //Shields
    public static final ResourceKey<Enchantment> TAUNT = keyOf("taunt");
    public static final ResourceKey<Enchantment> TEMPEST = keyOf("tempest");
    public static final ResourceKey<Enchantment> SHIELD_BASH = keyOf("shield_bash");

    //Axes
    public static final ResourceKey<Enchantment> WEIGHTED = keyOf("weighted");
    public static final ResourceKey<Enchantment> RIPPER = keyOf("ripper");

    //Axes & Swords
    public static final ResourceKey<Enchantment> WEIGHT_CURSE = keyOf("weight_curse");

    //Axes & Maces
    public static final ResourceKey<Enchantment> SUPLEX = keyOf("suplex");
    public static final ResourceKey<Enchantment> SHOCKWAVE = keyOf("shockwave");
    public static final ResourceKey<Enchantment> SOUL_RUPTURE = keyOf("soul_rupture");
    public static final ResourceKey<Enchantment> SKULL_BREAKER = keyOf("skull_breaker");

    //Maces
    public static final ResourceKey<Enchantment> METEOR = keyOf("meteor");
    public static final ResourceKey<Enchantment> LIGHT_ALLOY = keyOf("light_alloy");

    //Maces & Tridents & Knives
    public static final ResourceKey<Enchantment> DULLNESS_CURSE = keyOf("dullness_curse");

    //Swords
    public static final ResourceKey<Enchantment> CUTTHROAT = keyOf("cutthroat");
    public static final ResourceKey<Enchantment> LONGSWORD = keyOf("longsword");
    public static final ResourceKey<Enchantment> WHIRLWIND = keyOf("whirlwind");
    public static final ResourceKey<Enchantment> SMOKE_BOMB = keyOf("smoke_bomb");
    public static final ResourceKey<Enchantment> SOMERSAULT = keyOf("somersault");
    public static final ResourceKey<Enchantment> COUNTER_ATTACK = keyOf("counter_attack");

    //Swords & Tridents
    public static final ResourceKey<Enchantment> PIROUETTE = keyOf("pirouette");
    public static final ResourceKey<Enchantment> FORWARD_STRIKE = keyOf("forward_strike");

    //Tridents
    public static final ResourceKey<Enchantment> POP_POP = keyOf("pop_pop");
    public static final ResourceKey<Enchantment> BUBBLE_TRAIL = keyOf("bubble_trail");

    //Melee Weapons
    public static final ResourceKey<Enchantment> RAGE = keyOf("rage");
    public static final ResourceKey<Enchantment> PERIL = keyOf("peril");

    //Tridents & Bows
    public static final ResourceKey<Enchantment> GROWTH = keyOf("growth");

    //Tridents & Bows & Crossbows
    public static final ResourceKey<Enchantment> RICOCHET = keyOf("ricochet");
    public static final ResourceKey<Enchantment> PULL_HOP = keyOf("pull_hop");

    //Bows
    public static final ResourceKey<Enchantment> HIPSTER = keyOf("hipster");
    public static final ResourceKey<Enchantment> BULLSEYE = keyOf("bullseye");
    public static final ResourceKey<Enchantment> EAGLES_EYE = keyOf("eagles_eye");
    public static final ResourceKey<Enchantment> SPLINTERING = keyOf("splintering");

    //Crossbows
    public static final ResourceKey<Enchantment> NAILING = keyOf("nailing");
    public static final ResourceKey<Enchantment> CHAIN_SHOT = keyOf("chain_shot");

    //Bows & Crossbows
    public static final ResourceKey<Enchantment> RECOIL = keyOf("recoil");
    public static final ResourceKey<Enchantment> ACID_RAIN = keyOf("acid_rain");
    public static final ResourceKey<Enchantment> HEAVY_SHOT = keyOf("heavy_shot");
    public static final ResourceKey<Enchantment> BOMB_ARROWS = keyOf("bomb_arrows");
    public static final ResourceKey<Enchantment> BUBBLE_ARROWS = keyOf("bubble_arrows");
    public static final ResourceKey<Enchantment> ARROW_PRESERVATION = keyOf("arrow_preservation");

    public static final ResourceKey<Enchantment> TREMOR_CURSE = keyOf("tremor_curse");
    public static final ResourceKey<Enchantment> STIFFNESS_CURSE = keyOf("stiffness_curse");

    //All Weapons
    public static final ResourceKey<Enchantment> FRENZY = keyOf("frenzy");
    public static final ResourceKey<Enchantment> SOUL_EATER = keyOf("soul_eater");


    static ResourceKey<Enchantment> keyOf(String id) {
        ResourceKey<Enchantment> key = ResourceKey.create(Registries.ENCHANTMENT, EnchMod.path(id));
        ENCHANTMENTS.add(key);
        return key;
    }

    public static boolean hasEnchantment(Level level, ResourceKey<Enchantment> key, ItemStack stack) {
        return LodestoneEnchantmentDataHelper.getEnchantmentLevel(level, key, stack) > 0;
    }
}