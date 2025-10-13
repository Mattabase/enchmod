package team.lodestar.enchmod.common.enchanting.modifier;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import team.lodestar.enchmod.common.enchanting.helper.EnchantmentValueHelper;

import java.util.Optional;

public record LevelBasedValueReader(String id, OperationType type, float base, Optional<Holder<Attribute>> baseAttribute) {

    public static final Codec<LevelBasedValueReader> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("id").forGetter(LevelBasedValueReader::id),
            OperationType.CODEC.fieldOf("type").forGetter(LevelBasedValueReader::type),
            Codec.FLOAT.fieldOf("base").forGetter(LevelBasedValueReader::base),
            Attribute.CODEC.optionalFieldOf("base_attribute").forGetter(LevelBasedValueReader::baseAttribute)
    ).apply(instance, LevelBasedValueReader::new));

    public ArbitraryEnchantmentValues.ArbitraryEnchantmentValue process(Player player, ItemStack stack, Holder<Enchantment> enchantment, LevelBasedValue value, int enchantmentLevel) {
        float baseValue = baseAttribute.map(a -> EnchantmentValueHelper.getBaseValue(player, stack, a)).orElse(base);
        float wawa = enchantmentLevel == 1 ? 0 : baseValue;
        return new ArbitraryEnchantmentValues.ArbitraryEnchantmentValue(enchantment, id, wawa, type.apply(baseValue, value.calculate(enchantmentLevel)));
    }

}
