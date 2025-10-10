package team.lodestar.enchmod.common.data.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.*;
import net.minecraft.world.item.enchantment.*;
import team.lodestar.enchmod.client.tooltip.ItemEnchantmentBricksTooltipComponent;
import team.lodestar.enchmod.common.enchanting.*;
import team.lodestar.enchmod.core.listeners.EnchantmentBrickDataReloadListener;

import java.util.*;
import java.util.function.*;

public record EnchantmentBrickDataComponent(StoredEnchantmentBelt enchantmentBelt, StoredEnchantmentBelt cursedBelt, List<ResourceKey<Enchantment>> extraEnchantments) implements TooltipComponent, TooltipProvider {

    public static final Codec<EnchantmentBrickDataComponent> CODEC = RecordCodecBuilder.create(obj ->
            obj.group(
                    StoredEnchantmentBelt.CODEC.fieldOf("enchantmentBelt").forGetter(EnchantmentBrickDataComponent::enchantmentBelt),
                    StoredEnchantmentBelt.CODEC.fieldOf("cursedBelt").forGetter(EnchantmentBrickDataComponent::cursedBelt),
                    ResourceKey.codec(Registries.ENCHANTMENT).listOf().fieldOf("extraEnchantments").forGetter(EnchantmentBrickDataComponent::extraEnchantments)
            ).apply(obj, EnchantmentBrickDataComponent::new));

    public static final int MAX_SLOTS = 9;
    public static final EnchantmentBrickDataComponent EMPTY = new EnchantmentBrickDataComponent(StoredEnchantmentBelt.EMPTY, StoredEnchantmentBelt.EMPTY, Collections.emptyList());

    public EnchantmentBrickDataComponent() {
        this(StoredEnchantmentBelt.EMPTY, StoredEnchantmentBelt.EMPTY, Collections.emptyList());
    }

    public ItemEnchantments asItemEnchantments(HolderLookup.RegistryLookup<Enchantment> lookup) {
        var mutable = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        var bricks = getEnchantmentBricks();
        var extraEnchantments = extraEnchantments();
        if (bricks.isEmpty() && extraEnchantments.isEmpty()) {
            return mutable.toImmutable();
        }

        ArrayList<Holder<Enchantment>> enchantments = new ArrayList<>();
        for (EnchantmentBrick brick : bricks) {
            enchantments.add(brick.enchantment());
        }

        for (ResourceKey<Enchantment> extraEnchantment : extraEnchantments) {
            enchantments.add(lookup.get(extraEnchantment).orElseThrow());
        }
        for (Holder<Enchantment> enchantment : enchantments) {
            if (!mutable.keySet().contains(enchantment)) {
                mutable.set(enchantment, 1);
            } else {
                mutable.set(enchantment, mutable.getLevel(enchantment) + 1);
            }
        }

        return mutable.toImmutable();
    }

    public List<EnchantmentInstance> asEnchantmentInstances(HolderLookup.RegistryLookup<Enchantment> lookup) {
        List<EnchantmentInstance> enchantments = new ArrayList<>();
        var bricks = getEnchantmentBricks();
        var extraEnchantments = extraEnchantments();
        if (bricks.isEmpty() && extraEnchantments.isEmpty())
            return Collections.emptyList();

        Object2IntOpenHashMap<EnchantmentBrick> enchantmentsMap = new Object2IntOpenHashMap<>();
        for (EnchantmentBrick brick : bricks) {
            enchantmentsMap.addTo(brick, 1);
        }
        for (ResourceKey<Enchantment> extraEnchantment : extraEnchantments) {
            var holder = lookup.get(extraEnchantment).orElseThrow();
            var brick = EnchantmentBrickDataReloadListener.ENCHANTMENT_DATA.get(holder.getKey());
            enchantmentsMap.addTo(brick, 1);
        }
        enchantmentsMap.forEach((brick, level) -> enchantments.add(brick.asEnchantmentInstance(level)));
        return enchantments;
    }

    public void fillIntoItemEnchantments(HolderLookup.RegistryLookup<Enchantment> lookup, ItemEnchantments.Mutable enchantmentsMutable) {
        enchantmentsMutable.removeIf(e -> true);
        ItemEnchantments enchantments = asItemEnchantments(lookup);

        for (Holder<Enchantment> key : enchantments.keySet())
            enchantmentsMutable.set(key, enchantments.getLevel(key));
    }

