package team.lodestar.enchmod.datagen.enchantment.database;

import net.minecraft.resources.ResourceLocation;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;

import static team.lodestar.enchmod.datagen.enchantment.EnchantmentDatagenSystemCommons.addEnchantmentKeys;

public class CompatEnchantmentDatagenData {

    public static void init() {
        addEnchantmentKeys(ResourceLocation.parse("farmersdelight:backstabbing"), EnchantmentBrick.BrickShape.SMALL, -1)
                .description("Amplifies damage when striking a target from behind.")
                .subtext("You got blood on my suit.");

        addEnchantmentKeys(ResourceLocation.parse("dungeonsdelight:ricochet"), EnchantmentBrick.BrickShape.MEDIUM, -1)
                .changedName("Bouncing Guillotine")
                .description("Thrown cleavers now bounce and don't have a cooldown unless they miss all bounces, each bounce increases damage dealt.")
                .subtext("Ricochet in a trench-coat");
        addEnchantmentKeys(ResourceLocation.parse("dungeonsdelight:serrated_strike"), EnchantmentBrick.BrickShape.LARGE, -1)
                .description("Cleavers inflict serrated onto struck entities causing armor piercing damage")
                .subtext("Bleed.");
    }
}
