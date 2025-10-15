package team.lodestar.enchmod.common.enchanting.modifier;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

public final class DisplayedEnchantmentValues {
    private ArrayList<DisplayedEnchantmentValue> values;

    public DisplayedEnchantmentValues(List<DisplayedEnchantmentValue> values) {
        this.values = new ArrayList<>(values);
    }

    public void fuse(DisplayedEnchantmentValues other) {
        List<DisplayedEnchantmentValue> copy = Stream.concat(getValues().stream(), other.getValues().stream()).toList();
        values = new ArrayList<>(copy);
    }

    public void add(DisplayedEnchantmentValue value) {
        values.add(value);
    }

    public void addAll(DisplayedEnchantmentValue value) {
        values.add(value);
    }

    public DisplayedEnchantmentValues remove(int... indices) {
        var mutable = new ArrayList<>(values);
        for (int index : indices) {
            mutable.remove(index);
        }
        return new DisplayedEnchantmentValues(Collections.unmodifiableList(mutable));
    }

    public DisplayedEnchantmentValue get(int index) {
        return getValues().get(index);
    }

    public boolean isEmpty() {
        return getValues().isEmpty();
    }

    public int size() {
        return getValues().size();
    }

    public List<DisplayedEnchantmentValue> getValues() {
        return values;
    }
}
