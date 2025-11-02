package team.lodestar.enchmod.datagen.enchantment;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.enchantment.Enchantments;
import team.lodestar.enchmod.registry.ModTags;
import team.lodestar.lodestone.registry.common.tag.*;

import static team.lodestar.enchmod.datagen.enchantment.EnchantmentDatagenDatabase.addEnchantmentKeys;

public class VanillaEnchantmentDatagenData {

    public static void init() {
        //Condensed enchantments first, then everything else

        addEnchantmentKeys(Enchantments.KNOCKBACK)
                .description("Increases the knockback strength of the weapon.")
                .subtext("Blunt amount trauma.")
                .validItems(LodestoneItemTags.MELEE_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.PUNCH)
                .changedName("Knockback")
                .description("Increases the knockback strength of the weapon.")
                .subtext("Blunt amount trauma.")
                .validItems(LodestoneItemTags.RANGED_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.FIRE_ASPECT)
                .description("Hits ignite enemies. Ignited enemies take damage over time.")
                .subtext("IT BURNS.")
                .validItems(LodestoneItemTags.MELEE_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.FLAME)
                .changedName("Fire Aspect")
                .description("Hits ignite enemies. Ignited enemies take damage over time.")
                .subtext("IT BURNS.")
                .validItems(LodestoneItemTags.RANGED_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.PROTECTION)
                .changedName("Contact Protection")
                .description("Reduces damage from physical attacks.")
                .subtext("Endure punches & strikes.")
                .validItems(ItemTags.ARMOR_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.FIRE_PROTECTION)
                .description("Reduces the effects of fire damage and burn time. Ignites attackers.")
                .subtext("Embrace warmth.")
                .validItems(ItemTags.ARMOR_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.FEATHER_FALLING)
                .description("Reduces fall damage and ender pearl teleportation damage.")
                .subtext("Softens the fall.")
                .validItems(ItemTags.FOOT_ARMOR_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.BLAST_PROTECTION)
                .description("Reduces damage and knockback from explosions. Contact damage creates a retaliatory non-griefing explosion.")
                .subtext("Volatile defense.")
                .validItems(ItemTags.ARMOR_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.PROJECTILE_PROTECTION)
                .description("Deflects incoming projectiles on a cooldown. Otherwise, reduces the damage from projectiles such as arrows.")
                .subtext("Back to sender!")
                .validItems(ItemTags.ARMOR_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.RESPIRATION)
                .description("Allows the user to breathe longer underwater.")
                .subtext("Gills.")
                .validItems(ItemTags.HEAD_ARMOR_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.AQUA_AFFINITY)
                .description("Increases mining speed while underwater.")
                .subtext("Hydrodynamic swinging.")
                .validItems(ItemTags.HEAD_ARMOR_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.THORNS)
                .description("Causes damage to direct attackers.")
                .subtext("Retaliation.")
                .validItems(ItemTags.CHEST_ARMOR_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.DEPTH_STRIDER)
                .description("Increases movement speed while underwater. Reduces hunger drain from swimming")
                .subtext("Aquatic maneuverability.")
                .validItems(ItemTags.FOOT_ARMOR_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.FROST_WALKER)
                .description("Water under the user will freeze into frosted ice.")
                .subtext("Cold feet.")
                .validItems(ItemTags.FOOT_ARMOR_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.BINDING_CURSE)
                .description("Prevents the cursed item from being removed from an armor slot.")
                .subtext("Binding chains.")
                .validItems(ItemTags.ARMOR_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.SOUL_SPEED)
                .description("Increases movement speed on soul blocks.")
                .subtext("Dead run.")
                .validItems(ItemTags.FOOT_ARMOR_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.SWIFT_SNEAK)
                .description("Increases movement speed while sneaking.")
                .subtext("Sneaky.")
                .validItems(ItemTags.LEG_ARMOR_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.SHARPNESS)
                .description("Increases the damage of the item.")
                .subtext("Deep cut.")
                .validItems(ItemTags.SWORD_ENCHANTABLE, LodestoneItemTags.AXE_ENCHANTABLE, ItemTags.TRIDENT_ENCHANTABLE)
                .addTreasureStatus();

        addEnchantmentKeys(Enchantments.SMITE)
                .description("Needs a description.")
                .subtext("Needs a sub.")
                .validItems(ItemTags.SWORD_ENCHANTABLE, LodestoneItemTags.AXE_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.BANE_OF_ARTHROPODS)
                .changedName("Anthropaws")
                .description("Kills spawn friendly silverfishes :)")
                .subtext("Bugs.")
                .validItems(ItemTags.SWORD_ENCHANTABLE, LodestoneItemTags.AXE_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.LOOTING)
                .changedName("Luck")
                .description("Grants extra loot from various sources.")
                .subtext("Is on your side.")
                .validItems(LodestoneItemTags.WEAPON_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.SWEEPING_EDGE)
                .description("Increases the damage and radius of sweeping attacks.")
                .subtext("Crowd control.")
                .validItems(ItemTags.SWORD_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.EFFICIENCY)
                .description("Increases mining speed of the tool.")
                .subtext("Swiftier swinging.")
                .validItems(ItemTags.MINING_ENCHANTABLE)
                .addTreasureStatus();

        addEnchantmentKeys(Enchantments.SILK_TOUCH)
                .description("Allows fragile blocks such as glass to be collected.")
                .subtext("Extract and preserve.")
                .validItems(ItemTags.MINING_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.UNBREAKING)
                .description("Causes the tool to lose durability at a slower rate.")
                .subtext("Maintenance.")
                .validItems(ItemTags.DURABILITY_ENCHANTABLE)
                .addTreasureStatus();

        addEnchantmentKeys(Enchantments.FORTUNE)
                .changedName("Luck")
                .description("Grants extra loot from various sources.")
                .subtext("Is on your side.")
                .validItems(ItemTags.MINING_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.POWER)
                .description("Increases the damage of arrows fired from the bow.")
                .subtext("Sharper arrows.")
                .validItems(LodestoneItemTags.RANGED_ENCHANTABLE)
                .addTreasureStatus();

        addEnchantmentKeys(Enchantments.INFINITY)
                .description("Allows the bow to fire normal arrows for free. You must have at least one arrow for this to work.")
                .subtext("Fills the empty quiver.")
                .validItems(LodestoneItemTags.RANGED_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.LUCK_OF_THE_SEA)
                .changedName("Luck")
                .description("Grants extra loot from various sources.")
                .subtext("Is on your side.")
                .validItems(ItemTags.FISHING_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.LURE)
                .description("Decreases the amount of time it takes for a fish to bite the hook.")
                .subtext("Magic bait.")
                .validItems(ItemTags.FISHING_ENCHANTABLE)
                .addTreasureStatus();

        addEnchantmentKeys(Enchantments.LOYALTY)
                .description("Allows the trident to automatically return after being thrown.")
                .subtext("Bound by chain.")
                .validItems(ItemTags.TRIDENT_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.IMPALING)
                .description("Increases damage to wet targets.")
                .subtext("Creatures sub-aqueous begone.")
                .validItems(ItemTags.TRIDENT_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.RIPTIDE)
                .description("Using the trident while in rain or water will launch the user forward.")
                .subtext("Catch the rainbow.")
                .validItems(ItemTags.TRIDENT_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.CHANNELING)
                .description("Allows the trident to summon lightning bolts during thunderstorms.")
                .subtext("Feel the thunder.")
                .validItems(ItemTags.TRIDENT_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.MULTISHOT)
                .description("Fires additional arrows in similar directions.")
                .subtext("The more, the merrier.")
                .validItems(ItemTags.CROSSBOW_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.QUICK_CHARGE)
                .description("Increases the reload speed of crossbows.")
                .subtext("A lighter string.")
                .validItems(ItemTags.CROSSBOW_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.PIERCING)
                .description("Allows projectiles to pierce through mobs.")
                .subtext("Going through.")
                .validItems(LodestoneItemTags.RANGED_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.DENSITY)
                .description("Increases attack damage based on your fall distance.")
                .subtext("Exponential recoil.")
                .validItems(ItemTags.MACE_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.BREACH)
                .description("Increases the effectiveness of attacks against armored targets.")
                .subtext("Shatter defences.")
                .validItems(ItemTags.MACE_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.WIND_BURST)
                .description("Smash attacks will launch the user back into the air.")
                .subtext("Lift-off!")
                .validItems(ItemTags.MACE_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.MENDING)
                .description("Repairs the durability of armor and tools overtime.")
                .subtext("Gradual reinforcement.")
                .validItems(ItemTags.DURABILITY_ENCHANTABLE)
                .removeExistingTreasureStatus();

        addEnchantmentKeys(Enchantments.VANISHING_CURSE)
                .description("Destroys the cursed item if you die with it in your inventory.")
                .subtext("Forever gone.")
                .validItems(ItemTags.VANISHING_ENCHANTABLE);
    }
}
