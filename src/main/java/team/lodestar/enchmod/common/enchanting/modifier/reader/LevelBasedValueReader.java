package team.lodestar.enchmod.common.enchanting.modifier.reader;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import team.lodestar.enchmod.common.enchanting.modifier.*;
import team.lodestar.enchmod.common.enchanting.modifier.data.*;

import java.util.Optional;

public record LevelBasedValueReader(String id, OperationType type, float base, boolean selfComparisonOnly, Optional<Holder<Attribute>> baseAttribute) {

    public static final Codec<LevelBasedValueReader> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("id").forGetter(LevelBasedValueReader::id),
            OperationType.CODEC.optionalFieldOf("type", OperationType.ADD).forGetter(LevelBasedValueReader::type),
            Codec.FLOAT.fieldOf("base").forGetter(LevelBasedValueReader::base),
            Codec.BOOL.optionalFieldOf("self_comparison_only", true).forGetter(LevelBasedValueReader::selfComparisonOnly),
            Attribute.CODEC.optionalFieldOf("base_attribute").forGetter(LevelBasedValueReader::baseAttribute)
    ).apply(instance, LevelBasedValueReader::new));

    public DisplayedEnchantmentValue process(EnchantmentModifierDataStack.Args dataStack, Holder<Enchantment> enchantment, LevelBasedValue value, int enchantmentLevel) {
        float baseValue = dataStack.getBaseValueOrDefault(this);
        float startingValue = baseValue;
        float result = type.apply(baseValue, value.calculate(enchantmentLevel));
        if (selfComparisonOnly) {
            startingValue = 0;
        }
        return new DisplayedEnchantmentValue(enchantment, id, startingValue, result);
    }

}
