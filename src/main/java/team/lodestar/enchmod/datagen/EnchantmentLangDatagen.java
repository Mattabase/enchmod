package team.lodestar.enchmod.datagen;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.*;
import net.minecraft.data.PackOutput;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.common.data.LanguageProvider;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.client.screen.enchanting.button.UpgradeButton;
import team.lodestar.enchmod.client.tooltip.enchantment.EnchantmentTooltipHelper;
import team.lodestar.enchmod.registry.*;
import team.lodestar.lodestone.helpers.*;

import java.util.*;

import static team.lodestar.enchmod.core.listeners.EnchantmentModifierDisplayDataReloadListener.*;

public class EnchantmentLangDatagen extends LanguageProvider {

    public EnchantmentLangDatagen(PackOutput gen) {
        super(gen, EnchMod.MOD_ID, "en_us");
    }

    @Override
    protected void addTranslations() {
        var sounds = new HashSet<>(ModSoundEvents.SOUNDS.getEntries());
        var effects = new HashSet<>(ModMobEffectTypes.EFFECT_TYPES.getEntries());
        var attributes = new HashSet<>(ModAttributeTypes.ATTRIBUTES.getEntries());
        sounds.forEach(s -> {
            String name = correctSoundName(s.getId().getPath()).replaceAll("_", " ");
            name = name.substring(0, 1).toUpperCase() + name.substring(1);
            add(EnchMod.MOD_ID + ".subtitle." + s.getId().getPath(), name);
        });

        effects.forEach(e -> {
            var name = DataHelper.toTitleCase(makeProperEnglish(e.getId().getPath()), "_");
            add("effect." + EnchMod.MOD_ID + "." + e.getId().getPath(), name);
        });
        attributes.forEach(a -> {
            String name = DataHelper.toTitleCase(a.getId().getPath(), "_");
            add("attribute.name." + EnchMod.MOD_ID + "." + BuiltInRegistries.ATTRIBUTE.getKey(a.get()).getPath(), name);
        });

        add(UpgradeButton.UPGRADE, "Channel experience into your gear to enhance it:");
        add(EnchantmentTooltipHelper.MAGIC_CAPACITY, "Magic Capacity: %2$s");
        add(comparison(EnchantmentTooltipHelper.MAGIC_CAPACITY), "Magic Capacity: %1$s >> %2$s");

        //Attribute Effects
        addModifierKey(Attributes.ARMOR, "Armor");
        addModifierKey(Attributes.ARMOR_TOUGHNESS, "Armor Toughness");
        addModifierKey(Attributes.ATTACK_DAMAGE, "Attack Damage");
        addModifierKey(Attributes.ATTACK_SPEED, "Attack Speed");
        addModifierKey(Attributes.BLOCK_BREAK_SPEED, "Block Break Speed");
        addModifierKey(Attributes.BLOCK_INTERACTION_RANGE, "Block Interaction Range");
        addModifierKey(Attributes.BURNING_TIME, "Burning Time");
        addModifierKey(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, "Explosion Knockback Resistance");
        addModifierKey(Attributes.ENTITY_INTERACTION_RANGE, "Entity Interaction Range");
        addModifierKey(Attributes.FALL_DAMAGE_MULTIPLIER, "Fall Damage Multiplier");
        addModifierKey(Attributes.GRAVITY, "Gravity");
        addModifierKey(Attributes.JUMP_STRENGTH, "Jump Strength");
        addModifierKey(Attributes.KNOCKBACK_RESISTANCE, "Knockback Resistance");
        addModifierKey(Attributes.MAX_HEALTH, "Max Health");
        addModifierKey(Attributes.MINING_EFFICIENCY, "Mining Efficiency");
        addModifierKey(Attributes.MOVEMENT_SPEED, "Movement Speed");
        addModifierKey(Attributes.OXYGEN_BONUS, "Oxygen Bonus");
        addModifierKey(Attributes.SAFE_FALL_DISTANCE, "Safe Fall Distance");
        addModifierKey(Attributes.SCALE, "Scale");
        addModifierKey(Attributes.SNEAKING_SPEED, "Sneaking Speed");
        addModifierKey(Attributes.STEP_HEIGHT, "Step Height");
        addModifierKey(Attributes.SUBMERGED_MINING_SPEED, "Submerged Mining Speed");
        addModifierKey(Attributes.SWEEPING_DAMAGE_RATIO, "Sweeping Damage Ratio");
        addModifierKey(Attributes.WATER_MOVEMENT_EFFICIENCY, "Water Movement Efficiency");

        //Modded Attribute Effects
        addModifierKey(ModAttributeTypes.EATING_SPEED, "Eating Speed");
        addModifierKey(ModAttributeTypes.DETECTION_RADIUS, "Detection Radius");
        addModifierKey(ModAttributeTypes.PETRIFICATION_SLOWDOWN, "Petrification Slowdown");

        //Value Effects
        addModifierKey("damage_protection", "Protection");
        addModifierKey("damage", "Attack Damage");
        addModifierKey("smash_damage_per_fallen_block", "Density Damage Gain");
        addModifierKey("knockback", "Knockback Strength");
        addModifierKey("item_damage", "Durability");
        addModifierKey("ammo_use", "Ammo Used");
        addModifierKey("projectile_piercing", "Pierce");
        addModifierKey("projectile_spread", "Spread");
        addModifierKey("projectile_count", "Projectiles");
        addModifierKey("trident_return_acceleration", "Trident Speed");
        addModifierKey("fishing_time_reduction", "Fishing Speed");
        addModifierKey("fishing_luck_bonus", "Fishing Luck");
        addModifierKey("block_experience", "Experience Prospecting");
        addModifierKey("mob_experience", "Experience Looting");
        addModifierKey("repair_with_xp", "Mending");
        addModifierKey("crossbow_charge_time", "Crossbow Draw Speed");

        //Modded Value Effects
        addModifierKey("enchmod:recoil_force", "Recoil Force");
        addModifierKey("enchmod:wind_up_cooldown", "Effect Cooldown");
        addModifierKey("enchmod:head_stomper_base_damage", "Stomp Damage");
        addModifierKey("enchmod:head_stomper_damage_per_fallen_block", "Stomp Damage Gain");
        addModifierKey("enchmod:head_stomper_knockback_force", "Stomp Knockback Force");
        addModifierKey("enchmod:marathon_acceleration_duration", "Acceleration Duration");
        addModifierKey("enchmod:marathon_acceleration_limit", "Acceleration Limit");
        addModifierKey("enchmod:marathon_punt_damage", "Punt Damage");

        //Growth
        addModifierKey("enchmod:growth_damage_gain", "Damage Gain");
        addModifierKey("enchmod:growth_limit", "Gain Limit");
        addModifierKey("enchmod:growth_interval", "Gain Interval");
        //Bubble Arrows
        addModifierKey("enchmod:bubble_count", "Bubble Count");
        addModifierKey("enchmod:bubble_damage", "Bubble Damage");
        addModifierKey("enchmod:bubble_lifespan", "Bubble Lifespan");
        //Nailing
        addModifierKey("enchmod:carry_duration", "Carry Duration");
        addModifierKey("enchmod:pin_duration", "Pin Duration");
        //Gravity
        addModifierKey("enchmod:projectile_gravity", "Projectile Gravity");
        //Ricochet
        addModifierKey("enchmod:ricochet_count", "Ricochet Limit");
        addModifierKey("enchmod:ricochet_damage_gain", "Damage Gain");
        //Acid Rain
        addModifierKey("enchmod:droplet_limit", "Droplet Limit");
        addModifierKey("enchmod:droplet_interval", "Droplet Interval");

        //Stun
        addModifierKey("enchmod:stun_duration", "Stun Duration");
        //Rage
        addModifierKey("enchmod:rage_duration", "Rage Duration");
        addModifierKey("enchmod:rage_limit", "Rage Potency Limit");
        addModifierKey("enchmod:rage_damage", "Rage Damage");
        //Suplex
        addModifierKey("enchmod:suplex_force", "Suplex Force");
        //Wind Up
        addModifierKey("enchmod:wind_up_potency", "Effect Potency");
        addModifierKey("enchmod:wind_up_duration", "Effect Duration");
        //Shockwave
        addModifierKey("enchmod:shockwave_force", "Shockwave Force");
        addModifierKey("enchmod:upwards_force", "Upwards Force");
        //Soul Eater
        addModifierKey("enchmod:restored_health", "Health Gain");
        addModifierKey("enchmod:restored_hunger", "Hunger Gain");
        //Spin Attack
        addModifierKey("enchmod:spin_attack_size", "Spin Attack Radius");
        addModifierKey("enchmod:spin_attack_damage", "Spin Attack Damage");

        //Apply Effect
        addModifierKey("enchmod:min_effect_duration", "Minimum Duration");
        addModifierKey("enchmod:max_effect_duration", "Maximum Duration");
        addModifierKey("enchmod:effect_duration", "Effect Duration");
        addModifierKey("enchmod:min_effect_amplifier", "Minimum Potency");
        addModifierKey("enchmod:max_effect_amplifier", "Maximum Potency");
        addModifierKey("enchmod:effect_amplifier", "Effect Potency");
        //Damage Entity
        addModifierKey("enchmod:min_effect_damage", "Minimum Effect Damage");
        addModifierKey("enchmod:max_effect_damage", "Maximum Effect Damage");
        //Ignite
        addModifierKey("enchmod:ignite_duration", "Ignite Duration");


        add("enchmod.container.enchant.reroll", "Stocks new Enchantments to pick from");
        add("enchmod.container.enchant.reroll.bookshelves", "Bookshelves Stock More");

        add("enchmod.container.empty_tome", "An Empty Book, It's Magic Spent");

        // Tool
        addEnchantmentKeys("wind_up", "Wind Up",
                "An unused item winds up over time. On wind up completion, the item empowers.",
                "Unused gear is empowered.");
        addEnchantmentKeys("bubble_preservation", "Bubble Preservation",
                "Block and mob drops are preserved in floating bubbles.",
                "Keeps your drops safe.");

        // Armor
        addEnchantmentKeys("shrink", "Shrink",
                "Shrink in scale.",
                "You're tiny!");
        addEnchantmentKeys("stealth", "Stealth",
                "Enemy aggression range is hindered.",
                "Shadows conceal you.");

        // Helmet
        addEnchantmentKeys("quick_eater", "Quick Eater",
                "Food eating is accelerated",
                "Consume.");
        addEnchantmentKeys("petrifying_gaze", "Petrifying Gaze",
                "Enemies caught by your eyes are slowed for a short time.",
                "Your stare instills fear.");

        // Chestplate
        addEnchantmentKeys("reach", "Reach",
                "Increases block reach.",
                "Your hands reach further.");
        addEnchantmentKeys("iron_stance", "Iron Stance",
                "Knockback taken is reduced.",
                "Stand your ground.");

        // Leggings
        // (none)

        // Boots
        addEnchantmentKeys("marathon", "Marathon",
                "Sprinting gradually accelerates, jumping or halting undoes the benefit.",
                "Accelerate as you sprint.");
        addEnchantmentKeys("head_stomper", "Head Stomper",
                "Falling on a mob causes you to jump, dealing damage and knockback in the process.",
                "Improvised parkour.");

        // Shields
        addEnchantmentKeys("tempest", "Tempest",
                "While shielding, being attacked forms a wind blast that knocks away nearby mobs.",
                "Retaliate with a powerful wind.");

        // Weapons
        addEnchantmentKeys("frenzy", "Frenzy",
                "Attacks grant a burst of movement speed. Enables Critical Strikes when Sprinting",
                "Feel the flow of combat.");
        addEnchantmentKeys("rage", "Rage",
                "Kills increase damage dealt.",
                "Berserk.");
        addEnchantmentKeys("suplex", "Suplex",
                "Hitting enemies applies knockback based on your motion. This knockback force rotates proportionally to your camera movement for a short while after.",
                "Controlled knockback");
        addEnchantmentKeys("shockwave", "Shockwave",
                "Critical hits create a powerful wave that launches enemies up and away.",
                "Shatter the earth.");
        addEnchantmentKeys("soul_eater", "Soul Eater",
                "Slaying undead enemies recovers health and hunger.",
                "Consume and incorporate.");
        addEnchantmentKeys("spin_attack", "Spin Attack",
                "Every third consecutive attack becomes a radial spin attack, attacking all nearby enemies with increased damage",
                "Whirlwind.");
        addEnchantmentKeys("light_alloy", "Light Alloy",
                "Increases attack speed at the cost of damage.",
                "Fudging the numbers.");
        addEnchantmentKeys("skull_breaker", "Skull Breaker",
                "Critical strikes stun the struck target.",
                "Cripple them.");
        addEnchantmentKeys("forward_strike", "Forward Strike",
                "Replaces Sweeping Attacks with a Forward Jab, striking targets behind the struck foe.",
                "Jab, not sweep.");

        // Ranged
        addEnchantmentKeys("recoil", "Recoil",
                "Flings the holder in the opposite direction of the shot.",
                "Throw your weight around.");
        addEnchantmentKeys("growth", "Growth",
                "Damage scales with distance.",
                "Your arrows strike like meteors.");
        addEnchantmentKeys("nailing", "Nailing",
                "Fired Arrows are longer and bulkier, dealing more damage and carrying hit target with them. Pin enemies to walls for a brief stun.",
                "Arrows pin mobs.");
        addEnchantmentKeys("ricochet", "Ricochet",
                "Fired arrows from bows and crossbows bounce.",
                "Empowering bounces!");
        addEnchantmentKeys("acid_rain", "Acid Rain",
                "Fired arrows leave behind a trailing puddle of short-lived acid puddles.",
                "Snail trail.");
        addEnchantmentKeys("heavy_shot", "Heavy Shot",
                "Fired arrows are significantly heavier and deal more damage. Reduces bow draw speed",
                "Greater Weight, Greater Damage");
        addEnchantmentKeys("eagles_eye", "Eagle's Eye",
                "Fired arrows have less gravity.",
                "Your arrows feel lighter.");
        addEnchantmentKeys("bomb_arrows", "Bomb Arrows",
                "Fired arrows carry an explosive charge.",
                "Tick Tock.");
        addEnchantmentKeys("bubble_arrows", "Bubble Arrows",
                "Fired arrows create bubbles when embedded into ground. Bubbles home in on nearby targets and deal chip damage.",
                "Soft and Wet.");
        addEnchantmentKeys("arrow_preservation", "Arrow Preservation",
                "Arrows that hit a mob are returned to you.",
                "Keep the quiver full.");


        //Order; Protections, Lucks, Merged Enchantments, Curses, Everything else
        //Use order as defined in Enchantments.java
        //This is important

        //Changed Enchantment Names
        add("enchantment.minecraft.looting", "Luck");
        add("enchantment.minecraft.fortune", "Luck");
        add("enchantment.minecraft.luck_of_the_sea", "Luck");

        add("enchantment.minecraft.protection", "Contact Protection");
        add("enchantment.minecraft.bane_of_arthropods", "Anthropaws");
        add("enchantment.minecraft.punch", "Knockback");
        add("enchantment.minecraft.flame", "Fire Aspect");

        //Changed Enchantment Descriptions
        add("enchantment.minecraft.protection.desc", "Reduces damage from physical attacks.");
        add("enchantment.minecraft.fire_protection.desc", "Reduces the effects of fire damage and burn time. Ignites attackers.");
        add("enchantment.minecraft.blast_protection.desc", "Reduces damage and knockback from explosions. Contact damage creates a retaliatory non-griefing explosion.");
        add("enchantment.minecraft.projectile_protection.desc", "Deflects incoming projectiles on a cooldown. Otherwise, reduces the damage from projectiles such as arrows.");

        add("enchantment.minecraft.looting.desc", "Grants extra loot from various sources.");
        add("enchantment.minecraft.fortune.desc", "Grants extra loot from various sources.");
        add("enchantment.minecraft.luck_of_the_sea.desc", "Grants extra loot from various sources.");

        add("enchantment.minecraft.thorns.desc", "Causes damage to direct attackers.");
        add("enchantment.minecraft.smite.desc", "Needs a description.");
        add("enchantment.minecraft.bane_of_arthropods.desc", "Kills spawn friendly silverfishes :)");
        add("enchantment.minecraft.sweeping_edge.desc", "Increases the damage and radius of sweeping attacks.");
        add("enchantment.minecraft.impaling.desc", "Increases damage to wet targets.");

        add("enchantment.minecraft.punch.desc", "Increases the knockback strength of the weapon.");
        add("enchantment.minecraft.flame.desc", "Causes additional fire damage when used to attack an enemy.");

        //Enchantment Subtexts
        add("enchantment.minecraft.protection.subtext", "Endure punches & strikes.");
        add("enchantment.minecraft.fire_protection.subtext", "Embrace warmth.");
        add("enchantment.minecraft.blast_protection.subtext", "Volatile defense.");
        add("enchantment.minecraft.projectile_protection.subtext", "Back to sender!");

        add("enchantment.minecraft.looting.subtext", "Is on your side.");
        add("enchantment.minecraft.fortune.subtext", "Is on your side.");
        add("enchantment.minecraft.luck_of_the_sea.subtext", "Is on your side.");

        add("enchantment.minecraft.fire_aspect.subtext", "IT BURNS.");
        add("enchantment.minecraft.flame.subtext", "IT BURNS.");

        add("enchantment.minecraft.knockback.subtext", "Blunt amount trauma.");
        add("enchantment.minecraft.punch.subtext", "Blunt amount trauma.");

        add("enchantment.minecraft.binding_curse.subtext", "Binding chains.");
        add("enchantment.minecraft.vanishing_curse.subtext", "Forever gone.");

        add("enchantment.minecraft.feather_falling.subtext", "Softens the fall.");
        add("enchantment.minecraft.respiration.subtext", "Gills.");
        add("enchantment.minecraft.aqua_affinity.subtext", "Hydrodynamic swinging.");
        add("enchantment.minecraft.thorns.subtext", "Retaliation.");
        add("enchantment.minecraft.depth_strider.subtext", "Aquatic maneuverability.");
        add("enchantment.minecraft.frost_walker.subtext", "Cold feet.");
        add("enchantment.minecraft.soul_speed.subtext", "Dead run.");
        add("enchantment.minecraft.swift_sneak.subtext", "Sneaky.");
        add("enchantment.minecraft.sharpness.subtext", "Deep cut.");
        add("enchantment.minecraft.smite.subtext", "Needs a sub.");
        add("enchantment.minecraft.bane_of_arthropods.subtext", "Bugs.");
        add("enchantment.minecraft.sweeping_edge.subtext", "Crowd control.");
        add("enchantment.minecraft.efficiency.subtext", "Swiftier swinging.");
        add("enchantment.minecraft.silk_touch.subtext", "Extract and preserve.");
        add("enchantment.minecraft.unbreaking.subtext", "Maintenance.");
        add("enchantment.minecraft.power.subtext", "Sharper arrows.");
        add("enchantment.minecraft.infinity.subtext", "Fills the empty quiver.");
        add("enchantment.minecraft.lure.subtext", "Magic bait.");
        add("enchantment.minecraft.loyalty.subtext", "Bound by chain.");
        add("enchantment.minecraft.impaling.subtext", "Creatures sub-aqueous begone.");
        add("enchantment.minecraft.riptide.subtext", "Catch the rainbow.");
        add("enchantment.minecraft.channeling.subtext", "Feel the thunder.");
        add("enchantment.minecraft.multishot.subtext", "The more, the merrier.");
        add("enchantment.minecraft.quick_charge.subtext", "A lighter string.");
        add("enchantment.minecraft.piercing.subtext", "Going through.");
        add("enchantment.minecraft.density.subtext", "Exponential recoil.");
        add("enchantment.minecraft.breach.subtext", "Shatter defences.");
        add("enchantment.minecraft.wind_burst.subtext", "Lift-off!");
        add("enchantment.minecraft.mending.subtext", "Gradual reinforcement.");
    }

