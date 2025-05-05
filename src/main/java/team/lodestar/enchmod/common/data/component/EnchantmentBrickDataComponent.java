package team.lodestar.enchmod.common.data.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.network.chat.*;
import net.minecraft.resources.*;
import net.minecraft.tags.*;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.*;
import net.minecraft.world.item.enchantment.*;
import org.jetbrains.annotations.*;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;

import java.util.*;
import java.util.function.*;

public record EnchantmentBrickDataComponent(List<Optional<EnchantmentBrick>> entries, int capacity) implements TooltipComponent, TooltipProvider {

    public static final Codec<EnchantmentBrickDataComponent> CODEC = RecordCodecBuilder.create(obj ->
            obj.group(
                    EnchantmentBrick.LIST_CODEC.fieldOf("entries").forGetter(EnchantmentBrickDataComponent::entries),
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

    public List<EnchantmentInstance> asEnchantmentInstances() {
        List<EnchantmentInstance> enchantments = new ArrayList<>();
        Collection<EnchantmentBrick> bricks = getBricks();

        if (bricks.isEmpty())
            return Collections.emptyList();

        Object2IntOpenHashMap<EnchantmentBrick> enchantmentsMap = new Object2IntOpenHashMap<>();
        for (EnchantmentBrick brick : bricks) {
            enchantmentsMap.addTo(brick, 1);
        }
        enchantmentsMap.forEach((brick, level) -> enchantments.add(brick.asEnchantmentInstance(level)));
        return enchantments;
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

    public List<Optional<EnchantmentBrick>> getEntries() {
        return entries;
    }
    public Collection<EnchantmentBrick> getBricks() {
        return entries.stream().filter(Optional::isPresent).map(Optional::get).toList();
    }

    public EnchantmentBrickDataComponent increaseCapacity(int amount) {
        return new EnchantmentBrickDataComponent(List.copyOf(entries), capacity + amount);
    }

    //TODO: add the cheater's pips
    /**
     * Forcefully adds a brick onto the item stack, with some sort of functionality present for when it would exceed the capacity.
     * @param brick The brick to add
     */
    public EnchantmentBrickDataComponent forceAddBrick(EnchantmentBrick brick, int level) {
        EnchantmentBrickDataComponent component = this;
        int capacity = component.capacity();
        int neededCapacity = component.occupiedCount() + brick.shapeType().getWidthInSlots() * level;
        if (capacity < neededCapacity) {
            int amount = neededCapacity - capacity;
            component = component.increaseCapacity(amount);
        }
        for (int i = 0; i < level; i++) {
            component = component.addBrick(brick);
        }
        return component;
    }

    public EnchantmentBrickDataComponent addBrick(EnchantmentBrick brick) {
        List<Optional<EnchantmentBrick>> newBricks = new ArrayList<>(entries);
        newBricks.add(Optional.of(brick));
        return new EnchantmentBrickDataComponent(Collections.unmodifiableList(newBricks), capacity);
    }

    @Override
    public void addToTooltip(Item.TooltipContext context, Consumer<Component> tooltipAdder, TooltipFlag tooltipFlag) {
        HolderLookup.Provider holderlookup$provider = context.registries();
        HolderSet<Enchantment> holderset = getTagOrEmpty(holderlookup$provider, Registries.ENCHANTMENT, EnchantmentTags.TOOLTIP_ORDER);

        Object2IntOpenHashMap<Holder<Enchantment>> enchantments = new Object2IntOpenHashMap<>();

        for (EnchantmentBrick brick : getBricks()) {
            enchantments.addTo(brick.enchantment(), 1);
        }

        for (Holder<Enchantment> holder : holderset) {
            int i = enchantments.getInt(holder);
            if (i > 0) {
                tooltipAdder.accept(Enchantment.getFullname(holder, i));
            }
        }

        for (Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.object2IntEntrySet()) {
            Holder<Enchantment> holder1 = entry.getKey();
            if (!holderset.contains(holder1)) {
                tooltipAdder.accept(Enchantment.getFullname(entry.getKey(), entry.getIntValue()));
            }
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> HolderSet<T> getTagOrEmpty(@Nullable HolderLookup.@Nullable Provider provider, ResourceKey<Registry<T>> registryKey, TagKey<T> tag) {
        if (provider != null) {
            Optional<HolderSet.Named<T>> optional = provider.lookupOrThrow(registryKey).get(tag);
            if (optional.isPresent()) {
                return optional.get();
            }
        }

        return HolderSet.direct(new Holder[0]);
    }

}