    public int getOccupiedEnchantmentSlotCount() {
        return enchantmentBelt().getOccupiedSlots();
    }

    public int getOccupiedCursedSlotCount() {
        return cursedBelt.getOccupiedSlots();
    }

    public boolean hasEnchantment(HolderLookup.RegistryLookup<Enchantment> lookup, Holder<Enchantment> enchantment) {
        return getEnchantmentLevel(lookup, enchantment) > 0;
    }

    public boolean hasEnchantments() {
        return !getEnchantmentBricks().isEmpty();
    }


    public int getEnchantmentLevel(HolderLookup.RegistryLookup<Enchantment> lookup, Holder<Enchantment> enchantment) {
        return asItemEnchantments(lookup).getLevel(enchantment);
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

    public List<EnchantmentBrick> getEnchantmentBricks() {
        return enchantmentBelt.getEnchantmentBricks();
    }

    public EnchantmentBrickDataComponent increaseCapacity(boolean isCurse, int amount) {
        var enchantmentBelt = enchantmentBelt();
        var cursedBelt = cursedBelt();
        var extraEnchantments = extraEnchantments();
        if (isCurse) {
            cursedBelt = cursedBelt.increaseCapacity(amount);
        } else {
            enchantmentBelt = enchantmentBelt.increaseCapacity(amount);
        }
        return new EnchantmentBrickDataComponent(enchantmentBelt, cursedBelt, extraEnchantments);
    }

    /**
     * Forcefully adds a brick onto the item stack, increasing capacity even past the natural limit if needed.
     * This should only ever be called by exterior means, such as the enchant command or other mods.
     * @param brick The brick to add
     */
    public EnchantmentBrickDataComponent forceAddBrick(EnchantmentBrick brick, int level) {
        EnchantmentBrickDataComponent component = this;
        boolean isCurse = brick.isCurse();
        int capacity = isCurse ? cursedBelt().getCapacity() : enchantmentBelt().getCapacity();
        int occupied = isCurse ? component.getOccupiedCursedSlotCount() : component.getOccupiedEnchantmentSlotCount();
        int neededCapacity = occupied + brick.shape().getWidthInSlots() * level;
        if (capacity < neededCapacity) {
            int amount = neededCapacity - capacity;
            component = component.increaseCapacity(isCurse, amount);
        }
        for (int i = 0; i < level; i++) {
            component = component.addBrick(brick);
        }
        return component;
    }

    public EnchantmentBrickDataComponent addExtraEnchantment(Holder<Enchantment> enchantment) {
        var extraEnchantments = new ArrayList<>(extraEnchantments());
        extraEnchantments.add(enchantment.getKey());
        return new EnchantmentBrickDataComponent(enchantmentBelt(), cursedBelt(), extraEnchantments);
    }
    
    public EnchantmentBrickDataComponent addBrick(EnchantmentBrick brick) {
        if (brick.isCurse()) {
            return new EnchantmentBrickDataComponent(enchantmentBelt(), cursedBelt().addBrick(brick), extraEnchantments());
        }
        return new EnchantmentBrickDataComponent(enchantmentBelt().addBrick(brick), cursedBelt(), extraEnchantments());
    }

    public EnchantmentBrickDataComponent wedgeBrick(EnchantmentBrick brick, int slot) {
        if (brick.isCurse()) {
            return new EnchantmentBrickDataComponent(enchantmentBelt(), cursedBelt().wedgeBrick(brick, slot), extraEnchantments());
        }
        return new EnchantmentBrickDataComponent(enchantmentBelt().wedgeBrick(brick, slot), cursedBelt(), extraEnchantments());
    }

    public EnchantmentBrickDataComponent removeBrick(boolean cursed, int slot) {
        if (cursed) {
            return new EnchantmentBrickDataComponent(enchantmentBelt(), cursedBelt().removeBrick(slot), extraEnchantments());
        }
        return new EnchantmentBrickDataComponent(enchantmentBelt().removeBrick(slot), cursedBelt(), extraEnchantments());
    }

    @Override
    public void addToTooltip(Item.TooltipContext context, Consumer<Component> tooltipAdder, TooltipFlag tooltipFlag) {
        var level = context.level();
        if (level != null && level.isClientSide) {
            ItemEnchantmentBricksTooltipComponent.addToTooltip(tooltipAdder);
        }
    }
}