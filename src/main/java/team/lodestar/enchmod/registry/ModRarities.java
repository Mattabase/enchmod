package team.lodestar.enchmod.registry;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.Rarity;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;

import java.util.function.UnaryOperator;

public class ModRarities {
    public static final EnumProxy<Rarity> CURSED_RARITY_ENUM_PROXY = new EnumProxy<>(
            Rarity.class, 4, "enchmod:cursed", (UnaryOperator<Style>) style -> style.withColor(ChatFormatting.DARK_RED)
    );
}
