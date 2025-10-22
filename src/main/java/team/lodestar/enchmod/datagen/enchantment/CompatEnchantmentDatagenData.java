package team.lodestar.enchmod.datagen.enchantment;

import net.minecraft.resources.ResourceLocation;

import static team.lodestar.enchmod.datagen.enchantment.EnchantmentDatagenDatabase.addEnchantmentKeys;

public class CompatEnchantmentDatagenData {

    public static void init() {
        addEnchantmentKeys(ResourceLocation.parse("farmersdelight:backstabbing"))
                .description("Amplifies damage when striking a target from behind.")
                .subtext("You got blood on my suit.");

        addEnchantmentKeys(ResourceLocation.parse("dungeonsdelight:ricochet"))
                .changedName("Bouncing Guillotine")
                .description("Thrown cleavers now bounce and don't have a cooldown unless they miss all bounces, each bounce increases damage dealt.")
                .subtext("Ricochet in a trench-coat");
        addEnchantmentKeys(ResourceLocation.parse("dungeonsdelight:serrated_strike"))
                .description("Cleavers inflict serrated onto struck entities causing armor piercing damage")
                .subtext("Bleed.");
    }
}
