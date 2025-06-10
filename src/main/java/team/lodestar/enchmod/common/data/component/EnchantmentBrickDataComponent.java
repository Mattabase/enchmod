package team.lodestar.enchmod.common.data.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.*;
import net.minecraft.core.*;
import net.minecraft.network.chat.*;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.*;
import net.minecraft.world.item.enchantment.*;
import team.lodestar.enchmod.client.*;
import team.lodestar.enchmod.common.enchanting.*;

import java.util.*;
import java.util.function.*;

public record EnchantmentBrickDataComponent(StoredEnchantmentBelt enchantmentBelt, StoredEnchantmentBelt cursedBelt) implements TooltipComponent, TooltipProvider {

    public static final Codec<EnchantmentBrickDataComponent> CODEC = RecordCodecBuilder.create(obj ->
            obj.group(
                    StoredEnchantmentBelt.CODEC.fieldOf("enchantmentBelt").forGetter(EnchantmentBrickDataComponent::enchantmentBelt),
                    StoredEnchantmentBelt.CODEC.fieldOf("cursedBelt").forGetter(EnchantmentBrickDataComponent::cursedBelt)
            ).apply(obj, EnchantmentBrickDataComponent::new));

    public static final int MAX_SLOTS = 9;
    public static final EnchantmentBrickDataComponent EMPTY = new EnchantmentBrickDataComponent(StoredEnchantmentBelt.EMPTY, StoredEnchantmentBelt.EMPTY);

    public EnchantmentBrickDataComponent() {
        this(StoredEnchantmentBelt.EMPTY, StoredEnchantmentBelt.EMPTY);
    }

    public ItemEnchantments asItemEnchantments() {
        ItemEnchantments.Mutable enchantments = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        Collection<EnchantmentBrick> bricks = getAllBricks();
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
        Collection<EnchantmentBrick> bricks = getAllBricks();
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

    public StoredEnchantmentBelt getEnchantmentBelt() {
        return enchantmentBelt;
    }

    public StoredEnchantmentBelt getCursedBelt() {
        return cursedBelt;
    }

    public int getOccupiedEnchantmentSlotCount() {
        return getEnchantmentBelt().getOccupiedSlots();
    }

    public int getOccupiedCursedSlotCount() {
        return cursedBelt.getOccupiedSlots();
    }

    public int getEnchantmentLevel(Holder<Enchantment> enchantment) {
        return asItemEnchantments().getLevel(enchantment);
    }

    public int getTotalCapacity() {
        return enchantmentBelt.getCapacity() + cursedBelt.getCapacity();
    }

    public int getEnchantmentCapacity() {
        return enchantmentBelt.getCapacity();
    }

    public int getCurseCapacity() {
        return cursedBelt.getCapacity();
    }

    public boolean isEmpty() {
        return getOccupiedEnchantmentSlotCount() == 0;
    }

    public boolean hasEnchantment(Holder<Enchantment> enchantment) {
        return getEnchantmentLevel(enchantment) > 0;
    }

    public boolean hasEnchantments() {
        return !getEnchantmentBricks().isEmpty();
    }

    public List<EnchantmentBrick> getEnchantmentBricks() {
        return enchantmentBelt.getEnchantmentBricks();
    }

    public boolean hasCurses() {
        return !getCursedBricks().isEmpty();
    }

    public List<EnchantmentBrick> getCursedBricks() {
        return enchantmentBelt.getCurseBricks();
    }

    public List<EnchantmentBrick> getAllBricks() {
        Collection<EnchantmentBrick> bricks = new ArrayList<>(getEnchantmentBricks());
        bricks.addAll(getCursedBricks());
        return new ArrayList<>(bricks);
    }

    public EnchantmentBrickDataComponent increaseCapacity(boolean isCurse, int amount) {
        var enchantmentBelt = getEnchantmentBelt();
        var cursedBelt = getCursedBelt();
        if (isCurse) {
            cursedBelt = cursedBelt.increaseCapacity(amount);
        } else {
            enchantmentBelt = enchantmentBelt.increaseCapacity(amount);
        }
        return new EnchantmentBrickDataComponent(enchantmentBelt, cursedBelt);
    }

    //TODO: add the cheater's pips

    /**
     * Forcefully adds a brick onto the item stack, with some sort of functionality present for when it would exceed the capacity.
     *
     * @param brick The brick to add
     */
    public EnchantmentBrickDataComponent forceAddBrick(EnchantmentBrick brick, int level) {
        EnchantmentBrickDataComponent component = this;
        boolean isCurse = brick.isCurse();
        int capacity = isCurse ? getCursedBelt().getCapacity() : getEnchantmentBelt().getCapacity();
        int occupied = isCurse ? component.getOccupiedCursedSlotCount() : component.getOccupiedEnchantmentSlotCount();
        int neededCapacity = occupied + brick.shapeType().getWidthInSlots() * level;
        if (capacity < neededCapacity) {
            int amount = neededCapacity - capacity;
            component = component.increaseCapacity(isCurse, amount);
        }
        for (int i = 0; i < level; i++) {
            component = component.addBrick(brick);
        }
        return component;
    }

    public EnchantmentBrickDataComponent addBrick(EnchantmentBrick brick) {
        if (brick.isCurse()) {
            return new EnchantmentBrickDataComponent(getEnchantmentBelt(), getCursedBelt().addBrick(brick));
        }
        return new EnchantmentBrickDataComponent(getEnchantmentBelt().addBrick(brick), getCursedBelt());
    }

    public EnchantmentBrickDataComponent wedgeBrick(EnchantmentBrick brick, int slot) {
        if (brick.isCurse()) {
            return new EnchantmentBrickDataComponent(getEnchantmentBelt(), getCursedBelt().wedgeBrick(brick, slot));
        }
        return new EnchantmentBrickDataComponent(getEnchantmentBelt().wedgeBrick(brick, slot), getCursedBelt());
    }

    public EnchantmentBrickDataComponent removeBrick(boolean cursed, int slot) {
        if (cursed) {
            return new EnchantmentBrickDataComponent(getEnchantmentBelt(), getCursedBelt().removeBrick(slot));
        }
        return new EnchantmentBrickDataComponent(getEnchantmentBelt().removeBrick(slot), getCursedBelt());
    }


    @Override
    public void addToTooltip(Item.TooltipContext context, Consumer<Component> tooltipAdder, TooltipFlag tooltipFlag) {
        var level = context.level();
        if (level != null && level.isClientSide) { //TODO: hopefully this is fine? The code below is dangerous for the server, so
            ItemEnchantmentBricksTooltipComponent.addToTooltip(this, context, tooltipAdder, tooltipFlag);
        }
    }
}