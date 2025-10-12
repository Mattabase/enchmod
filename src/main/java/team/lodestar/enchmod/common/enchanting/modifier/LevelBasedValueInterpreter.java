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
import team.lodestar.enchmod.common.enchanting.modifier.EnchantmentEffectComponentValueInterpreter.OperationType;

import java.util.Optional;

public record LevelBasedValueInterpreter(String id, OperationType type, float base, Optional<Holder<Attribute>> baseAttribute) {

    public static final Codec<LevelBasedValueInterpreter> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("id").forGetter(LevelBasedValueInterpreter::id),
            OperationType.CODEC.fieldOf("type").forGetter(LevelBasedValueInterpreter::type),
            Codec.FLOAT.fieldOf("base").forGetter(LevelBasedValueInterpreter::base),
            Attribute.CODEC.optionalFieldOf("baseAttribute").forGetter(LevelBasedValueInterpreter::baseAttribute)
    ).apply(instance, LevelBasedValueInterpreter::new));

    public ArbitraryEnchantmentValues.ArbitraryEnchantmentValue process(Player player, ItemStack stack, Holder<Enchantment> enchantment, LevelBasedValue value, int enchantmentLevel) {
        float baseValue = baseAttribute.map(a -> EnchantmentValueHelper.getBaseValue(player, stack, a)).orElse(base);
        return new ArbitraryEnchantmentValues.ArbitraryEnchantmentValue(enchantment, id, baseValue, type.apply(baseValue, value.calculate(enchantmentLevel)));
    }

}
