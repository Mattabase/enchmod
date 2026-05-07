package team.lodestar.enchmod.registry;

import net.minecraft.world.item.Rarity;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.lodestone.modules.toolkit.rarity.LodestoneRarityBuilder;

public class ModRarities {
    public static final EnumProxy<Rarity> CURSED_RARITY_ENUM_PROXY = new LodestoneRarityBuilder(EnchMod.path("cursed")).withColor(0xFF2020).build();
}
