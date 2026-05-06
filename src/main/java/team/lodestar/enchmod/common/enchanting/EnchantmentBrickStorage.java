package team.lodestar.enchmod.common.enchanting;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import team.lodestar.enchmod.common.*;
import team.lodestar.enchmod.common.enchanting.category.EnchantmentCategory;
import team.lodestar.lodestone.modules.toolkit.codec.LodestoneStreamCodecs;

import javax.annotation.Nullable;
import java.util.*;

/**
 * EnchantmentBrickStorage represents the occupying enchantment brick as part of an enchantment belt.
 * This brick can either be an actual brick, or a representation of another bricks presence on another slot.
 * These are stored within {@link StoredEnchantmentBelt#enchantments} as Optionals. In this context empty Optional represents an empty or occupied slot.
 * If the stored {@link EnchantmentBrickStorage#enchantmentBrick} variable is null, the enchantment does not exist due to outdated registries or whatnot.
 */
public class EnchantmentBrickStorage {

    public static final Codec<Optional<EnchantmentBrickStorage>> CODEC = LodestoneStreamCodecs.optionalCodec(RecordCodecBuilder.create(obj ->
            obj.group(
                    EnchantmentBrick.LOOKUP_CODEC.fieldOf("brick").forGetter(EnchantmentBrickStorage::getEnchantmentBrick)
            ).apply(obj, EnchantmentBrickStorage::fromCodec)));

    public static final Codec<List<Optional<EnchantmentBrickStorage>>> LIST_CODEC = CODEC.listOf();

    public static final StreamCodec<ByteBuf, Optional<EnchantmentBrickStorage>> STREAM_CODEC =
            EnchantmentBrick.STREAM_LOOKUP_CODEC
                    .apply(ByteBufCodecs::optional)
                    .map(
                            brick -> brick.map(EnchantmentBrickStorage::fromCodec),
                            storage -> storage.map(EnchantmentBrickStorage::getEnchantmentBrick)
                    );
    public static final StreamCodec<ByteBuf, List<Optional<EnchantmentBrickStorage>>> LIST_STREAM_CODEC = STREAM_CODEC.apply(ByteBufCodecs.list());

    public static final EnchantmentBrickStorage EMPTY = new EnchantmentBrickStorage(null);

    protected final EnchantmentBrick enchantmentBrick;

    @SuppressWarnings("OptionalUsedAsFieldOrParameterType")
    public static EnchantmentBrickStorage fromCodec(Optional<EnchantmentBrick> brick) {
        return new EnchantmentBrickStorage(brick.orElse(null));
    }

    public EnchantmentBrickStorage(@Nullable EnchantmentBrick enchantmentBrick) {
        this.enchantmentBrick = enchantmentBrick;
    }

    public EnchantmentBrick.BrickShape getShapeType() {
        if (enchantmentBrick != null) {
            return enchantmentBrick.shape();
        }
        return EnchantmentBrick.BrickShape.SMALL;
    }

    public boolean isInvalid() {
        return enchantmentBrick == null;
    }

    public Optional<EnchantmentBrick> getEnchantmentBrick() {
        return Optional.ofNullable(enchantmentBrick);
    }
}