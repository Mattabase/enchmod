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
import team.lodestar.enchmod.registry.ModDataComponents;

import java.util.*;
import java.util.function.*;

public record EnchantmentBrickDataComponent(StoredEnchantmentBelt enchantmentBelt, StoredEnchantmentBelt cursedBelt, Object2IntOpenHashMap<Holder<Enchantment>> boons) implements TooltipProvider {

    private static final Codec<Object2IntOpenHashMap<Holder<Enchantment>>> BOON_CODEC = Codec.unboundedMap(Enchantment.CODEC, ItemEnchantments.LEVEL_CODEC)
            .xmap(Object2IntOpenHashMap::new, Function.identity());
    public static final StreamCodec<RegistryFriendlyByteBuf, Object2IntOpenHashMap<Holder<Enchantment>>> STREAM_BOON_CODEC =
            ByteBufCodecs.map(Object2IntOpenHashMap::new, Enchantment.STREAM_CODEC, ByteBufCodecs.VAR_INT);

    public static final Codec<EnchantmentBrickDataComponent> CODEC = RecordCodecBuilder.create(obj ->
            obj.group(
                    StoredEnchantmentBelt.CODEC.optionalFieldOf("enchantmentBelt", StoredEnchantmentBelt.EMPTY).forGetter(EnchantmentBrickDataComponent::enchantmentBelt),
                    StoredEnchantmentBelt.CODEC.optionalFieldOf("cursedBelt", StoredEnchantmentBelt.EMPTY).forGetter(EnchantmentBrickDataComponent::cursedBelt),
                    BOON_CODEC.optionalFieldOf("boons", new Object2IntOpenHashMap<>()).forGetter(EnchantmentBrickDataComponent::boons)
            ).apply(obj, EnchantmentBrickDataComponent::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, EnchantmentBrickDataComponent> STREAM_CODEC =
            StreamCodec.composite(
                    StoredEnchantmentBelt.STREAM_CODEC, EnchantmentBrickDataComponent::enchantmentBelt,
                    StoredEnchantmentBelt.STREAM_CODEC, EnchantmentBrickDataComponent::cursedBelt,
                    STREAM_BOON_CODEC, EnchantmentBrickDataComponent::boons,
                    EnchantmentBrickDataComponent::new
            );

    public static final int MAX_SLOTS = 9;
    public static final EnchantmentBrickDataComponent EMPTY = new EnchantmentBrickDataComponent();

    public EnchantmentBrickDataComponent() {
        this(StoredEnchantmentBelt.EMPTY, StoredEnchantmentBelt.EMPTY, new Object2IntOpenHashMap<>());
    }

    public static void redirectEnchanting(ItemStack stack, Holder<Enchantment> enchantment, int enchantmentLevel) {
        Optional<Holder<Enchantment>> conversion = EnchantmentConversion.tryFindAppropriateEnchantment(stack, enchantment);
        var appliedEnchantment = conversion.orElse(enchantment);
        var component = stack.getOrDefault(ModDataComponents.ENCHANTMENT_BRICKS.get(), EnchantmentBrickDataComponent.EMPTY);
        component = component.forceAddBrick(stack, EnchantmentBrick.getEnchantmentBrick(appliedEnchantment), enchantmentLevel);
        stack.set(ModDataComponents.ENCHANTMENT_BRICKS.get(), component);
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

    public int getOccupiedEnchantmentSlotCount() {
        return enchantmentBelt().getOccupiedSlots();
    }

    public int getOccupiedCursedSlotCount() {
        return cursedBelt.getOccupiedSlots();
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

    public Object2IntOpenHashMap<Holder<Enchantment>> getVisibleEnchantments() {
        return getAllEnchantments(false);
    }

    public Object2IntOpenHashMap<Holder<Enchantment>> getAllEnchantments() {
        return getAllEnchantments(true);
    }

    public Object2IntOpenHashMap<Holder<Enchantment>> getAllEnchantments(boolean includeBoons) {
        Object2IntOpenHashMap<Holder<Enchantment>> enchantments = new Object2IntOpenHashMap<>();
        for (EnchantmentBrick brick : enchantmentBelt.getEnchantmentBricks()) {
            enchantments.addTo(brick.enchantment(), 1);
        }
        for (EnchantmentBrick brick : cursedBelt.getEnchantmentBricks()) {
            enchantments.addTo(brick.enchantment(), 1);
        }
        if (includeBoons) {
            boons.forEach(enchantments::addTo);
        }
        return enchantments;
    }


    public EnchantmentBrickDataComponent applyBoons(ItemStack stack) {
        return applyBoons(stack, getEnchantmentCapacity());
    }

    public EnchantmentBrickDataComponent applyBoons(ItemStack stack, int magicLevel) {
        var boons = EnchantmentBoon.findValidBoons(stack, magicLevel);
        return applyBoons(boons);
    }

    public EnchantmentBrickDataComponent applyBoons(ArrayList<EnchantmentBoon> addedBoons) {
        if (true) {
            return this;
        }
        if (addedBoons.isEmpty()) {
            return this;
        }
        var boons = boons().clone();

        for (EnchantmentBoon addedBoon : addedBoons) {
            boons.addTo(addedBoon.enchantment(), 1);
        }
        return new EnchantmentBrickDataComponent(enchantmentBelt, cursedBelt, boons);
    }

    public EnchantmentBrickDataComponent increaseCapacity(ItemStack stack, boolean isCurse, int amount) {
        var enchantmentBelt = enchantmentBelt();
        var cursedBelt = cursedBelt();
        var boons = boons();
        if (isCurse) {
            cursedBelt = cursedBelt.increaseCapacity(amount);
        } else {
            enchantmentBelt = enchantmentBelt.increaseCapacity(amount);
        }
        int capacity = getEnchantmentCapacity();
        var result = new EnchantmentBrickDataComponent(enchantmentBelt, cursedBelt, boons);
        for (int i = 0; i < amount; i++) {
            result = result.applyBoons(stack, capacity + i + 1);
        }
        return result;
    }

    /**
     * Limits the level of a specified enchantment on the effectType
     *
     * @param enchantment The enchantment to reduce
     * @param level       The level which to stop at
     * @return The effectType with the specified enchantment reduced
     */
    public EnchantmentBrickDataComponent limitEnchantment(Holder<Enchantment> enchantment, int level) {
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

    /**
     * Forcefully adds a brick onto the item stack, increasing capacity even past the natural gainLimit if needed.
     * This should only ever be called by exterior means, such as the enchant command or other mods.
     *
     * @param brick The brick to add
     */
    public EnchantmentBrickDataComponent forceAddBrick(ItemStack stack, EnchantmentBrick brick, int level) {
        EnchantmentBrickDataComponent component = this;
        boolean isCurse = brick.isCurse();
        int capacity = isCurse ? cursedBelt().getCapacity() : enchantmentBelt().getCapacity();
        int occupied = isCurse ? component.getOccupiedCursedSlotCount() : component.getOccupiedEnchantmentSlotCount();
        int neededCapacity = occupied + brick.shape().getWidthInSlots() * level;
        if (capacity < neededCapacity) {
            int amount = neededCapacity - capacity;
            component = component.increaseCapacity(stack, isCurse, amount);
        }
        for (int i = 0; i < level; i++) {
            component = component.addBrick(brick);
        }
        return component;
    }

    public EnchantmentBrickDataComponent addBrick(EnchantmentBrick brick) {
        if (brick.isCurse()) {
            return new EnchantmentBrickDataComponent(enchantmentBelt(), cursedBelt().addBrick(brick), boons());
        }
        return new EnchantmentBrickDataComponent(enchantmentBelt().addBrick(brick), cursedBelt(), boons());
    }

    public EnchantmentBrickDataComponent addBricks(Collection<EnchantmentBrick> brick, boolean curse) {
        if (curse) {
            return new EnchantmentBrickDataComponent(enchantmentBelt(), cursedBelt().addBricks(brick), boons());
        }
        return new EnchantmentBrickDataComponent(enchantmentBelt().addBricks(brick), cursedBelt(), boons());
    }

    public EnchantmentBrickDataComponent wedgeBrick(EnchantmentBrick brick, int slot) {
        if (brick.isCurse()) {
            return new EnchantmentBrickDataComponent(enchantmentBelt(), cursedBelt().wedgeBrick(brick, slot), boons());
        }
        return new EnchantmentBrickDataComponent(enchantmentBelt().wedgeBrick(brick, slot), cursedBelt(), boons());
    }

    public EnchantmentBrickDataComponent removeEnchantment(Holder<Enchantment> enchantment) {
        var newEnchantmentBelt = enchantmentBelt().removeEnchantment(enchantment);
        var newCursedBelt = cursedBelt();
        var newBoons = boons().clone();
        if (newEnchantmentBelt.equals(enchantmentBelt())) {
            newCursedBelt = newCursedBelt.removeEnchantment(enchantment);
            if (newCursedBelt.equals(cursedBelt())) {
                if (newBoons.containsKey(enchantment)) {
                    newBoons.addTo(enchantment, -1);
                }
            }
        }
        return new EnchantmentBrickDataComponent(newEnchantmentBelt, newCursedBelt, newBoons);
    }

    public EnchantmentBrickDataComponent removeBrick(boolean cursed, int slot) {
        if (cursed) {
            return new EnchantmentBrickDataComponent(enchantmentBelt(), cursedBelt().removeBrick(slot), boons());
        }
        return new EnchantmentBrickDataComponent(enchantmentBelt().removeBrick(slot), cursedBelt(), boons());
    }

    public EnchantmentBrickDataComponent removeAllBricks() {
        return new EnchantmentBrickDataComponent(enchantmentBelt().removeAllBricks(), cursedBelt().removeAllBricks(), boons());
    }

    @Override
    public void addToTooltip(Item.TooltipContext context, Consumer<Component> tooltipAdder, TooltipFlag tooltipFlag) {
    }
}