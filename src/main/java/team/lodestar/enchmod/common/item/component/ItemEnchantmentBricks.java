package team.lodestar.enchmod.common.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;
import team.lodestar.enchmod.common.ModUtils;
import team.lodestar.enchmod.listeners.NewEnchantmentDataReloadListener;

import java.util.*;

public record ItemEnchantmentBricks(List<Optional<EnchantmentBrick>> entries, int capacity) implements TooltipComponent {

    public static final int MAX_SLOTS = 9;
    public static final ItemEnchantmentBricks EMPTY = new ItemEnchantmentBricks(Collections.emptyList(), 0);

    private static final Codec<List<Optional<EnchantmentBrick>>> BRICKS_CODEC = ModUtils.optionalCodec(ResourceLocation.CODEC)
        .listOf()
        .xmap(list -> list
                .stream()
                .map(optional ->
                    optional.map(loc -> NewEnchantmentDataReloadListener.getEnchantmentShape(ResourceKey.create(Registries.ENCHANTMENT, loc))
                    )
                ).toList(),
            bricks ->
                bricks.stream()
                    .map(optional ->
                        optional.map(ench ->
                            ench.enchantment().unwrapKey().orElseThrow().location()
                        )
                    ).toList());

    public static final Codec<ItemEnchantmentBricks> CODEC = RecordCodecBuilder.create(instance ->
        instance.group(
            BRICKS_CODEC.fieldOf("entries").forGetter(ItemEnchantmentBricks::entries),
            Codec.INT.fieldOf("capacity").forGetter(ItemEnchantmentBricks::capacity)
        ).apply(instance, ItemEnchantmentBricks::new));

    public Collection<EnchantmentBrick> getBricks() {
        return entries.stream().filter(Optional::isPresent).map(Optional::get).toList();
    }

    public int occupiedCount() {
        return entries.stream().filter(Optional::isPresent).map(o -> o.get().shapeType().getWidthInSlots()).reduce(0, Integer::sum);
    }

    public ItemEnchantmentBricks increaseCapacity(int amount) {
        List<Optional<EnchantmentBrick>> newBricks = new ArrayList<>(entries);
        newBricks.add(Optional.empty());

        return new ItemEnchantmentBricks(Collections.unmodifiableList(newBricks), capacity + amount);
    }

    public ItemEnchantmentBricks withBrickRemoved(int index) {
        List<Optional<EnchantmentBrick>> newBricks = new ArrayList<>(entries);
        newBricks.remove(index);

        return new ItemEnchantmentBricks(Collections.unmodifiableList(newBricks), capacity);
    }

    public ItemEnchantmentBricks addBrick(EnchantmentBrick brick) {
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

        return new ItemEnchantmentBricks(Collections.unmodifiableList(newBricks), capacity);
    }

    public ItemEnchantmentBricks addBrickAt(EnchantmentBrick brick, int index) {
        List<Optional<EnchantmentBrick>> newBricks = new ArrayList<>(entries);
        newBricks.add(index, Optional.of(brick));

        return new ItemEnchantmentBricks(Collections.unmodifiableList(newBricks), capacity);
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

    public int getEnchantmentLevel(Holder<Enchantment> enchantment) {
        return asItemEnchantments().getLevel(enchantment);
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
}
