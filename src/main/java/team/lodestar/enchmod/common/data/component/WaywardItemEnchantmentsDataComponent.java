package team.lodestar.enchmod.common.data.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.*;
import net.minecraft.core.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.*;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.*;
import net.minecraft.world.item.enchantment.*;
import team.lodestar.enchmod.common.enchanting.*;
import team.lodestar.enchmod.common.enchanting.conversion.EnchantmentConversion;
import team.lodestar.enchmod.core.handlers.enchantment.EnchantmentComponentHandler;
import team.lodestar.enchmod.registry.ModDataComponents;

import java.util.*;
import java.util.function.*;

public record WaywardItemEnchantmentsDataComponent(StoredEnchantmentBelt enchantments, StoredEnchantmentBelt cursedEnchantments,
                                                   Object2IntOpenHashMap<Holder<Enchantment>> curses,
                                                   Object2IntOpenHashMap<Holder<Enchantment>> boons) implements TooltipProvider {

    private static final Codec<Object2IntOpenHashMap<Holder<Enchantment>>> ENCHANTMENT_LIST_CODEC = Codec.unboundedMap(Enchantment.CODEC, ItemEnchantments.LEVEL_CODEC)
            .xmap(Object2IntOpenHashMap::new, Function.identity());
    public static final StreamCodec<RegistryFriendlyByteBuf, Object2IntOpenHashMap<Holder<Enchantment>>> STREAM_ENCHANTMENT_LIST_CODEC =
            ByteBufCodecs.map(Object2IntOpenHashMap::new, Enchantment.STREAM_CODEC, ByteBufCodecs.VAR_INT);

    public static final Codec<WaywardItemEnchantmentsDataComponent> CODEC = RecordCodecBuilder.create(obj ->
            obj.group(
                    StoredEnchantmentBelt.CODEC.optionalFieldOf("enchantments", StoredEnchantmentBelt.EMPTY).forGetter(WaywardItemEnchantmentsDataComponent::enchantments),
                    StoredEnchantmentBelt.CODEC.optionalFieldOf("cursedEnchantments", StoredEnchantmentBelt.EMPTY).forGetter(WaywardItemEnchantmentsDataComponent::cursedEnchantments),
                    ENCHANTMENT_LIST_CODEC.optionalFieldOf("curses", new Object2IntOpenHashMap<>()).forGetter(WaywardItemEnchantmentsDataComponent::curses),
                    ENCHANTMENT_LIST_CODEC.optionalFieldOf("boons", new Object2IntOpenHashMap<>()).forGetter(WaywardItemEnchantmentsDataComponent::boons)
            ).apply(obj, WaywardItemEnchantmentsDataComponent::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, WaywardItemEnchantmentsDataComponent> STREAM_CODEC =
            StreamCodec.composite(
                    StoredEnchantmentBelt.STREAM_CODEC, WaywardItemEnchantmentsDataComponent::enchantments,
                    StoredEnchantmentBelt.STREAM_CODEC, WaywardItemEnchantmentsDataComponent::cursedEnchantments,
                    STREAM_ENCHANTMENT_LIST_CODEC, WaywardItemEnchantmentsDataComponent::curses,
                    STREAM_ENCHANTMENT_LIST_CODEC, WaywardItemEnchantmentsDataComponent::boons,
                    WaywardItemEnchantmentsDataComponent::new
            );


    public static final int MAX_SLOTS = 9;
    public static final WaywardItemEnchantmentsDataComponent EMPTY = new WaywardItemEnchantmentsDataComponent();

    public WaywardItemEnchantmentsDataComponent(StoredEnchantmentBelt enchantments, StoredEnchantmentBelt cursedEnchantments) {
        this(enchantments, cursedEnchantments, new Object2IntOpenHashMap<>(), new Object2IntOpenHashMap<>());
    }

    public WaywardItemEnchantmentsDataComponent() {
        this(StoredEnchantmentBelt.EMPTY, StoredEnchantmentBelt.EMPTY);
    }

    public static void redirectEnchanting(ItemStack stack, Holder<Enchantment> enchantment, int enchantmentLevel) {
        Optional<Holder<Enchantment>> conversion = EnchantmentConversion.tryFindAppropriateEnchantment(stack, enchantment);
        var appliedEnchantment = conversion.orElse(enchantment);
        var component = stack.getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS.get(), WaywardItemEnchantmentsDataComponent.EMPTY);
        component = component.forceAddBrick(stack, EnchantmentBrick.getEnchantmentBrick(appliedEnchantment), enchantmentLevel);
        EnchantmentComponentHandler.setEnchantmentComponentItemData(stack, component);
    }

    public ItemEnchantments asItemEnchantments() {
        var mutable = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        Object2IntOpenHashMap<Holder<Enchantment>> enchantments = getAllEnchantments();
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.object2IntEntrySet()) {
            mutable.set(entry.getKey(), entry.getIntValue());
        }

        return mutable.toImmutable();
    }

    public void fillIntoItemEnchantments(ItemEnchantments.Mutable enchantmentsMutable) {
        enchantmentsMutable.removeIf(e -> true);
        ItemEnchantments enchantments = asItemEnchantments();

        for (Holder<Enchantment> key : enchantments.keySet())
            enchantmentsMutable.set(key, enchantments.getLevel(key));
    }

    public int getOccupiedEnchantmentSlots() {
        return enchantments().getOccupiedSlots();
    }

    public int getOccupiedCursedSlots() {
        return cursedEnchantments.getOccupiedSlots();
    }

    public boolean hasEnchantment(Holder<Enchantment> enchantment) {
        return getEnchantmentLevel(enchantment) > 0;
    }

    public boolean hasEnchantments() {
        return !getAllEnchantments().isEmpty();
    }

    public int getEnchantmentLevel(Holder<Enchantment> enchantment) {
        return getAllEnchantments().getInt(enchantment);
    }

    public int getTotalCapacity() {
        return enchantments.getCapacity() + cursedEnchantments.getCapacity();
    }

    public int getEnchantmentBeltCapacity() {
        return enchantments.getCapacity();
    }

    public int getCursedBeltCapacity() {
        return cursedEnchantments.getCapacity();
    }

    public WaywardItemEnchantmentsDataComponent setEnchantmentBeltCapacity(int capacity) {
        return new WaywardItemEnchantmentsDataComponent(enchantments.setCapacity(capacity), cursedEnchantments, curses, boons);
    }

    public WaywardItemEnchantmentsDataComponent setCursedBeltCapacity(int capacity) {
        return new WaywardItemEnchantmentsDataComponent(enchantments, cursedEnchantments.setCapacity(capacity), curses, boons);
    }


    public boolean isEmpty() {
        return getOccupiedEnchantmentSlots() == 0;
    }

    public List<EnchantmentBrick> getEnchantmentBricks() {
        return enchantments.getEnchantmentBricks();
    }

    public Object2IntOpenHashMap<Holder<Enchantment>> getVisibleEnchantments() {
        return getAllEnchantments(false);
    }

    public Object2IntOpenHashMap<Holder<Enchantment>> getAllEnchantments() {
        return getAllEnchantments(true);
    }

    public Object2IntOpenHashMap<Holder<Enchantment>> getAllEnchantments(boolean includeBoons) {
        Object2IntOpenHashMap<Holder<Enchantment>> result = new Object2IntOpenHashMap<>(curses());
        for (EnchantmentBrick brick : enchantments.getEnchantmentBricks()) {
            result.addTo(brick.enchantment(), 1);
        }
        for (EnchantmentBrick brick : cursedEnchantments.getEnchantmentBricks()) {
            result.addTo(brick.enchantment(), 1);
        }
        if (includeBoons) {
            boons.forEach(result::addTo);
        }
        return result;
    }


    public WaywardItemEnchantmentsDataComponent applyBoons(ItemStack stack) {
        return applyBoons(stack, getEnchantmentBeltCapacity());
    }

    public WaywardItemEnchantmentsDataComponent applyBoons(ItemStack stack, int magicLevel) {
        var boons = EnchantmentBoon.findValidBoons(stack, magicLevel);
        return applyBoons(boons);
    }

    public WaywardItemEnchantmentsDataComponent applyBoons(ArrayList<EnchantmentBoon> addedBoons) {
        if (addedBoons.isEmpty()) {
            return this;
        }
        var boons = new Object2IntOpenHashMap<>(boons());

        for (EnchantmentBoon addedBoon : addedBoons) {
            boons.addTo(addedBoon.enchantment(), 1);
        }
        return new WaywardItemEnchantmentsDataComponent(enchantments, cursedEnchantments, curses, boons);
    }

    public WaywardItemEnchantmentsDataComponent increaseEnchantmentCapacity(ItemStack stack, int amount) {
        int capacity = getEnchantmentBeltCapacity();
        var result = new WaywardItemEnchantmentsDataComponent(enchantments().increaseCapacity(amount), cursedEnchantments(), curses(), boons());
        for (int i = 0; i < amount; i++) {
            result = result.applyBoons(stack, capacity + i + 1);
        }
        return result;
    }

    /**
     * Forcefully adds a brick onto the item stack, increasing capacity even past the natural gainLimit if needed.
     * This should only ever be called by exterior means, such as the enchant command or other mods.
     *
     * @param brick The brick to add
     */
    public WaywardItemEnchantmentsDataComponent forceAddBrick(ItemStack stack, EnchantmentBrick brick, int level) {
        WaywardItemEnchantmentsDataComponent component = this;
        int capacity = getEnchantmentBeltCapacity();
        int occupied = getOccupiedEnchantmentSlots();
        if (!brick.isCurse()) {
            int neededCapacity = occupied + brick.shape().getWidthInSlots() * level;
            if (capacity < neededCapacity) {
                int amount = neededCapacity - capacity;
                component = component.increaseEnchantmentCapacity(stack, amount);
            }
        }
        for (int i = 0; i < level; i++) {
            component = component.addBrick(brick);
        }
        return component;
    }

    public WaywardItemEnchantmentsDataComponent addBrick(EnchantmentBrick brick) {
        WaywardItemEnchantmentsDataComponent result;
        if (brick.isCurse()) {
            result = addCurse(brick);
        } else {
            var enchantments = enchantments();
            var cursedEnchantments = cursedEnchantments();
            if (enchantments().canFit(brick)) {
                enchantments = enchantments.addBrick(brick);
            } else if (cursedEnchantments().canFit(brick)) {
                cursedEnchantments = cursedEnchantments.addBrick(brick);
            } else {
                //As a fallback, force it into the default belt :33333
                enchantments = enchantments.addBrick(brick);
            }
            result = new WaywardItemEnchantmentsDataComponent(enchantments, cursedEnchantments, curses(), boons());
        }
        return result;
    }

    public WaywardItemEnchantmentsDataComponent addBricks(Collection<EnchantmentBrick> brick, boolean cursed) {
        WaywardItemEnchantmentsDataComponent result;
        if (cursed) {
            var cursedEnchantments = cursedEnchantments().addBricks(brick);
            result = new WaywardItemEnchantmentsDataComponent(enchantments(), cursedEnchantments, curses(), boons());
        } else {
            var enchantments = enchantments().addBricks(brick);
            result = new WaywardItemEnchantmentsDataComponent(enchantments, cursedEnchantments(), curses(), boons());
        }
        return result;
    }

    public WaywardItemEnchantmentsDataComponent wedgeBrick(EnchantmentBrick brick, boolean cursed, int slot) {
        WaywardItemEnchantmentsDataComponent result;
        if (cursed) {
            var cursedEnchantments = cursedEnchantments().wedgeBrick(brick, slot);
            result = new WaywardItemEnchantmentsDataComponent(enchantments(), cursedEnchantments, curses(), boons());
        } else {
            var enchantments = enchantments().wedgeBrick(brick, slot);
            result = new WaywardItemEnchantmentsDataComponent(enchantments, cursedEnchantments(), curses(), boons());
        }
        return result;
    }

    public WaywardItemEnchantmentsDataComponent removeBrick(boolean cursed, int slot) {
        WaywardItemEnchantmentsDataComponent result;
        if (cursed) {
            var cursedEnchantments = cursedEnchantments().removeBrick(slot);
            result = new WaywardItemEnchantmentsDataComponent(enchantments(), cursedEnchantments, curses(), boons());
        } else {
            var enchantments = enchantments().removeBrick(slot);
            result = new WaywardItemEnchantmentsDataComponent(enchantments, cursedEnchantments(), curses(), boons());
        }
        return result;
    }

    public WaywardItemEnchantmentsDataComponent addCurse(EnchantmentBrick curse) {
        var cursedEnchantments = cursedEnchantments();
        var curses = new Object2IntOpenHashMap<>(curses());
        int addedCapacity = curse.shape().getWidthInSlots();
        cursedEnchantments = cursedEnchantments.increaseCapacity(addedCapacity);
        curses.addTo(curse.enchantment(), 1);
        return new WaywardItemEnchantmentsDataComponent(enchantments(), cursedEnchantments, curses, boons());
    }

    public WaywardItemEnchantmentsDataComponent setCurses(Object2IntOpenHashMap<Holder<Enchantment>> newCurses) {
        return new WaywardItemEnchantmentsDataComponent(enchantments(), cursedEnchantments, newCurses, boons());
    }

    public WaywardItemEnchantmentsDataComponent removeCurse(EnchantmentBrick curse) {
        Holder<Enchantment> enchantment = curse.enchantment();
        if (!curses.containsKey(enchantment)) {
            throw new UnsupportedOperationException("Enchantment data does not actually contain curse: " + enchantment + " which is somehow in the process of being removed");
        }
        var cursedEnchantments = cursedEnchantments();
        var curses = new Object2IntOpenHashMap<>(curses());
        int removedCapacity = curse.shape().getWidthInSlots();
        cursedEnchantments = cursedEnchantments.decreaseCapacity(removedCapacity);
        curses.addTo(enchantment, -1);
        return new WaywardItemEnchantmentsDataComponent(enchantments(), cursedEnchantments, curses, boons());
    }

    /**
     * Limits the level of a specified enchantment on the effectType
     *
     * @param enchantment The enchantment to reduce
     * @param level       The level which to stop at
     * @return The effectType with the specified enchantment reduced
     */
    public WaywardItemEnchantmentsDataComponent limitEnchantment(Holder<Enchantment> enchantment, int level) {
        var component = this;

        while (true) {
            int existingLevel = component.getEnchantmentLevel(enchantment);
            if (existingLevel > level) {
                component = component.removeEnchantment(enchantment);
            } else {
                break;
            }
        }
        return component;
    }

    public WaywardItemEnchantmentsDataComponent removeEnchantment(Holder<Enchantment> enchantment) {
        var enchantments = enchantments();
        int index = enchantments.getEnchantmentIndex(enchantment);
        if (index != -1) {
            enchantments = enchantments().removeBrick(index);
            return new WaywardItemEnchantmentsDataComponent(enchantments, cursedEnchantments(), curses(), boons());
        }
        var cursedEnchantments = cursedEnchantments();
        index = cursedEnchantments.getEnchantmentIndex(enchantment);
        if (index != -1) {
            cursedEnchantments = cursedEnchantments.removeBrick(index);
            return new WaywardItemEnchantmentsDataComponent(enchantments, cursedEnchantments, curses(), boons());
        }
        var curses = new Object2IntOpenHashMap<>(curses());
        if (curses.containsKey(enchantment)) {
            curses.addTo(enchantment, -1);
            return new WaywardItemEnchantmentsDataComponent(enchantments, cursedEnchantments, curses, boons());
        }

        var boons = new Object2IntOpenHashMap<>(boons());
        if (boons.containsKey(enchantment)) {
            boons.addTo(enchantment, -1);
        }
        return new WaywardItemEnchantmentsDataComponent(enchantments, cursedEnchantments, curses, boons);
    }

    public WaywardItemEnchantmentsDataComponent removeAllBricks() {
        return new WaywardItemEnchantmentsDataComponent(enchantments().removeAllBricks(), cursedEnchantments().removeAllBricks(), curses(), boons());
    }

    @Override
    public void addToTooltip(Item.TooltipContext context, Consumer<Component> tooltipAdder, TooltipFlag tooltipFlag) {
    }
}