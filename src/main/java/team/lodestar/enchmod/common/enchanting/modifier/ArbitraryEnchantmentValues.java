package team.lodestar.enchmod.common.enchanting.modifier;

import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.List;
import java.util.stream.Stream;

public record ArbitraryEnchantmentValues(List<ArbitraryEnchantmentValue> values) {

    public ArbitraryEnchantmentValues fuse(ArbitraryEnchantmentValues other) {
        List<ArbitraryEnchantmentValue> copy = Stream.concat(values().stream(), other.values().stream()).toList();
        return new ArbitraryEnchantmentValues(copy);
    }

    public ArbitraryEnchantmentValue get(int index) {
        return values().get(index);
    }

    public boolean isEmpty() {
        return values().isEmpty();
    }

    public int size() {
        return values().size();
    }

    public record ArbitraryEnchantmentValue(Holder<Enchantment> enchantment, String id, float baseValue, float value) {

    }
}
