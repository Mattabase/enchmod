package team.lodestar.enchmod.common.enchanting;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;
import team.lodestar.enchmod.common.*;

import java.util.*;

/**
 * EnchantmentBrickStorage represents the occupying enchantment brick as part of an enchantment belt.
 * This brick can either be an actual brick, or a representation of another brick which occupies several slots
 * If the stored {@link EnchantmentBrickStorage#enchantment} variable is null, this object will represent an occupied slot that is a part of another enchantment brick.
 * These are stored within {@link StoredEnchantmentBelt#enchantments} as Optionals. In this context empty Optional represents an empty slot.
 */
public class EnchantmentBrickStorage {

    public static final Codec<Optional<EnchantmentBrickStorage>> CODEC = ModUtils.optionalCodec(RecordCodecBuilder.create(obj ->
            obj.group(
                    EnchantmentBrick.CODEC.fieldOf("brick").forGetter(EnchantmentBrickStorage::getEnchantment)
            ).apply(obj, EnchantmentBrickStorage::fromCodec)));

    public static final Codec<List<Optional<EnchantmentBrickStorage>>> LIST_CODEC = CODEC.listOf();

    public static final EnchantmentBrickStorage EMPTY = new EnchantmentBrickStorage(null);

    protected final EnchantmentBrick enchantment;

    @SuppressWarnings("OptionalUsedAsFieldOrParameterType")
    public static EnchantmentBrickStorage fromCodec(Optional<EnchantmentBrick> brick) {
        return new EnchantmentBrickStorage(brick.orElse(null));
    }

    public EnchantmentBrickStorage(EnchantmentBrick enchantment) {
        this.enchantment = enchantment;
    }

    public EnchantmentBrick.BrickShape getShapeType() {
        if (enchantment != null) {
            return enchantment.shape();
        }
        return EnchantmentBrick.BrickShape.SMALL;
    }

    public boolean isSlotExtension() {
        return enchantment == null;
    }

    public boolean hasEnchantment() {
        return enchantment != null;
    }

    public Optional<EnchantmentBrick> getEnchantment() {
        return Optional.ofNullable(enchantment);
    }
}