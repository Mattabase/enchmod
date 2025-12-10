package team.lodestar.enchmod.common.enchanting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.*;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import org.jetbrains.annotations.NotNull;
import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.ModUtils;
import team.lodestar.enchmod.common.enchanting.modifier.DisplayTypes;
import team.lodestar.enchmod.common.enchanting.modifier.OperationType;
import team.lodestar.enchmod.core.listeners.EnchantmentBrickDataReloadListener;

import java.util.*;

public record EnchantmentBrick(Holder<Enchantment> enchantment, BrickShape shape, ResourceLocation icon) {

    public static final Codec<Optional<EnchantmentBrick>> LOOKUP_CODEC = ModUtils.optionalCodec(ResourceKey.codec(Registries.ENCHANTMENT)).xmap(
            d -> d.map(EnchantmentBrickDataReloadListener.ENCHANTMENT_DATA::get),
            d -> d.map(EnchantmentBrick::getKey));

    public static final Codec<List<Optional<EnchantmentBrick>>> LIST_LOOKUP_CODEC = LOOKUP_CODEC.listOf();

    public static final StreamCodec<ByteBuf, Optional<EnchantmentBrick>> STREAM_LOOKUP_CODEC = ByteBufCodecs.fromCodec(LOOKUP_CODEC);
    public static final StreamCodec<ByteBuf, List<Optional<EnchantmentBrick>>> LIST_STREAM_LOOKUP_CODEC = ByteBufCodecs.fromCodec(LIST_LOOKUP_CODEC);

    public static Codec<EnchantmentBrick> DIRECT_CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Enchantment.CODEC.fieldOf("enchantment").forGetter(EnchantmentBrick::enchantment),
                    BrickShape.CODEC.fieldOf("shape").forGetter(EnchantmentBrick::shape),
                    ResourceLocation.CODEC.fieldOf("texture").forGetter(EnchantmentBrick::icon)
            ).apply(instance, EnchantmentBrick::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, EnchantmentBrick> STREAM_CODEC =
            StreamCodec.composite(
                    Enchantment.STREAM_CODEC, EnchantmentBrick::enchantment,
                    BrickShape.STREAM_CODEC, EnchantmentBrick::shape,
                    ResourceLocation.STREAM_CODEC, EnchantmentBrick::icon,
                    EnchantmentBrick::new
            );

    public static final StreamCodec<RegistryFriendlyByteBuf, List<EnchantmentBrick>> LIST_STREAM_CODEC = STREAM_CODEC.apply(ByteBufCodecs.list());

    /**
     * @author SammySemicolon
     * Returns an EnchantmentBrick tied to the networked enchantment newId.
     */
    public static EnchantmentBrick getEnchantmentNetworkedBrick(RegistryAccess access, int id) {
        return getEnchantmentNetworkedBrick(access.registryOrThrow(Registries.ENCHANTMENT), id);
    }

    /**
     * @author SammySemicolon
     * Returns an EnchantmentBrick tied to the networked enchantment newId.
     */
    public static EnchantmentBrick getEnchantmentNetworkedBrick(Registry<Enchantment> registry, int id) {
        Enchantment enchantment = registry.byId(id);
        if (enchantment == null) {
            throw new NoSuchElementException("Enchantment with numeral network id: \"" + id + "\" does not exist. This is most likely a networking error");
        }
        return getEnchantmentBrick(registry, registry.getResourceKey(enchantment).orElseThrow());
    }

    /**
     * @author SammySemicolon
     * Returns an EnchantmentBrick tied based Enchantment Instance
     */
    public static EnchantmentBrick getEnchantmentBrick(EnchantmentInstance instance) {
        return getEnchantmentBrick(instance.enchantment);
    }

    /**
     * @author SammySemicolon
     * Returns an EnchantmentBrick tied based Enchantment Holder
     */
    public static EnchantmentBrick getEnchantmentBrick(Holder<Enchantment> holder) {
        return EnchantmentBrickDataReloadListener.getEnchantmentBrickSafe(holder);
    }

    /**
     * @author SammySemicolon
     * Returns an EnchantmentBrick tied based Enchantment ID
     */
    public static EnchantmentBrick getEnchantmentBrick(Registry<Enchantment> registry, ResourceKey<Enchantment> key) {
        return EnchantmentBrickDataReloadListener.getEnchantmentBrickSafe(registry, key);
    }

    public boolean isCurse() {
        return enchantment.is(EnchantmentTags.CURSE);
    }

    public ItemStack asEnchantmentBook(int level) {
        ItemStack stack = Items.ENCHANTED_BOOK.getDefaultInstance();
        stack.enchant(enchantment, level);
        return stack;
    }

    public EnchantmentInstance asEnchantmentInstance(int level) {
        return new EnchantmentInstance(enchantment, level);
    }

    public ResourceKey<Enchantment> getKey() {
        return enchantment().unwrapKey().orElseThrow();
    }

    public ResourceLocation getId() {
        return getKey().location();
    }


    public enum BrickShape implements StringRepresentable {
        SMALL("small", 1, 16, EnchMod.path("enchant/highlight_small")),
        MEDIUM("medium", 2, 34, EnchMod.path("enchant/highlight_medium")),
        LARGE("large", 3, 52, EnchMod.path("enchant/highlight_large"));

        public static final EnumCodec<BrickShape> CODEC = StringRepresentable.fromEnum(BrickShape::values);

        public static final StreamCodec<FriendlyByteBuf, BrickShape> STREAM_CODEC = NeoForgeStreamCodecs.enumCodec(BrickShape.class);

        private final String name;
        private final int widthInSlots;
        private final int widthInPixels;
        private final ResourceLocation highlightTexture;

        BrickShape(String name, int widthInSlots, int widthInPixels, ResourceLocation highlightTexture) {
            this.name = name;
            this.widthInSlots = widthInSlots;
            this.widthInPixels = widthInPixels;
            this.highlightTexture = highlightTexture;
        }

        public int getWidthInSlots() {
            return widthInSlots;
        }

        public int getWidthInPixels() {
            return widthInPixels;
        }

        public ResourceLocation getHighlightTexture() {
            return highlightTexture;
        }

        @Override
        public @NotNull String getSerializedName() {
            return name;
        }
    }
}