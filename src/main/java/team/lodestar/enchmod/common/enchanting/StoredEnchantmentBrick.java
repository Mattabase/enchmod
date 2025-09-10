package team.lodestar.enchmod.common.enchanting;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;
import team.lodestar.enchmod.common.*;

import java.util.*;

public class StoredEnchantmentBrick {

    public static final Codec<Optional<StoredEnchantmentBrick>> CODEC = ModUtils.optionalCodec(RecordCodecBuilder.create(obj ->
            obj.group(
                    EnchantmentBrick.CODEC.fieldOf("brick").forGetter(StoredEnchantmentBrick::getEnchantment),
                    EnchantmentBrick.CODEC.fieldOf("curse").forGetter(StoredEnchantmentBrick::getCurse)
            ).apply(obj, StoredEnchantmentBrick::fromCodec)));

    public static final Codec<List<Optional<StoredEnchantmentBrick>>> LIST_CODEC = CODEC.listOf();

    public static final StoredEnchantmentBrick EMPTY = new StoredEnchantmentBrick(null, null);

    protected final EnchantmentBrick enchantment;
    protected final EnchantmentBrick curse;

    @SuppressWarnings("OptionalUsedAsFieldOrParameterType")
    public static StoredEnchantmentBrick fromCodec(Optional<EnchantmentBrick> brick, Optional<EnchantmentBrick> curse) {
        return new StoredEnchantmentBrick(brick.orElse(null), curse.orElse(null));
    }

    public static StoredEnchantmentBrick enchantment(EnchantmentBrick brick) {
        return new StoredEnchantmentBrick(brick, null);
    }

    public static StoredEnchantmentBrick curse(EnchantmentBrick brick) {
        return new StoredEnchantmentBrick(null, brick);
    }

    public StoredEnchantmentBrick(EnchantmentBrick brick) {
        this.enchantment = brick.isCurse() ? null : brick;
        this.curse = brick.isCurse() ? brick : null;
    }

    public StoredEnchantmentBrick(EnchantmentBrick enchantment, EnchantmentBrick curse) {
        this.enchantment = enchantment;
        this.curse = curse;
    }

    public EnchantmentBrick.Type getShapeType() {
        if (enchantment != null && curse != null) {
            if (enchantment.shapeType() != curse.shapeType()) {
                throw new IllegalArgumentException("Enchantment and curse that share a slot somehow don't have the same shape type! " + enchantment + " vs " + curse);
            }
        }
        if (enchantment != null) {
            return enchantment.shapeType();
        }
        if (curse != null) {
            return curse.shapeType();
        }
        return EnchantmentBrick.Type.SMALL;
    }

    public boolean isInvalid() { //The Enchantment and curse will only ever be null if it failed to parse
        return enchantment == null && curse == null;
    }

    public boolean hasEnchantment() {
        return enchantment != null;
    }

    public boolean hasCurse() {
        return curse != null;
    }

    public Optional<EnchantmentBrick> getEnchantment() {
        return Optional.ofNullable(enchantment);
    }

    public Optional<EnchantmentBrick> getCurse() {
        return Optional.ofNullable(curse);
    }
}