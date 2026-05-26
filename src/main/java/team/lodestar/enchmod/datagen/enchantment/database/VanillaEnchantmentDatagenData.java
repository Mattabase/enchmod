package team.lodestar.enchmod.datagen.enchantment.database;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.enchantment.Enchantments;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;
import team.lodestar.lodestone.registry.common.tag.*;

import static team.lodestar.enchmod.datagen.enchantment.EnchantmentDatagenSystemCommons.addEnchantmentKeys;

public class VanillaEnchantmentDatagenData {

    public static void init() {
        //Condensed enchantments first, then everything else

        addEnchantmentKeys(Enchantments.KNOCKBACK, EnchantmentBrick.BrickShape.MEDIUM, 2)
                .description("Increases the knockback strength of the weapon.")
                .subtext("Blunt amount trauma.")
                .validItems(LodestoneItemTags.MELEE_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.PUNCH, EnchantmentBrick.BrickShape.MEDIUM, 2)
                .changedName("Knockback")
                .changedTexture("knockback")
                .description("Increases the knockback strength of the weapon.")
                .subtext("Blunt amount trauma.")
                .validItems(LodestoneItemTags.RANGED_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.FIRE_ASPECT, EnchantmentBrick.BrickShape.MEDIUM, 2)
                .description("Hits ignite enemies. Ignited enemies take damage over time.")
                .subtext("IT BURNS.")
                .validItems(LodestoneItemTags.MELEE_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.FLAME, EnchantmentBrick.BrickShape.MEDIUM, 2)
                .changedName("Fire Aspect")
                .changedTexture("fire_aspect")
                .description("Hits ignite enemies. Ignited enemies take damage over time.")
                .subtext("IT BURNS.")
                .validItems(LodestoneItemTags.RANGED_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.LOOTING, EnchantmentBrick.BrickShape.LARGE, 3)
                .changedName("Luck")
                .changedTexture("luck")
                .description("Grants extra loot from various sources.")
                .subtext("Is on your side.")
                .validItems(LodestoneItemTags.WEAPON_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.FORTUNE, EnchantmentBrick.BrickShape.LARGE, 3)
                .changedName("Luck")
                .changedTexture("luck")
                .description("Grants extra loot from various sources.")
                .subtext("Is on your side.")
                .validItems(ItemTags.MINING_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.LUCK_OF_THE_SEA, EnchantmentBrick.BrickShape.LARGE, 3)
                .changedName("Luck")
                .changedTexture("luck")
                .description("Grants extra loot from various sources.")
                .subtext("Is on your side.")
                .validItems(ItemTags.FISHING_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.PROTECTION, EnchantmentBrick.BrickShape.MEDIUM, 2)
                .changedName("Contact Protection")
                .changedTexture("contact_protection")
                .description("Reduces damage from physical attacks.")
                .subtext("Endure punches & strikes.")
                .validItems(ItemTags.ARMOR_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.FIRE_PROTECTION, EnchantmentBrick.BrickShape.MEDIUM, 2)
                .description("Reduces the effects of fire damage and burn time. Ignites attackers.")
                .subtext("Embrace warmth.")
                .validItems(ItemTags.ARMOR_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.FEATHER_FALLING, EnchantmentBrick.BrickShape.SMALL, 5)
                .description("Reduces fall damage and ender pearl teleportation damage.")
                .subtext("Softens the fall.")
                .validItems(ItemTags.FOOT_ARMOR_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.BLAST_PROTECTION, EnchantmentBrick.BrickShape.MEDIUM, 2)
                .description("Reduces damage and knockback from explosions. Contact damage creates a retaliatory non-griefing explosion.")
                .subtext("Volatile defense.")
                .validItems(ItemTags.ARMOR_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.PROJECTILE_PROTECTION, EnchantmentBrick.BrickShape.MEDIUM, 2)
                .description("Deflects incoming projectiles on a cooldown. Otherwise, reduces the damage from projectiles such as arrows.")
                .subtext("Back to sender!")
                .validItems(ItemTags.ARMOR_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.RESPIRATION, EnchantmentBrick.BrickShape.SMALL, 3)
                .description("Allows the user to breathe longer underwater.")
                .subtext("Gills.")
                .validItems(ItemTags.HEAD_ARMOR_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.AQUA_AFFINITY, EnchantmentBrick.BrickShape.MEDIUM, 1)
                .description("Increases mining speed while underwater.")
                .subtext("Hydrodynamic swinging.")
                .validItems(ItemTags.HEAD_ARMOR_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.THORNS, EnchantmentBrick.BrickShape.MEDIUM, 3)
                .description("Causes damage to direct attackers.")
                .subtext("Retaliation.")
                .validItems(ItemTags.CHEST_ARMOR_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.DEPTH_STRIDER, EnchantmentBrick.BrickShape.MEDIUM, 3)
                .description("Increases movement speed while underwater. Reduces hunger drain from swimming")
                .subtext("Aquatic maneuverability.")
                .validItems(ItemTags.FOOT_ARMOR_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.FROST_WALKER, EnchantmentBrick.BrickShape.MEDIUM, 2)
                .description("Water under the user will freeze into frosted ice.")
                .subtext("Cold feet.")
                .validItems(ItemTags.FOOT_ARMOR_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.BINDING_CURSE, EnchantmentBrick.BrickShape.SMALL, 1)
                .description("Prevents the cursed item from being removed from an armor slot.")
                .subtext("Binding chains.")
                .validItems(ItemTags.ARMOR_ENCHANTABLE)
                .addCurseStatus();

        addEnchantmentKeys(Enchantments.SOUL_SPEED, EnchantmentBrick.BrickShape.MEDIUM, 3)
                .description("Increases movement speed on soul blocks.")
                .subtext("Dead run.")
                .validItems(ItemTags.FOOT_ARMOR_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.SWIFT_SNEAK, EnchantmentBrick.BrickShape.SMALL, 5)
                .description("Increases movement speed while sneaking.")
                .subtext("Sneaky.")
                .validItems(ItemTags.LEG_ARMOR_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.SHARPNESS, EnchantmentBrick.BrickShape.SMALL, 3)
                .description("Increases the damage of the item.")
                .subtext("Deep cut.")
                .validItems(ItemTags.SWORD_ENCHANTABLE, LodestoneItemTags.AXE_ENCHANTABLE, ItemTags.TRIDENT_ENCHANTABLE)
                .addTreasureStatus();

        addEnchantmentKeys(Enchantments.SMITE, EnchantmentBrick.BrickShape.LARGE, 2)
                .description("Needs a description.")
                .subtext("Needs a sub.")
                .validItems(ItemTags.SWORD_ENCHANTABLE, LodestoneItemTags.AXE_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.BANE_OF_ARTHROPODS, EnchantmentBrick.BrickShape.MEDIUM, 3)
                .changedName("Anthropaws")
                .description("Kills spawn friendly silverfishes :)")
                .subtext("Bugs.")
                .validItems(ItemTags.SWORD_ENCHANTABLE, LodestoneItemTags.AXE_ENCHANTABLE);


        addEnchantmentKeys(Enchantments.SWEEPING_EDGE, EnchantmentBrick.BrickShape.SMALL, 5)
                .description("Increases the damage and radius of sweeping attacks.")
                .subtext("Crowd control.")
                .validItems(ItemTags.SWORD_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.EFFICIENCY, EnchantmentBrick.BrickShape.SMALL, 5)
                .description("Increases mining speed of the tool.")
                .subtext("Swiftier swinging.")
                .validItems(ItemTags.MINING_ENCHANTABLE)
                .addTreasureStatus();

        addEnchantmentKeys(Enchantments.SILK_TOUCH, EnchantmentBrick.BrickShape.LARGE, 1)
                .description("Allows fragile blocks such as glass to be collected.")
                .subtext("Extract and preserve.")
                .validItems(ItemTags.MINING_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.UNBREAKING, EnchantmentBrick.BrickShape.SMALL, 3)
                .description("Causes the tool to lose durability at a slower rate.")
                .subtext("Maintenance.")
                .validItems(ItemTags.DURABILITY_ENCHANTABLE)
                .addTreasureStatus();

        addEnchantmentKeys(Enchantments.POWER, EnchantmentBrick.BrickShape.SMALL, 5)
                .description("Increases the damage of arrows fired from the bow.")
                .subtext("Sharper arrows.")
                .validItems(LodestoneItemTags.RANGED_ENCHANTABLE)
                .addTreasureStatus();

        addEnchantmentKeys(Enchantments.INFINITY, EnchantmentBrick.BrickShape.LARGE, 1)
                .description("Allows the bow to fire normal arrows for free. You must have at least one arrow for this to work.")
                .subtext("Fills the empty quiver.")
                .validItems(LodestoneItemTags.RANGED_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.LURE, EnchantmentBrick.BrickShape.SMALL, 5)
                .description("Decreases the amount of time it takes for a fish to bite the hook.")
                .subtext("Magic bait.")
                .validItems(ItemTags.FISHING_ENCHANTABLE)
                .addTreasureStatus();

        addEnchantmentKeys(Enchantments.LOYALTY, EnchantmentBrick.BrickShape.LARGE, 2)
                .description("Allows the trident to automatically return after being thrown.")
                .subtext("Bound by oath.")
                .validItems(ItemTags.TRIDENT_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.IMPALING, EnchantmentBrick.BrickShape.SMALL, 5)
                .description("Increases damage to wet targets.")
                .subtext("Creatures sub-aqueous begone.")
                .validItems(ItemTags.TRIDENT_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.RIPTIDE, EnchantmentBrick.BrickShape.LARGE, 2)
                .description("Using the trident while in rain or water will launch the user forward.")
                .subtext("Catch the rainbow.")
                .validItems(ItemTags.TRIDENT_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.CHANNELING, EnchantmentBrick.BrickShape.MEDIUM, 1)
                .description("Allows the trident to summon lightning bolts during thunderstorms.")
                .subtext("Feel the thunder.")
                .validItems(ItemTags.TRIDENT_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.MULTISHOT, EnchantmentBrick.BrickShape.MEDIUM, 3)
                .description("Fires additional arrows in similar directions.")
                .subtext("The more, the merrier.")
                .validItems(ItemTags.CROSSBOW_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.QUICK_CHARGE, EnchantmentBrick.BrickShape.SMALL, 5)
                .description("Increases the reload speed of crossbows.")
                .subtext("A lighter string.")
                .validItems(ItemTags.CROSSBOW_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.PIERCING, EnchantmentBrick.BrickShape.SMALL, 5)
                .description("Allows projectiles to pierce through mobs.")
                .subtext("Going through.")
                .validItems(LodestoneItemTags.RANGED_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.DENSITY, EnchantmentBrick.BrickShape.MEDIUM, 2)
                .description("Increases attack damage based on your fall distance.")
                .subtext("Exponential recoil.")
                .validItems(ItemTags.MACE_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.BREACH, EnchantmentBrick.BrickShape.MEDIUM, 2)
                .description("Increases the effectiveness of attacks against armored targets.")
                .subtext("Shatter defences.")
                .validItems(ItemTags.MACE_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.WIND_BURST, EnchantmentBrick.BrickShape.MEDIUM, 2)
                .description("Smash attacks will launch the user back into the air.")
                .subtext("Lift-off!")
                .validItems(ItemTags.MACE_ENCHANTABLE);

        addEnchantmentKeys(Enchantments.MENDING, EnchantmentBrick.BrickShape.SMALL, 2)
                .description("Repairs the durability of armor and tools overtime.")
                .subtext("Gradual reinforcement.")
                .validItems(ItemTags.DURABILITY_ENCHANTABLE)
                .removeExistingTreasureStatus();

        addEnchantmentKeys(Enchantments.VANISHING_CURSE, EnchantmentBrick.BrickShape.MEDIUM, 1)
                .description("Destroys the cursed item if you die with it in your inventory.")
                .subtext("Forever gone.")
                .validItems(ItemTags.VANISHING_ENCHANTABLE)
                .addCurseStatus();
    }
}
