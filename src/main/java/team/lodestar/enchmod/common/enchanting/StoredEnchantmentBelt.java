package team.lodestar.enchmod.common.enchanting;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;

import java.util.*;

public class StoredEnchantmentBelt {

    //Empty Optional - empty slot
    //Present Optional with Empty Optional Brick - occupied by another brick
    //Present Optional with Present Optional Brick - occupied by a brick

    public static final Codec<StoredEnchantmentBelt> CODEC = RecordCodecBuilder.create(obj ->
            obj.group(
                    EnchantmentBrickStorage.LIST_CODEC.fieldOf("enchantments").forGetter(StoredEnchantmentBelt::getStoredEnchantments),
                    Codec.INT.fieldOf("capacity").forGetter(StoredEnchantmentBelt::getCapacity)
            ).apply(obj, StoredEnchantmentBelt::new));

    public static final StoredEnchantmentBelt EMPTY = new StoredEnchantmentBelt(Collections.emptyList(), 0);

    protected final List<Optional<EnchantmentBrickStorage>> enchantments;
    private final int capacity;

    public StoredEnchantmentBelt(List<Optional<EnchantmentBrickStorage>> enchantments, int capacity) {
        this.enchantments = enchantments.stream().filter(e -> e.isEmpty() || !e.get().isSlotExtension()).toList();
        this.capacity = capacity;
    }

    public List<Optional<EnchantmentBrickStorage>> getStoredEnchantments() {
        return enchantments;
    }

    public List<EnchantmentBrick> getEnchantmentBricks() {
        return getStoredEnchantments().stream()
                .filter(Optional::isPresent)
                .map(Optional::get)
                .map(EnchantmentBrickStorage::getEnchantment)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();
    }

    public int getCapacity() {
        return capacity;
    }

    public int getOccupiedSlots() {
        return getStoredEnchantments().stream()
                .filter(Optional::isPresent)
                .map(Optional::get)
                .map(EnchantmentBrickStorage::getShapeType)
                .map(EnchantmentBrick.BrickShape::getWidthInSlots)
                .mapToInt(Integer::intValue)
                .sum();
    }

    public boolean isEmpty() {
        return getOccupiedSlots() == 0;
    }

    public StoredEnchantmentBelt increaseCapacity(int amount) {
        return new StoredEnchantmentBelt(List.copyOf(enchantments), capacity + amount);
    }

    public StoredEnchantmentBelt forceAddBrick(EnchantmentBrick brick, int level) {
        StoredEnchantmentBelt component = this;
        int capacity = component.getCapacity();
        int neededCapacity = component.getOccupiedSlots() + brick.shape().getWidthInSlots() * level;
        if (capacity < neededCapacity) {
            int amount = neededCapacity - capacity;
            component = component.increaseCapacity(amount);
        }
        for (int i = 0; i < level; i++) {
            component = component.addBrick(brick);
        }
        return component;
    }

    public StoredEnchantmentBelt addBrick(EnchantmentBrick brick) {
        return wedgeBrick(brick, enchantments.size());
    }

    public StoredEnchantmentBelt wedgeBrick(EnchantmentBrick brick, int slot) {
        ArrayList<Optional<EnchantmentBrickStorage>> newBricks = new ArrayList<>(enchantments);
        while (newBricks.size() <= slot) {
            newBricks.add(Optional.empty());
        }
        newBricks.set(slot, Optional.of(new EnchantmentBrickStorage(brick)));
        return new StoredEnchantmentBelt(Collections.unmodifiableList(newBricks), capacity);
    }

    public StoredEnchantmentBelt removeBrick(int slot) {
        ArrayList<Optional<EnchantmentBrickStorage>> newBricks = new ArrayList<>(enchantments);
        if (slot < 0 || slot >= newBricks.size()) {
            return this; // Invalid slot, return unchanged
        }
        newBricks.set(slot, Optional.empty());
        return new StoredEnchantmentBelt(Collections.unmodifiableList(newBricks), capacity);
    }
}