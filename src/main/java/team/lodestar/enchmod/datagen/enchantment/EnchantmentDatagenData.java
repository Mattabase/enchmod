package team.lodestar.enchmod.datagen.enchantment;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import team.lodestar.enchmod.datagen.EnchantmentLangDatagen;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentKeys;
import team.lodestar.lodestone.helpers.DataHelper;

import java.util.ArrayList;

public class EnchantmentDatagenData {

    public static final ArrayList<LangData> DATA = new ArrayList<>();

    static {
        //Tool
        addEnchantmentKeys(ModEnchantmentKeys.WIND_UP,
                "An unused item winds up over time. On wind up completion, the item empowers.",
                "Unused gear is empowered.");
        addEnchantmentKeys(ModEnchantmentKeys.BUBBLE_PRESERVATION,
                "Block and mob drops are preserved in floating bubbles.",
                "Keeps your drops safe.");

        //Armor
        addEnchantmentKeys(ModEnchantmentKeys.SHRINK,
                "Shrink in scale.",
                "You're tiny!");
        addEnchantmentKeys(ModEnchantmentKeys.STEALTH,
                "Enemy aggression range is hindered.",
                "Shadows conceal you.");

        //Helmet
        addEnchantmentKeys(ModEnchantmentKeys.QUICK_EATER,
                "Food eating is accelerated",
                "Consume.");
        addEnchantmentKeys(ModEnchantmentKeys.PETRIFYING_GAZE,
                "Enemies caught by your eyes are slowed for a short time.",
                "Your stare instills fear.");

        //Chestplate
        addEnchantmentKeys(ModEnchantmentKeys.REACH,
                "Increases block reach.",
                "Your hands reach further.");
        addEnchantmentKeys(ModEnchantmentKeys.IRON_STANCE,
                "Knockback taken is reduced.",
                "Stand your ground.");

        //Leggings

        //Boots
        addEnchantmentKeys(ModEnchantmentKeys.MARATHON,
                "Sprinting gradually accelerates, jumping or halting undoes the benefit.",
                "Accelerate as you sprint.");
        addEnchantmentKeys(ModEnchantmentKeys.HEAD_STOMPER,
                "Falling on a mob causes you to jump, dealing damage and knockback in the process.",
                "Improvised parkour.");

        //Shields
        addEnchantmentKeys(ModEnchantmentKeys.TEMPEST,
                "While shielding, being attacked forms a wind blast that knocks away nearby mobs.",
                "Retaliate with a powerful wind.");

        //Axes & Maces
        addEnchantmentKeys(ModEnchantmentKeys.SUPLEX,
                "Hitting enemies applies knockback based on your motion. This knockback force rotates proportionally to your camera movement for a short while after.",
                "Controlled knockback");
        addEnchantmentKeys(ModEnchantmentKeys.SHOCKWAVE,
                "Critical hits create a powerful wave that launches enemies up and away.",
                "Shatter the earth.");
        addEnchantmentKeys(ModEnchantmentKeys.SKULL_BREAKER,
                "Critical strikes stun the struck target.",
                "Cripple them.");

        //Maces
        addEnchantmentKeys(ModEnchantmentKeys.LIGHT_ALLOY,
                "Increases attack speed at the cost of damage.",
                "Fudging the numbers.");

        //Swords
        addEnchantmentKeys(ModEnchantmentKeys.CUTTHROAT,
                "Increases attack speed at the cost of attack reach and sweep radius.",
                "Stab, Shank, Skewer.");
        addEnchantmentKeys(ModEnchantmentKeys.LONGSWORD,
                "Increases attack reach and sweep radius at the cost of attack speed.",
                "A most trusted blade.");
        addEnchantmentKeys(ModEnchantmentKeys.SPIN_ATTACK,
                "Every third consecutive attack becomes a radial spin attack, attacking all nearby enemies with increased damage",
                "Whirlwind.");
        addEnchantmentKeys(ModEnchantmentKeys.FORWARD_STRIKE,
                "Replaces Sweeping Attacks with a Forward Jab, striking targets behind the struck foe.",
                "Jab, not sweep.");

        //All Weapons
        addEnchantmentKeys(ModEnchantmentKeys.FRENZY,
                "Attacks grant a burst of movement speed. Enables Critical Strikes when Sprinting",
                "Feel the flow of combat.");
        addEnchantmentKeys(ModEnchantmentKeys.SOUL_EATER,
                "Slaying undead enemies recovers health and hunger.",
                "Consume and incorporate.");

        //Melee Weapons
        addEnchantmentKeys(ModEnchantmentKeys.RAGE,
                "Kills increase damage dealt.",
                "Berserk.");

        // Ranged
        addEnchantmentKeys(ModEnchantmentKeys.RECOIL,
                "Flings the holder in the opposite direction of the shot.",
                "Throw your weight around.");
        addEnchantmentKeys(ModEnchantmentKeys.GROWTH,
                "Damage scales with distance.",
                "Your arrows strike like meteors.");
        addEnchantmentKeys(ModEnchantmentKeys.NAILING,
                "Fired Arrows are longer and bulkier, dealing more damage and carrying hit target with them. Pin enemies to walls for a brief stun.",
                "Arrows pin mobs.");
        addEnchantmentKeys(ModEnchantmentKeys.RICOCHET,
                "Fired arrows from bows and crossbows bounce.",
                "Empowering bounces!");
        addEnchantmentKeys(ModEnchantmentKeys.ACID_RAIN,
                "Fired arrows leave behind a trailing puddle of short-lived acid puddles.",
                "Snail trail.");
        addEnchantmentKeys(ModEnchantmentKeys.HEAVY_SHOT,
                "Fired arrows are significantly heavier and deal more damage. Reduces bow draw speed",
                "Greater Weight, Greater Damage");
        addEnchantmentKeys(ModEnchantmentKeys.EAGLES_EYE,
                "Fired arrows have less gravity.",
                "Your arrows feel lighter.");
        addEnchantmentKeys(ModEnchantmentKeys.BOMB_ARROWS,
                "Fired arrows carry an explosive charge.",
                "Tick Tock.");
        addEnchantmentKeys(ModEnchantmentKeys.BUBBLE_ARROWS,
                "Fired arrows create bubbles when embedded into ground. Bubbles home in on nearby targets and deal chip damage.",
                "Soft and Wet.");
        addEnchantmentKeys(ModEnchantmentKeys.ARROW_PRESERVATION,
                "Arrows that hit a mob are returned to you.",
                "Keep the quiver full.");
    }

    public static void addEnchantmentKeys(ResourceKey<Enchantment> key, String description, String subtext) {
        DATA.add(new LangData(key, description, subtext));
    }

    public record LangData(ResourceKey<Enchantment> key, String description, String subtext) {
        public void addKeys(EnchantmentLangDatagen langDatagen) {
            String id = key.location().getPath();
            String base = "enchantment.enchmod." + id;
            var name = DataHelper.toTitleCase(id, "_");
            langDatagen.add(base, name);
            langDatagen.add(base + ".desc", description);
            langDatagen.add(base + ".subtext", subtext);
        }
    }
}