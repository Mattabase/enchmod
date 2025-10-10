package team.lodestar.enchmod.datagen;

import net.minecraft.core.registries.*;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.client.screen.enchanting.button.UpgradeButton;
import team.lodestar.enchmod.registry.*;
import team.lodestar.lodestone.helpers.*;

import java.util.*;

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
        add(UpgradeButton.MAGIC_CAPACITY, "Magic Capacity: %1$s > %2$s");
        add(UpgradeButton.DURABILITY, "Durability: %1$s > %2$s");
        add(UpgradeButton.DAMAGE, "Damage: +%1$s > %2$s");
        add(UpgradeButton.EFFICIENCY, "Efficiency: %1$s > %2$s");

        add("enchmod.container.enchant.reroll", "Stocks new Enchantments to pick from");
        add("enchmod.container.enchant.reroll.bookshelves", "Bookshelves Stock More");

        add("enchmod.container.empty_tome", "An Empty Book, It's Magic Spent");

        add("enchantment.enchmod.bubble_preservation", "Bubble Preservation");
        add("enchantment.enchmod.bubble_preservation.desc", "Block and mob drops are preserved in floating bubbles.");
        add("enchantment.enchmod.bubble_preservation.subtext", "Keeps your drops safe.");

        add("enchantment.enchmod.wind_up", "Wind Up");
        add("enchantment.enchmod.wind_up.desc", "An unused item winds up over time. On wind up completion, the item empowers.\n");
        add("enchantment.enchmod.wind_up.subtext", "Unused gear is empowered.");

        add("enchantment.enchmod.stealth", "Stealth");
        add("enchantment.enchmod.stealth.desc", "Enemy aggression range is hindered.");
        add("enchantment.enchmod.stealth.subtext", "Shadows conceal you.");

        add("enchantment.enchmod.shrink", "Shrink");
        add("enchantment.enchmod.shrink.desc", "Shrink in scale.");
        add("enchantment.enchmod.shrink.subtext", "You're tiny!");

        add("enchantment.enchmod.quick_eater", "Quick Eater");
        add("enchantment.enchmod.quick_eater.desc", "Food eating is accelerated");
        add("enchantment.enchmod.quick_eater.subtext", "Consume.");

        add("enchantment.enchmod.petrifying_gaze", "Petrifying Gaze");
        add("enchantment.enchmod.petrifying_gaze.desc", "Enemies caught by your eyes are slowed for a short time.");
        add("enchantment.enchmod.petrifying_gaze.subtext", "Your stare instills fear.");

        add("enchantment.enchmod.reach", "Reach");
        add("enchantment.enchmod.reach.desc", "Increases block reach.");
        add("enchantment.enchmod.reach.subtext", "Your hands reach further.");

        add("enchantment.enchmod.iron_stance", "Iron Stance");
        add("enchantment.enchmod.iron_stance.desc", "Knockback taken is reduced.");
        add("enchantment.enchmod.iron_stance.subtext", "Stand your ground.");

        add("enchantment.enchmod.head_stomper", "Head Stomper");
        add("enchantment.enchmod.head_stomper.desc", "Falling on a mob causes you to jump, dealing damage and knockback in the process.");
        add("enchantment.enchmod.head_stomper.subtext", "Improvised parkour.");

        add("enchantment.enchmod.marathon", "Marathon");
        add("enchantment.enchmod.marathon.desc", "Sprinting gradually accelerates, jumping or halting undoes the benefit.");
        add("enchantment.enchmod.marathon.subtext", "Accelerate as you sprint.");

        add("enchantment.enchmod.tempest", "Tempest");
        add("enchantment.enchmod.tempest.desc", "While shielding, being attacked forms a wind blast that knocks away nearby mobs.");
        add("enchantment.enchmod.tempest.subtext", "Retaliate with a powerful wind.");

        add("enchantment.enchmod.frenzy", "Frenzy");
        add("enchantment.enchmod.frenzy.desc", "Critical or ranged attacks grant a burst of movement speed.");
        add("enchantment.enchmod.frenzy.subtext", "Feel the flow of combat.");

        add("enchantment.enchmod.soul_eater", "Soul Eater");
        add("enchantment.enchmod.soul_eater.desc", "Slaying Undead Enemies recovers health and hunger.");
        add("enchantment.enchmod.soul_eater.subtext", "Consume and incorporate.");

        add("enchantment.enchmod.forward_strike", "Forward Strike");
        add("enchantment.enchmod.forward_strike.desc", "Replaces Sweeping Attacks with a Forward Jab, striking targets behind the struck foe.");
        add("enchantment.enchmod.forward_strike.subtext", "Jab, not sweep.");

        add("enchantment.enchmod.grudge", "Grudge");
        add("enchantment.enchmod.grudge.desc", "Hitting the same target consecutively increases damage dealt.");
        add("enchantment.enchmod.grudge.subtext", "Focus.");

        add("enchantment.enchmod.skull_breaker", "Skull Breaker");
        add("enchantment.enchmod.skull_breaker.desc", "Dealing damage enables a strong directional knockback effect.");
        add("enchantment.enchmod.skull_breaker.subtext", "Controlled knockback.");

        add("enchantment.enchmod.suplex", "Suplex");
        add("enchantment.enchmod.suplex.desc", "");
        add("enchantment.enchmod.suplex.subtext", "");

        add("enchantment.enchmod.spin_attack", "Spin Attack");
        add("enchantment.enchmod.spin_attack.desc", "Every third consecutive attack becomes a radial spin attack, attacking all nearby enemies with increased damage");
        add("enchantment.enchmod.spin_attack.subtext", "Whirlwind.");

        add("enchantment.enchmod.arrow_preservation", "Arrow Preservation");
        add("enchantment.enchmod.arrow_preservation.desc", "Arrows that hit a mob are returned to you.");
        add("enchantment.enchmod.arrow_preservation.subtext", "Keep the quiver full.");

        add("enchantment.enchmod.nailing", "Nailing");
        add("enchantment.enchmod.nailing.desc", "Fired Arrows are longer and bulkier, dealing more damage and carrying hit target with them. Pin enemies to walls for a brief stun.");
        add("enchantment.enchmod.nailing.subtext", "Arrows pin mobs.");

        add("enchantment.enchmod.eagles_eye", "Eagle's Eye");
        add("enchantment.enchmod.eagles_eye.desc", "Fired arrows have less gravity.");
        add("enchantment.enchmod.eagles_eye.subtext", "Your arrows feel lighter.");

        add("enchantment.enchmod.recoil", "Recoil");
        add("enchantment.enchmod.recoil.desc", "Flings the holder in the opposite direction of the shot.");
        add("enchantment.enchmod.recoil.subtext", "Throw your weight around.");

        add("enchantment.enchmod.ricochet", "Ricochet");
        add("enchantment.enchmod.ricochet.desc", "Fired arrows from bows and crossbows bounce.");
        add("enchantment.enchmod.ricochet.subtext", "Empowering bounces!");

        add("enchantment.enchmod.growth", "Growth");
        add("enchantment.enchmod.growth.desc", "Damage scales with distance.");
        add("enchantment.enchmod.growth.subtext", "Your arrows strike like meteors.");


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