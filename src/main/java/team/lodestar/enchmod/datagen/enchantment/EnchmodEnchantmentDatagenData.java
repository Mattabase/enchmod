package team.lodestar.enchmod.datagen.enchantment;

import net.minecraft.tags.ItemTags;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;
import team.lodestar.enchmod.registry.ModTags;
import team.lodestar.enchmod.registry.enchant.ModEnchantmentKeys;
import team.lodestar.lodestone.registry.common.tag.LodestoneItemTags;

import static team.lodestar.enchmod.datagen.enchantment.EnchantmentDatagenDatabase.addEnchantmentKeys;

public class EnchmodEnchantmentDatagenData {

    public static void init() {

        //Aspect
        addEnchantmentKeys(ModEnchantmentKeys.FROST_ASPECT, EnchantmentBrick.BrickShape.MEDIUM, 2)
                .description("Hits chill enemies. Killed mobs are turned into ice cubes that, if hit, will be flung forwards. Ice cubes shatter on impact")
                .subtext("Freeze your enemies.")
                .validItems(LodestoneItemTags.WEAPON_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.FLUX_ASPECT, EnchantmentBrick.BrickShape.MEDIUM, 2)
                .description("Hits charge enemies. Charged enemies chain damage taken to other charged enemies.")
                .subtext("Weave lightning between your foes.")
                .validItems(LodestoneItemTags.WEAPON_ENCHANTABLE);

        // Tool
        addEnchantmentKeys(ModEnchantmentKeys.WIND_UP, EnchantmentBrick.BrickShape.SMALL, 5)
                .description("An unused item winds up over time. On wind up completion, the item empowers.")
                .subtext("Unused gear is empowered.")
                .validItems(LodestoneItemTags.MELEE_ENCHANTABLE, LodestoneItemTags.RANGED_ENCHANTABLE, ItemTags.MINING_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.INSIGHT, EnchantmentBrick.BrickShape.SMALL, 2)
                .description("Acquire more XP from all sources.")
                .subtext("Grow in Spirit.")
                .validItems(LodestoneItemTags.WEAPON_ENCHANTABLE, ItemTags.MINING_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.BUBBLE_PRESERVATION, EnchantmentBrick.BrickShape.SMALL, 5)
                .description("Block and mob drops are preserved in floating bubbles.")
                .subtext("Keeps your drops safe.")
                .validItems(LodestoneItemTags.WEAPON_ENCHANTABLE, ItemTags.MINING_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.VOIDING_CURSE, EnchantmentBrick.BrickShape.LARGE, 1)
                .description("Prevents all drops.")
                .subtext("...As if it never existed.")
                .validItems(LodestoneItemTags.WEAPON_ENCHANTABLE, ItemTags.MINING_ENCHANTABLE)
                .addCurseStatus();

        // Fishing Rod
        addEnchantmentKeys(ModEnchantmentKeys.PULL_HOOK, EnchantmentBrick.BrickShape.LARGE, 2)
                .description("Reeling in an attached bobber pulls you towards the target.")
                .subtext("Grapple.")
                .validItems(ItemTags.FISHING_ENCHANTABLE);
        addEnchantmentKeys(ModEnchantmentKeys.INK_SNARE, EnchantmentBrick.BrickShape.LARGE, 2)
                .description("Bobbers inflict attached creatures with Inked, hindering their movement speed and attack damage. Reeling in a creature releases an ink blast.")
                .subtext("Weaken them, so that another may finish the work.")
                .validItems(ItemTags.FISHING_ENCHANTABLE);
        addEnchantmentKeys(ModEnchantmentKeys.TWIN_CATCH, EnchantmentBrick.BrickShape.MEDIUM, 3)
                .description("Sometimes reel in items as if you did so twice.")
                .subtext("Have another!")
                .validItems(ItemTags.FISHING_ENCHANTABLE);
        addEnchantmentKeys(ModEnchantmentKeys.HOOK_EFFICIENCY, EnchantmentBrick.BrickShape.SMALL, 5)
                .description("Your fishing bobber is accelerated.")
                .subtext("Reel em in!")
                .validItems(ItemTags.FISHING_ENCHANTABLE);

        // Armor
        addEnchantmentKeys(ModEnchantmentKeys.SHRINK, EnchantmentBrick.BrickShape.LARGE, 1)
                .description("Shrink in scale.")
                .subtext("You're tiny!")
                .validItems(ItemTags.ARMOR_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.IRON_STANCE, EnchantmentBrick.BrickShape.SMALL, 2)
                .description("Knockback taken is reduced.")
                .subtext("Stand your ground.")
                .validItems(ItemTags.ARMOR_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.COUNTER_PULSE, EnchantmentBrick.BrickShape.SMALL, 3)
                .description("Pushes mobs away when hurt.")
                .subtext("Keep your foes at bay.")
                .validItems(ItemTags.ARMOR_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.GLASS_CURSE, EnchantmentBrick.BrickShape.MEDIUM, 2)
                .description("You take increased damage.")
                .subtext("Glass cannon.")
                .validItems(ItemTags.ARMOR_ENCHANTABLE)
                .addCurseStatus();

        // Helmet
        addEnchantmentKeys(ModEnchantmentKeys.QUICK_EATER, EnchantmentBrick.BrickShape.MEDIUM, 2)
                .description("Food eating is accelerated.")
                .subtext("Consume.")
                .validItems(ItemTags.HEAD_ARMOR_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.PETRIFYING_GAZE, EnchantmentBrick.BrickShape.LARGE, 2)
                .description("Enemies caught by your eyes are slowed for a short time.")
                .subtext("Your stare instills fear.")
                .validItems(ItemTags.HEAD_ARMOR_ENCHANTABLE);

        // Chestplate
        addEnchantmentKeys(ModEnchantmentKeys.REACH, EnchantmentBrick.BrickShape.MEDIUM, 3)
                .description("Increases block reach.")
                .subtext("Your hands reach further.")
                .validItems(ItemTags.CHEST_ARMOR_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.HEALING_AURA, EnchantmentBrick.BrickShape.LARGE, 2)
                .description("Recovers health of nearby creatures, and yours if any are healed.")
                .subtext("Share your miracle with others.")
                .validItems(ItemTags.CHEST_ARMOR_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.MAGIC_BARRIER, EnchantmentBrick.BrickShape.LARGE, 2)
                .description("Reinforces your health with a Magic Barrier, reducing inbound damage.")
                .subtext("A shield born of focus.")
                .validItems(ItemTags.CHEST_ARMOR_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.SAFETY_SHELL, EnchantmentBrick.BrickShape.LARGE, 1)
                .description("Reinforces your health with a Safety Shell, negating most types of lethal damage.")
                .subtext("A warm and cozy shell.")
                .validItems(ItemTags.CHEST_ARMOR_ENCHANTABLE);

        // Leggings
        addEnchantmentKeys(ModEnchantmentKeys.STEALTH, EnchantmentBrick.BrickShape.MEDIUM, 3)
                .description("Enemy aggression range is hindered. Sneaking for an extended duration cloaks you in shadows.")
                .subtext("Shadows conceal you.")
                .validItems(ItemTags.LEG_ARMOR_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.MEDITATION, EnchantmentBrick.BrickShape.LARGE, 2)
                .description("Remaining still and abstaining from using items rapidly recovers lost health after a brief delay.")
                .subtext("Meditate to restore lost health.")
                .validItems(ItemTags.LEG_ARMOR_ENCHANTABLE);

        // Boots
        addEnchantmentKeys(ModEnchantmentKeys.MARATHON, EnchantmentBrick.BrickShape.MEDIUM, 3)
                .description("Sprinting gradually accelerates, jumping or halting undoes the benefit.")
                .subtext("Accelerate as you sprint.")
                .validItems(ItemTags.FOOT_ARMOR_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.HITCHHIKER, EnchantmentBrick.BrickShape.SMALL, 5)
                .description("Jumping and sprinting drain hunger at a slower pace.")
                .subtext("Preserve your stamina.")
                .validItems(ItemTags.FOOT_ARMOR_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.HEAD_STOMPER, EnchantmentBrick.BrickShape.MEDIUM, 3)
                .description("Falling on a mob causes you to jump, dealing damage and knockback in the process.")
                .subtext("Improvised parkour.")
                .validItems(ItemTags.FOOT_ARMOR_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.FRAILTY_CURSE, EnchantmentBrick.BrickShape.SMALL, 2)
                .description("You take increased fall damage.")
                .subtext("Hard landing.")
                .validItems(ItemTags.FOOT_ARMOR_ENCHANTABLE)
                .addCurseStatus();

        // Shields
        addEnchantmentKeys(ModEnchantmentKeys.TAUNT, EnchantmentBrick.BrickShape.MEDIUM, 3)
                .description("After dealing damage to an enemy, guarding with your shield will pull them towards you.")
                .subtext("Bring them in.")
                .validItems(LodestoneItemTags.SHIELD_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.TEMPEST, EnchantmentBrick.BrickShape.MEDIUM, 3)
                .description("While shielding, being attacked forms a wind blast that knocks away nearby mobs.")
                .subtext("Retaliate with a powerful wind.")
                .validItems(LodestoneItemTags.SHIELD_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.SHIELD_BASH, EnchantmentBrick.BrickShape.MEDIUM, 3)
                .description("Attack while guarding to perform a shield bash, dealing high damage and knockback. Puts the shield on cooldown afterwards.")
                .subtext("Shed your scales and bash.")
                .validItems(LodestoneItemTags.SHIELD_ENCHANTABLE);

        // Axes
        addEnchantmentKeys(ModEnchantmentKeys.WEIGHTED, EnchantmentBrick.BrickShape.SMALL, 5)
                .description("Massively reduces attack speed in exchange for damage.")
                .subtext("Hit them, hard.")
                .validItems(LodestoneItemTags.AXE_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.RIPPER, EnchantmentBrick.BrickShape.LARGE, 2)
                .description("Hitting a mob with a fully charged strike rips a chunk out of it, that can be grabbed to temporary increase damage.")
                .subtext("Tear your foes to shreds.")
                .validItems(LodestoneItemTags.AXE_ENCHANTABLE);

        // Axes & Swords
        addEnchantmentKeys(ModEnchantmentKeys.WEIGHT_CURSE, EnchantmentBrick.BrickShape.SMALL, 3)
                .description("Attack speed is lowered.")
                .subtext("Shackled down.")
                .validItems(LodestoneItemTags.AXE_ENCHANTABLE, ItemTags.SWORD_ENCHANTABLE)
                .addCurseStatus();

        // Axes & Maces
        addEnchantmentKeys(ModEnchantmentKeys.SUPLEX, EnchantmentBrick.BrickShape.SMALL, 3)
                .description("Hitting enemies applies knockback based on your motion. This knockback force rotates proportionally to your camera movement for a short while after.")
                .subtext("Controlled knockback")
                .validItems(LodestoneItemTags.AXE_ENCHANTABLE, ItemTags.MACE_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.SHOCKWAVE, EnchantmentBrick.BrickShape.MEDIUM, 3)
                .description("Critical hits create a powerful wave that launches enemies up and away.")
                .subtext("Shatter the earth.")
                .validItems(LodestoneItemTags.AXE_ENCHANTABLE, ItemTags.MACE_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.SKULL_BREAKER, EnchantmentBrick.BrickShape.LARGE, 2)
                .description("Critical strikes stun the struck target.")
                .subtext("Cripple them.")
                .validItems(LodestoneItemTags.AXE_ENCHANTABLE, ItemTags.MACE_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.SOUL_RUPTURE, EnchantmentBrick.BrickShape.LARGE, 2)
                .description("Slain mobs leave behind a volatile soul that detonates after a brief delay.")
                .subtext("Top things off with a blast.")
                .validItems(LodestoneItemTags.AXE_ENCHANTABLE, ItemTags.MACE_ENCHANTABLE);

        // Maces
        addEnchantmentKeys(ModEnchantmentKeys.METEOR, EnchantmentBrick.BrickShape.LARGE, 2)
                .description("Slam attack enables a powerful offensive explosion.")
                .subtext("Kinetic impact.")
                .validItems(ItemTags.MACE_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.LIGHT_ALLOY, EnchantmentBrick.BrickShape.SMALL, 5)
                .description("Increases attack speed.")
                .subtext("Fudging the numbers.")
                .validItems(ItemTags.MACE_ENCHANTABLE);

        // Maces & Tridents & Knives
        addEnchantmentKeys(ModEnchantmentKeys.DULLNESS_CURSE, EnchantmentBrick.BrickShape.SMALL, 3)
                .description("Attack damage is lowered.")
                .subtext("That won't cut it.")
                .validItems(ItemTags.MACE_ENCHANTABLE, ItemTags.TRIDENT_ENCHANTABLE, LodestoneItemTags.KNIFE_ENCHANTABLE)
                .addCurseStatus();

        // Swords
        addEnchantmentKeys(ModEnchantmentKeys.CUTTHROAT, EnchantmentBrick.BrickShape.SMALL, 5)
                .description("Increases attack speed at the cost of attack reach and sweep radius.")
                .subtext("Stab, Shank, Skewer.")
                .validItems(ItemTags.SWORD_ENCHANTABLE, LodestoneItemTags.KNIFE_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.LONGSWORD, EnchantmentBrick.BrickShape.MEDIUM, 3)
                .description("Increases attack reach and sweep radius at the cost of attack speed.")
                .subtext("A blade most trusted.")
                .validItems(ItemTags.SWORD_ENCHANTABLE)
                .invalidItems(LodestoneItemTags.KNIFE_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.WHIRLWIND, EnchantmentBrick.BrickShape.LARGE, 2)
                .description("Every third consecutive attack becomes a radial spin attack, attacking all nearby enemies with increased damage")
                .subtext("Consecutive strikes are followed by a spin attack.")
                .validItems(ItemTags.SWORD_ENCHANTABLE, ModTags.ItemTags.SCYTHE_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.SMOKE_BOMB, EnchantmentBrick.BrickShape.LARGE, 2)
                .description("Kills cloak you in shadow for a brief duration.")
                .subtext("The boast which sucks the air from the room.")
                .validItems(ItemTags.SWORD_ENCHANTABLE, ModTags.ItemTags.SCYTHE_ENCHANTABLE, LodestoneItemTags.KNIFE_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.SOMERSAULT, EnchantmentBrick.BrickShape.LARGE, 2)
                .description("Critical hits throw you upwards")
                .subtext("Ale-hop!")
                .validItems(ItemTags.SWORD_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.COUNTER_ATTACK, EnchantmentBrick.BrickShape.LARGE, 2)
                .description("Blocking any attack with a shield empowers your held sword. An empowered blade deals extra damage")
                .subtext("A successful block empowers your next strike.")
                .validItems(ItemTags.SWORD_ENCHANTABLE)
                .invalidItems(LodestoneItemTags.KNIFE_ENCHANTABLE);

        //Swords & Tridents
        addEnchantmentKeys(ModEnchantmentKeys.PIROUETTE, EnchantmentBrick.BrickShape.SMALL, 3)
                .description("Jumping after striking a target enables a sidestep maneuver.")
                .subtext("Gracefully reposition after an attack.")
                .validItems(ItemTags.SWORD_ENCHANTABLE, ItemTags.TRIDENT_ENCHANTABLE, LodestoneItemTags.KNIFE_ENCHANTABLE);
        addEnchantmentKeys(ModEnchantmentKeys.FORWARD_STRIKE, EnchantmentBrick.BrickShape.MEDIUM, 3)
                .description("Replaces Sweeping Attacks with a Forward Jab, striking targets behind the struck foe.")
                .subtext("Jab, not sweep.")
                .validItems(ItemTags.SWORD_ENCHANTABLE, ItemTags.TRIDENT_ENCHANTABLE)
                .invalidItems(LodestoneItemTags.KNIFE_ENCHANTABLE);

        //Tridents
        addEnchantmentKeys(ModEnchantmentKeys.POP_POP, EnchantmentBrick.BrickShape.MEDIUM, 3)
                .description("Kills spawn bubbles. Bubbles home in on nearby targets and deal chip damage.")
                .subtext("Soapy water.")
                .validItems(ItemTags.TRIDENT_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.BUBBLE_TRAIL, EnchantmentBrick.BrickShape.LARGE, 2)
                .description("Your thrown trident leaves behind a trail of bubbles. Bubbles home in on nearby targets and deal chip damage.")
                .subtext("Aquatic trail.")
                .validItems(ItemTags.TRIDENT_ENCHANTABLE);

        //Melee Weapons
        addEnchantmentKeys(ModEnchantmentKeys.RAGE, EnchantmentBrick.BrickShape.MEDIUM, 3)
                .description("Kills increase damage dealt.")
                .subtext("Berserk.")
                .validItems(LodestoneItemTags.MELEE_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.PERIL, EnchantmentBrick.BrickShape.MEDIUM, 2)
                .description("As your health goes down - your damage goes up.")
                .subtext("On the knife's edge.")
                .validItems(LodestoneItemTags.MELEE_ENCHANTABLE);


        //Tridents & Bows
        addEnchantmentKeys(ModEnchantmentKeys.GROWTH, EnchantmentBrick.BrickShape.LARGE, 2)
                .description("Projectile damage scales with distance.")
                .subtext("Strike like a meteorite.")
                .validItems(ItemTags.BOW_ENCHANTABLE, ItemTags.TRIDENT_ENCHANTABLE);

        //Tridents & Bows & Crossbows
        addEnchantmentKeys(ModEnchantmentKeys.RICOCHET, EnchantmentBrick.BrickShape.MEDIUM, 3)
                .description("Fired projectiles bounce.")
                .subtext("Empowering bounces!")
                .validItems(LodestoneItemTags.RANGED_ENCHANTABLE, ItemTags.TRIDENT_ENCHANTABLE);
        addEnchantmentKeys(ModEnchantmentKeys.PULL_HOP, EnchantmentBrick.BrickShape.SMALL, 3)
                .description("Jumping while charging a ranged or thrown weapon enables a directional hop. Hit a target to recharge.")
                .subtext("Hop while charging!")
                .validItems(LodestoneItemTags.RANGED_ENCHANTABLE, ItemTags.TRIDENT_ENCHANTABLE);

        //Bows
        addEnchantmentKeys(ModEnchantmentKeys.HIPSTER, EnchantmentBrick.BrickShape.MEDIUM, 3)
                .description("Increases draw speed at the cost of accuracy and damage. Bows fire automatically.")
                .subtext("Hip-Fire!")
                .validItems(ItemTags.BOW_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.BULLSEYE, EnchantmentBrick.BrickShape.MEDIUM, 3)
                .description("Fired arrows grant a stacking increase to arrow damage upon successful impact. Missing undoes the effect.")
                .subtext("Continuing Shot.")
                .validItems(ItemTags.BOW_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.EAGLES_EYE, EnchantmentBrick.BrickShape.SMALL, 5)
                .description("Fired arrows have less gravity.")
                .subtext("Your arrows feel lighter.")
                .validItems(ItemTags.BOW_ENCHANTABLE);

        //Crossbows
        addEnchantmentKeys(ModEnchantmentKeys.NAILING, EnchantmentBrick.BrickShape.LARGE, 2)
                .description("Fired Arrows are longer and bulkier, dealing more damage and carrying hit target with them. Pin enemies to walls for a brief stun.")
                .subtext("Arrows pin mobs.")
                .validItems(ItemTags.CROSSBOW_ENCHANTABLE);

        //Bows & Crossbows
        addEnchantmentKeys(ModEnchantmentKeys.RECOIL, EnchantmentBrick.BrickShape.SMALL, 5)
                .description("Flings the holder in the opposite direction of the shot.")
                .subtext("Throw your weight around.")
                .validItems(LodestoneItemTags.RANGED_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.ACID_RAIN, EnchantmentBrick.BrickShape.LARGE, 2)
                .description("Fired arrows leave behind a trailing puddle of short-lived acid puddles.")
                .subtext("Snail trail.")
                .validItems(LodestoneItemTags.RANGED_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.HEAVY_SHOT, EnchantmentBrick.BrickShape.MEDIUM, 3)
                .description("Fired arrows are significantly heavier and deal more damage. Reduces bow draw speed")
                .subtext("Greater Weight, Greater Damage")
                .validItems(LodestoneItemTags.RANGED_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.BOMB_ARROWS, EnchantmentBrick.BrickShape.LARGE, 2)
                .description("Fired arrows carry an explosive charge.")
                .subtext("Tick Tock.")
                .validItems(LodestoneItemTags.RANGED_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.BUBBLE_ARROWS, EnchantmentBrick.BrickShape.LARGE, 2)
                .description("Fired arrows create bubbles when embedded into ground. Bubbles home in on nearby targets and deal chip damage.")
                .subtext("Soft and Wet.")
                .validItems(LodestoneItemTags.RANGED_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.ARROW_PRESERVATION, EnchantmentBrick.BrickShape.MEDIUM, 1)
                .description("Arrows that hit a mob are returned to you.")
                .subtext("Keep the quiver full.")
                .validItems(LodestoneItemTags.RANGED_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.TREMOR_CURSE, EnchantmentBrick.BrickShape.SMALL, 2)
                .description("Lowers weapon accuracy.")
                .subtext("Easy to miss.")
                .validItems(LodestoneItemTags.RANGED_ENCHANTABLE)
                .addCurseStatus();

        addEnchantmentKeys(ModEnchantmentKeys.STIFFNESS_CURSE, EnchantmentBrick.BrickShape.SMALL, 2)
                .description("Slows down the speed of drawing.")
                .subtext("Patience is the key.")
                .validItems(LodestoneItemTags.RANGED_ENCHANTABLE)
                .addCurseStatus();

        //All Weapons
        addEnchantmentKeys(ModEnchantmentKeys.FRENZY, EnchantmentBrick.BrickShape.SMALL, 5)
                .description("Attacks grant a burst of movement speed. Enables Critical Strikes when Sprinting")
                .subtext("Feel the flow of combat.")
                .validItems(LodestoneItemTags.WEAPON_ENCHANTABLE);

        addEnchantmentKeys(ModEnchantmentKeys.SOUL_EATER, EnchantmentBrick.BrickShape.SMALL, 5)
                .description("Slaying undead enemies recovers health and hunger.")
                .subtext("Consume and incorporate.")
                .validItems(LodestoneItemTags.WEAPON_ENCHANTABLE);
    }
}
