package team.lodestar.enchmod.common.enchanting.value_display.data;

import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;

public record DisplayedEnchantmentValue(Holder<Enchantment> enchantment, String id, float baseValue, float value) {

}