    private void addEnchantmentKeys(String key, String name, String desc, String subtext) {
        String base = "enchantment.enchmod." + key;
        add(base, name);
        add(base + ".desc", desc);
        add(base + ".subtext", subtext);
    }

    private void addModifierKey(Holder<Attribute> attribute, String name) {
        add(createModifierLangKey(attribute), name + ": %2$s");
        add(comparison(createModifierLangKey(attribute)), name + ": %1$s >> %2$s");
    }
    private void addModifierKey(String key, String name) {
        add(createModifierLangKey(key), name + ": %2$s");
        add(comparison(createModifierLangKey(key)), name + ": %1$s >> %2$s");
    }

    public String correctSoundName(String name) {
        if ((name.endsWith("_step"))) {
            return "footsteps";
        }
        if ((name.endsWith("_place"))) {
            return "block_placed";
        }
        if ((name.endsWith("_break"))) {
            return "block_broken";
        }
        if ((name.endsWith("_hit"))) {
            return "block_breaking";
        }
        return name;
    }

    public String makeProperEnglish(String name) {
        String[] replacements = new String[]{"ns_", "rs_", "ts_"};
        String properName = name;
        for (String replacement : replacements) {
            int index = properName.indexOf(replacement);
            if (index != -1) {
                properName = properName.replaceFirst("s_", "'s_");
                break;
            }
        }
        return properName;
    }
}