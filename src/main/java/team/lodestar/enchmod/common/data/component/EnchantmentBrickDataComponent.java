package team.lodestar.enchmod.common.data.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;

import java.util.*;
import java.util.stream.Stream;

public record EnchantmentBrickDataComponent(List<Optional<EnchantmentBrick>> entries, int capacity) implements TooltipComponent {

    public static final Codec<EnchantmentBrickDataComponent> CODEC = RecordCodecBuilder.create(obj ->
            obj.group(
                    EnchantmentBrick.LIST.fieldOf("entries").forGetter(EnchantmentBrickDataComponent::entries),
                    Codec.INT.fieldOf("capacity").forGetter(EnchantmentBrickDataComponent::capacity)
            ).apply(obj, EnchantmentBrickDataComponent::new));

    public static final int MAX_SLOTS = 9;
    public static final EnchantmentBrickDataComponent EMPTY = new EnchantmentBrickDataComponent(Collections.emptyList(), 0);

    public int occupiedCount() {
        return entries.stream().filter(Optional::isPresent).map(o -> o.get().shapeType().getWidthInSlots()).reduce(0, Integer::sum);
    }

    public int getEnchantmentLevel(Holder<Enchantment> enchantment) {
        return asItemEnchantments().getLevel(enchantment);
    }

    public boolean hasEnchantment(Holder<Enchantment> enchantment) {
        return getEnchantmentLevel(enchantment) > 0;
    }

    public ItemEnchantments asItemEnchantments() {
        ItemEnchantments.Mutable enchantments = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        Collection<EnchantmentBrick> bricks = getBricks();

        if (bricks.isEmpty())
            return enchantments.toImmutable();

        for (EnchantmentBrick brick : bricks) {
            if (!enchantments.keySet().contains(brick.enchantment()))
                enchantments.set(brick.enchantment(), 1);
            else
                enchantments.set(brick.enchantment(), enchantments.getLevel(brick.enchantment()) + 1);
        }

        return enchantments.toImmutable();
    }

    public void fillIntoItemEnchantments(ItemEnchantments.Mutable enchantmentsMutable) {
        enchantmentsMutable.removeIf(e -> true);
        ItemEnchantments enchantments = asItemEnchantments();

        for (Holder<Enchantment> key : enchantments.keySet())
            enchantmentsMutable.set(key, enchantments.getLevel(key));
    }

    public boolean isEmpty() {
        return occupiedCount() == 0;
    }

    public boolean hasEnchantments() {
        return entries.stream().anyMatch(Optional::isPresent);
    }

    public Collection<EnchantmentBrick> getBricks() {
        return entries.stream().filter(Optional::isPresent).map(Optional::get).toList();
    }

    public EnchantmentBrickDataComponent increaseCapacity(int amount) {
        List<Optional<EnchantmentBrick>> newBricks = new ArrayList<>(entries);
        newBricks.add(Optional.empty());

        return new EnchantmentBrickDataComponent(Collections.unmodifiableList(newBricks), capacity + amount);
    }

    public EnchantmentBrickDataComponent withBrickRemoved(int index) {
        List<Optional<EnchantmentBrick>> newBricks = new ArrayList<>(entries);
        newBricks.remove(index);

        return new EnchantmentBrickDataComponent(Collections.unmodifiableList(newBricks), capacity);
    }

    public EnchantmentBrickDataComponent addBrick(EnchantmentBrick brick) {
        List<Optional<EnchantmentBrick>> newBricks = new ArrayList<>(entries);

        outer:
        for (int i = 0; i < entries.size(); i++) {
            for (int j = i; j < i + brick.shapeType().getWidthInSlots(); j++) {
                if (j >= entries.size() || entries.get(j).isPresent()) {
                    i = j;
                    continue outer;
                }
            }

            for (int j = 0; j < brick.shapeType().getWidthInSlots(); j++)
                newBricks.remove(i); // clear out empty slots

            newBricks.add(i, Optional.of(brick));
            break;
        }

        return new EnchantmentBrickDataComponent(Collections.unmodifiableList(newBricks), capacity);
    }

    public EnchantmentBrickDataComponent addBrickAt(EnchantmentBrick brick, int index) {
        List<Optional<EnchantmentBrick>> newBricks = new ArrayList<>(entries);
        newBricks.add(index, Optional.of(brick));

        return new EnchantmentBrickDataComponent(Collections.unmodifiableList(newBricks), capacity);
    }
}