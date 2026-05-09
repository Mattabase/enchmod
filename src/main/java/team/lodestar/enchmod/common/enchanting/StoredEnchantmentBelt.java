package team.lodestar.enchmod.common.enchanting;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.Holder;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.enchantment.Enchantment;

import javax.annotation.Nullable;
import java.util.*;

/**
 * {@link StoredEnchantmentBelt} contains a list of enchantment bricks saved in an item's effectType
 * {@link StoredEnchantmentBelt#enchantments} contains a list of Optionals. If empty, the optional represents an empty or reserved slot.
 */
public class StoredEnchantmentBelt {

    public static final Codec<StoredEnchantmentBelt> CODEC = RecordCodecBuilder.create(obj ->
            obj.group(
                    EnchantmentBrickStorage.LIST_CODEC.fieldOf("enchantments").forGetter(StoredEnchantmentBelt::getStoredEnchantments),
                    Codec.INT.fieldOf("capacity").forGetter(StoredEnchantmentBelt::getCapacity)
            ).apply(obj, StoredEnchantmentBelt::new));

    public static final StreamCodec<ByteBuf, StoredEnchantmentBelt> STREAM_CODEC =
            StreamCodec.composite(
                    EnchantmentBrickStorage.LIST_STREAM_CODEC, StoredEnchantmentBelt::getStoredEnchantments,
                    ByteBufCodecs.VAR_INT, StoredEnchantmentBelt::getCapacity,
                    StoredEnchantmentBelt::new
            );

    public static final StoredEnchantmentBelt EMPTY = new StoredEnchantmentBelt(Collections.emptyList(), 0);

    protected final List<Optional<EnchantmentBrickStorage>> enchantments;
    private final int capacity;

    public StoredEnchantmentBelt(List<Optional<EnchantmentBrickStorage>> enchantments, int capacity) {
        this.enchantments = enchantments.stream().filter(e -> e.isEmpty() || !e.get().isInvalid()).toList(); //Keeps only real enchantments
        this.capacity = capacity;
    }

    public List<Optional<EnchantmentBrickStorage>> getStoredEnchantments() {
        return enchantments;
    }

    public List<EnchantmentBrick> getEnchantmentBricks() {
        var result = new ArrayList<EnchantmentBrick>();
        for (Optional<EnchantmentBrickStorage> optional : getStoredEnchantments()) {
            if (optional.isPresent()) {
                EnchantmentBrickStorage storage = optional.get();
                if (storage.enchantmentBrick != null) {
                    result.add(storage.enchantmentBrick);
                }
            }
        }
        if (true) {
            return result;
        }
        return getStoredEnchantments().stream()
                .filter(Optional::isPresent)
                .map(Optional::get)
                .map(EnchantmentBrickStorage::getEnchantmentBrick)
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

    public int getFreeSlots() {
        return getCapacity() - getOccupiedSlots();
    }

    public boolean isEmpty() {
        return getOccupiedSlots() == 0;
    }

    public boolean canFit(EnchantmentBrick brick) {
        return getFreeSlots() >= brick.shape().getWidthInSlots();
    }

    /**
     * Increases the enchantment capacity of the belt.
     *
     * @param amount The capacity to add
     * @return The updated belt
     */
    public StoredEnchantmentBelt increaseCapacity(int amount) {
        return new StoredEnchantmentBelt(List.copyOf(enchantments), capacity + amount);
    }

    /**
     * Decreases the enchantment capacity of the belt.
     * Do not call on the regular belt. Boons, which are tied to its capacity, are applied permanently and do not support being undone.
     *
     * @param amount The capacity to remove
     * @return The updated belt
     */
    public StoredEnchantmentBelt decreaseCapacity(int amount) {
        return new StoredEnchantmentBelt(List.copyOf(enchantments), capacity - amount);
    }

    public StoredEnchantmentBelt setCapacity(int newCapacity) {
        return new StoredEnchantmentBelt(List.copyOf(enchantments), newCapacity);
    }

    public StoredEnchantmentBelt addBrick(EnchantmentBrick brick) {
        return wedgeBrick(brick, getOccupiedSlots());
    }

    public StoredEnchantmentBelt addBricks(Collection<EnchantmentBrick> bricks) {
        var belt = this;
        for (var brick : bricks) {
            belt = belt.addBrick(brick);
        }
        return belt;
    }

    public StoredEnchantmentBelt wedgeBrick(EnchantmentBrick brick, int slot) {
        ArrayList<Optional<EnchantmentBrickStorage>> newBricks = new ArrayList<>(enchantments);
        while (newBricks.size() <= Math.max(slot, capacity - 1)) {
            newBricks.add(Optional.empty());
        }
        addBrick(newBricks, new EnchantmentBrickStorage(brick), slot);
        return new StoredEnchantmentBelt(Collections.unmodifiableList(newBricks), capacity);
    }

    public StoredEnchantmentBelt removeEnchantment(Holder<Enchantment> enchantment) {
        var index = getEnchantmentIndex(enchantment);
        if (index != -1) {
            return removeBrick(index);
        }
        return this;
    }

    public StoredEnchantmentBelt removeBrick(int slot) {
        ArrayList<Optional<EnchantmentBrickStorage>> newBricks = new ArrayList<>(enchantments);
        if (slot < 0 || slot >= newBricks.size()) {
            return this; // Invalid slot, return unchanged
        }
        newBricks.set(slot, Optional.empty());
        return new StoredEnchantmentBelt(Collections.unmodifiableList(newBricks), capacity);
    }

    public StoredEnchantmentBelt removeAllBricks() {
        return new StoredEnchantmentBelt(Collections.emptyList(), capacity);
    }

    public int getEnchantmentIndex(Holder<Enchantment> enchantment) {
        int index = -1;
        for (int i = enchantments.size() - 1; i >= 0; i--) {
            var optional = enchantments.get(i);
            if (optional.isEmpty()) {
                continue;
            }
            var storage = optional.get();
            if (storage.enchantmentBrick.getKey().equals(enchantment.getKey())) {
                index = i;
                break;
            }
        }
        return index;
    }

    private void addBrick(ArrayList<Optional<EnchantmentBrickStorage>> newBricks, @Nullable EnchantmentBrickStorage enchantment, int slot) {
        if (enchantment == null || enchantment.isInvalid()) {
            return;
        }
        var brick = enchantment.enchantmentBrick;
        newBricks.set(slot, Optional.of(new EnchantmentBrickStorage(brick)));
        for (int i = 1; i < brick.shape().getWidthInSlots(); i++) {
            int index = slot + i;
            if (newBricks.size() <= index) {
                newBricks.add(Optional.empty());
                continue;
            }
            newBricks.set(index, Optional.empty());
        }
    }
}